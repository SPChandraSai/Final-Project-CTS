package com.example.demo;

import com.example.demo.Config.SecurityConfig;
import com.example.demo.Controller.EmployeeController;
import com.example.demo.Service.EmployeeService;
import com.example.demo.dto.CreateEmployeeRequest;
import com.example.demo.entity.Employee;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
@Import(SecurityConfig.class)
class DemoApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @Test
    @WithMockUser
    void shouldReturnEmployeesJoinedOnGivenDate() throws Exception {
        List<Employee> employees = List.of(
                new Employee(1L, "EMP001", "Aman", "Kumar", LocalDate.of(2026, 5, 29), "Engineering"),
                new Employee(2L, "EMP002", "Priya", "Sharma", LocalDate.of(2026, 5, 29), "HR")
        );
        employees.get(0).setPhoto(new byte[]{1, 2, 3});
        employees.get(0).setPhotoContentType("image/jpeg");

        given(employeeService.getNewJoinersByDate(LocalDate.of(2026, 5, 29))).willReturn(employees);

        mockMvc.perform(get("/employees/new-joiners").param("date", "2026-05-29"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("EMP001")))
                .andExpect(content().string(containsString("EMP002")))
                .andExpect(content().string(containsString("Engineering")))
                .andExpect(content().string(containsString("photoContentType")));
    }

    @Test
    void shouldRejectGetEmployeesWhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/employees/new-joiners").param("date", "2026-05-29"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldAddEmployee() throws Exception {
        Employee saved = new Employee(4L, "EMP004", "Neha", "Singh", LocalDate.of(2026, 5, 29), "Sales");
        saved.setPhoto(new byte[]{1, 2, 3});

        given(employeeService.createEmployee(
                org.mockito.ArgumentMatchers.any(CreateEmployeeRequest.class),
                org.mockito.ArgumentMatchers.any(byte[].class)))
                .willReturn(saved);

        MockMultipartFile photo = new MockMultipartFile(
                "photo",
                "passport.jpg",
                "image/jpeg",
                new byte[]{1, 2, 3}
        );

        mockMvc.perform(multipart("/employees")
                        .file(photo)
                        .param("employeeCode", "EMP004")
                        .param("firstName", "Neha")
                        .param("lastName", "Singh")
                        .param("dateOfJoining", "2026-05-29")
                        .param("department", "Sales"))
                .andExpect(status().isCreated())
                .andExpect(content().string(containsString("EMP004")))
                .andExpect(content().string(containsString("Sales")));
    }

    @Test
    void shouldRejectCreateEmployeeWhenNotAuthenticated() throws Exception {
        MockMultipartFile photo = new MockMultipartFile(
                "photo",
                "passport.jpg",
                "image/jpeg",
                new byte[]{1, 2, 3}
        );

        mockMvc.perform(multipart("/employees")
                        .file(photo)
                        .param("employeeCode", "EMP099")
                        .param("firstName", "Test")
                        .param("lastName", "User")
                        .param("dateOfJoining", "2026-05-29")
                        .param("department", "QA"))
                .andExpect(status().isUnauthorized());
    }

}
