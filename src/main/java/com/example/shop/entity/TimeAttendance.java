package com.example.shop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "time_attendance")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TimeAttendance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    private LocalDate dateWork;
    private LocalDateTime checkIn;
    private LocalDateTime checkOut;
    private BigDecimal hoursWorked = BigDecimal.ZERO;
    private BigDecimal overtimeHours = BigDecimal.ZERO;

    @PrePersist
    public void prePersist() {
        if (this.hoursWorked == null)
            this.hoursWorked = BigDecimal.ZERO;
        if (this.overtimeHours == null)
            this.overtimeHours = BigDecimal.ZERO;
    }
}
