package com.example.shop.repository;

import com.example.shop.entity.Payroll;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PayrollRepository extends JpaRepository<Payroll, Long> {

    Page<Payroll> findByPayrollMonth(String payrollMonth, Pageable pageable);

    Page<Payroll> findByStatus(Payroll.PayrollStatus status, Pageable pageable);

    List<Payroll> findByPayrollMonth(String payrollMonth);

    Optional<Payroll> findByEmployeeIdAndPayrollMonth(Long employeeId, String payrollMonth);

    Page<Payroll> findByPayrollMonthAndStatus(
            String payrollMonth,
            Payroll.PayrollStatus status,
            Pageable pageable);

    @Query("SELECT COUNT(p) FROM Payroll p WHERE p.payrollMonth = :month")
    Long countByMonth(@Param("month") String month);

    @Query("SELECT SUM(p.grossSalary) FROM Payroll p WHERE p.payrollMonth = :month")
    BigDecimal sumGrossSalaryByMonth(@Param("month") String month);

    @Query("SELECT SUM(p.netSalary) FROM Payroll p WHERE p.payrollMonth = :month")
    BigDecimal sumNetSalaryByMonth(@Param("month") String month);

    @Query("SELECT SUM(p.deductions) FROM Payroll p WHERE p.payrollMonth = :month")
    BigDecimal sumDeductionsByMonth(@Param("month") String month);

    @Query("SELECT p FROM Payroll p WHERE p.employee.id = :employeeId ORDER BY p.payrollMonth DESC")
    List<Payroll> findByEmployeeIdOrderByMonthDesc(@Param("employeeId") Long employeeId);
}