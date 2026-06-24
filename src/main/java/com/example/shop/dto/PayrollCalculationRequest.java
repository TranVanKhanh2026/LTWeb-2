package com.example.shop.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayrollCalculationRequest {
    private String payrollMonth; // Format: YYYY-MM
    private List<Long> employeeIds; // Nếu null, tính cho tất cả nhân viên
}