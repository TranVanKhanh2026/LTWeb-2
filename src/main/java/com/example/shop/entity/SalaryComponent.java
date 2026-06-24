package com.example.shop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "salary_components")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SalaryComponent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    /**
     * ALLOWANCE or DEDUCTION
     */
    private String type;

    private BigDecimal value = BigDecimal.ZERO;

    /**
     * Nếu true, value là percentage (ví dụ 10 -> 10%)
     */
    private Boolean isPercentage = false;
}
