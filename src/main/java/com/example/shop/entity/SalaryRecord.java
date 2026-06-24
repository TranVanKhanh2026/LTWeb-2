package com.example.shop.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "salary_record")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SalaryRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    // vd: 2026-01
    private String yearMonth;

    private BigDecimal baseSalary;
    private BigDecimal allowance;
    private int workingDays;

    private BigDecimal totalSalary;
}
