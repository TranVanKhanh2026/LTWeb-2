package com.example.shop.dto;

import lombok.Data;
import java.util.List;

@Data
public class ManualPayrollRequest {
    private List<PayrollItem> payrolls;

    @Data
    public static class PayrollItem {
        private Long employeeId;
        private String payrollMonth;
        private Double totalHours;
        private Integer hourlyRate;
        private Double bonus;
        private Double allowance;
        private Double grossSalary;
    }
}