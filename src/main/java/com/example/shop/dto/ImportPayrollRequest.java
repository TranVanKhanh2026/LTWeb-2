package com.example.shop.dto;

import lombok.Data;
import java.util.List;

@Data
public class ImportPayrollRequest {
    private String payrollMonth;
    private List<ImportedRecord> importedData;
    private Integer hourlyRate;
    private Double totalHours;
    private Double grossSalary;
    private Double bonus;
    private Double allowance;

    @Data
    public static class ImportedRecord {
        private String date;
        private String timeIn;
        private String timeOut;
        private Double hours;
        private String employeeName;
    }
}