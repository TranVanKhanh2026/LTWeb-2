package com.example.shop.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name = "employee_profile")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeProfile {

    @Id
    private Long userId;

    /**
     * ✅ FIX: Loại bỏ @JsonIgnore và đổi sang EAGER loading
     * ✅ Thêm @JsonProperty để serialize user info
     */
    @OneToOne(fetch = FetchType.EAGER)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Column(unique = true)
    private String employeeCode;

    private String position;

    private BigDecimal baseSalary = BigDecimal.ZERO;
    private BigDecimal allowance = BigDecimal.ZERO;

    private LocalDate joinedDate;
    private LocalDate dob;
    private String address;

    /**
     * ✅ Helper methods để frontend dễ lấy dữ liệu
     */
    @JsonProperty("userName")
    public String getUserName() {
        return user != null ? user.getUserName() : null;
    }

    @JsonProperty("email")
    public String getEmail() {
        return user != null ? user.getEmail() : null;
    }
}