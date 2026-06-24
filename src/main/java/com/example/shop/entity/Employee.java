package com.example.shop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "employees")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String employeeCode;

    private String firstName;
    private String lastName;
    private LocalDate dob;
    private String position;
    private BigDecimal baseSalary = BigDecimal.ZERO;
    private BigDecimal allowance = BigDecimal.ZERO;
    private String phone;
    private String address;
    private LocalDate joinedDate;
}
