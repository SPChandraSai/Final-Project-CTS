package com.example.demo.Controller;

import com.example.demo.dto.CreateEmployeeRequest;
import com.example.demo.entity.Employee;
import com.example.demo.Service.EmployeeService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {

        this.employeeService = employeeService;
    }

    @GetMapping("/new-joiners")
    public ResponseEntity<List<Employee>> getNewJoiners(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(employeeService.getNewJoinersByDate(date));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> addEmployee(
            @RequestParam("employeeCode") String employeeCode,
            @RequestParam("firstName") String firstName,
            @RequestParam("lastName") String lastName,
            @RequestParam("dateOfJoining") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateOfJoining,
            @RequestParam("department") String department,
            @RequestParam("photo") MultipartFile photo) {
        if (photo.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        CreateEmployeeRequest request = new CreateEmployeeRequest();
        request.setEmployeeCode(employeeCode);
        request.setFirstName(firstName);
        request.setLastName(lastName);
        request.setDateOfJoining(dateOfJoining);
        request.setDepartment(department);

        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(employeeService.createEmployee(request, photo.getBytes()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        } catch (java.io.IOException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Unable to read uploaded photo.");
        }
    }
}

