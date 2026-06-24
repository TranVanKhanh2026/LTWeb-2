package com.example.shop.controller;

import com.example.shop.entity.SalaryComponent;
import com.example.shop.service.SalaryComponentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/salary-components")
public class SalaryComponentController {

    @Autowired
    private SalaryComponentService salaryComponentService;

    /**
     * Lấy tất cả salary components
     */
    @GetMapping
    public ResponseEntity<List<SalaryComponent>> getAllComponents() {
        try {
            List<SalaryComponent> components = salaryComponentService.getAllComponents();
            return ResponseEntity.ok(components);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Lấy components theo loại (ALLOWANCE hoặc DEDUCTION)
     */
    @GetMapping("/type/{type}")
    public ResponseEntity<List<SalaryComponent>> getComponentsByType(
            @PathVariable String type) {
        try {
            List<SalaryComponent> components = salaryComponentService.getComponentsByType(type);
            return ResponseEntity.ok(components);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Tạo component mới
     */
    @PostMapping
    public ResponseEntity<SalaryComponent> createComponent(
            @RequestBody SalaryComponent component) {
        try {
            SalaryComponent created = salaryComponentService.createComponent(component);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    /**
     * Cập nhật component
     */
    @PutMapping("/{id}")
    public ResponseEntity<SalaryComponent> updateComponent(
            @PathVariable Long id,
            @RequestBody SalaryComponent component) {
        try {
            SalaryComponent updated = salaryComponentService.updateComponent(id, component);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    /**
     * Xóa component
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComponent(@PathVariable Long id) {
        try {
            salaryComponentService.deleteComponent(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}