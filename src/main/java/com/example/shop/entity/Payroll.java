package com.example.shop.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payrolls")
@Data
public class Payroll {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employee;

    private String payrollMonth; // Format: YYYY-MM

    private Double totalHours; // Tổng số giờ làm việc
    private BigDecimal hourlyRate; // Lương theo giờ (25,000)
    private BigDecimal bonus; // Thưởng
    private BigDecimal allowance; // Phụ cấp

    private BigDecimal grossSalary; // Lương Gross (giờ * rate + bonus + allowance)
    private BigDecimal deductions; // Khấu trừ (BHXH, thuế)
    private BigDecimal netSalary; // Lương Net

    @Enumerated(EnumType.STRING)
    private PayrollStatus status = PayrollStatus.PENDING;

    private LocalDateTime createdAt;
    private LocalDateTime paidAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum PayrollStatus {
        PENDING, PAID
    }
}