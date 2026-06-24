package com.example.shop.service;

import com.example.shop.dto.ImportPayrollRequest;
import com.example.shop.dto.ManualPayrollRequest;
import com.example.shop.dto.MonthlyReportDTO;
import com.example.shop.entity.Payroll;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface PayrollService {

    Page<Payroll> getPayrolls(Pageable pageable, String month, String status);

    void calculateManualPayroll(ManualPayrollRequest request);

    void calculateFromImport(ImportPayrollRequest request);

    Payroll markAsPaid(Long id);

    void deletePayroll(Long id);

    MonthlyReportDTO getMonthlyReport(String month);

    byte[] exportToExcel(String month);

    byte[] exportToPdf(String month);
}
