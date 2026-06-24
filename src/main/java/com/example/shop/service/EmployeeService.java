package com.example.shop.service;

import com.example.shop.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface EmployeeService {
    Page<Employee> getAllEmployees(Pageable pageable);

    Page<Employee> searchEmployees(String search, Pageable pageable);

    Page<Employee> findByPosition(String position, Pageable pageable);

    Employee getEmployeeById(Long id);

    Employee createEmployee(Employee employee);

    Employee updateEmployee(Long id, Employee employee);

    void deleteEmployee(Long id);

    List<String> getAllPositions();

    Long getTotalEmployees();

    Map<String, Long> countByPosition();

    BigDecimal getTotalSalaryExpense();
}