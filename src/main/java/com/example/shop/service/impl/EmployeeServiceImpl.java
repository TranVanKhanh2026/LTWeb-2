package com.example.shop.service.impl;

import com.example.shop.entity.Employee;
import com.example.shop.repository.EmployeeRepository;
import com.example.shop.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Override
    public Page<Employee> getAllEmployees(Pageable pageable) {
        return employeeRepository.findAll(pageable);
    }

    @Override
    public Page<Employee> searchEmployees(String search, Pageable pageable) {
        return employeeRepository.searchEmployees(search, pageable);
    }

    @Override
    public Page<Employee> findByPosition(String position, Pageable pageable) {
        return employeeRepository.findByPosition(position, pageable);
    }

    @Override
    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
    }

    @Override
    public Employee createEmployee(Employee employee) {
        // Kiểm tra mã nhân viên đã tồn tại
        if (employeeRepository.findByEmployeeCode(employee.getEmployeeCode()).isPresent()) {
            throw new RuntimeException("Employee code already exists: " + employee.getEmployeeCode());
        }

        // Set default values
        if (employee.getBaseSalary() == null) {
            employee.setBaseSalary(BigDecimal.ZERO);
        }
        if (employee.getAllowance() == null) {
            employee.setAllowance(BigDecimal.ZERO);
        }
        if (employee.getJoinedDate() == null) {
            employee.setJoinedDate(LocalDate.now());
        }

        return employeeRepository.save(employee);
    }

    @Override
    public Employee updateEmployee(Long id, Employee employee) {
        Employee existing = getEmployeeById(id);

        // Kiểm tra mã nhân viên nếu thay đổi
        if (!existing.getEmployeeCode().equals(employee.getEmployeeCode())) {
            if (employeeRepository.findByEmployeeCode(employee.getEmployeeCode()).isPresent()) {
                throw new RuntimeException("Employee code already exists: " + employee.getEmployeeCode());
            }
        }

        // Update fields
        existing.setEmployeeCode(employee.getEmployeeCode());
        existing.setFirstName(employee.getFirstName());
        existing.setLastName(employee.getLastName());
        existing.setDob(employee.getDob());
        existing.setPosition(employee.getPosition());
        existing.setBaseSalary(employee.getBaseSalary() != null ? employee.getBaseSalary() : BigDecimal.ZERO);
        existing.setAllowance(employee.getAllowance() != null ? employee.getAllowance() : BigDecimal.ZERO);
        existing.setPhone(employee.getPhone());
        existing.setAddress(employee.getAddress());
        existing.setJoinedDate(employee.getJoinedDate());

        return employeeRepository.save(existing);
    }

    @Override
    public void deleteEmployee(Long id) {
        Employee employee = getEmployeeById(id);
        employeeRepository.delete(employee);
    }

    @Override
    public List<String> getAllPositions() {
        return employeeRepository.findAllPositions();
    }

    @Override
    public Long getTotalEmployees() {
        return employeeRepository.count();
    }

    @Override
    public Map<String, Long> countByPosition() {
        List<String> positions = getAllPositions();
        Map<String, Long> result = new HashMap<>();

        for (String position : positions) {
            Long count = employeeRepository.countByPosition(position);
            result.put(position, count);
        }

        return result;
    }

    @Override
    public BigDecimal getTotalSalaryExpense() {
        BigDecimal total = employeeRepository.getTotalSalaryExpense();
        return total != null ? total : BigDecimal.ZERO;
    }
}