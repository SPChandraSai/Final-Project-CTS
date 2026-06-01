package com.example.demo.Service;

import com.example.demo.dto.CreateEmployeeRequest;
import com.example.demo.entity.Employee;
import com.example.demo.Repository.EmployeeRepository;
import com.example.demo.util.PhotoProcessor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {

        this.employeeRepository = employeeRepository;
    }

    public List<Employee> getNewJoinersByDate(LocalDate date) {
        return employeeRepository.findByDateOfJoiningOrderByFirstNameAscLastNameAsc(date);
    }

    public Employee createEmployee(CreateEmployeeRequest request, byte[] photo) {
        Employee employee = new Employee();
        employee.setEmployeeCode(request.getEmployeeCode());
        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setDateOfJoining(request.getDateOfJoining());
        employee.setDepartment(request.getDepartment());
        employee.setPhoto(PhotoProcessor.toBlobSafePhoto(photo));
        employee.setPhotoContentType("image/jpeg");
        return employeeRepository.save(employee);
    }
}

