package com.example.demo.Repository;

import com.example.demo.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findByDateOfJoiningOrderByFirstNameAscLastNameAsc(LocalDate dateOfJoining);
}

