package com.example.shop.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class MonthlyReportDTO {
    private Long totalEmployees;
    private BigDecimal totalGross;
    private BigDecimal totalNet;
    private BigDecimal totalDeductions;
}