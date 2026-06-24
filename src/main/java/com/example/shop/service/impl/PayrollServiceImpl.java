package com.example.shop.service.impl;

import com.example.shop.dto.*;
import com.example.shop.entity.Employee;
import com.example.shop.entity.Payroll;
import com.example.shop.repository.EmployeeRepository;
import com.example.shop.repository.PayrollRepository;
import com.example.shop.service.PayrollService;
import java.awt.Color;

import com.lowagie.text.pdf.PdfPTable;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import java.io.ByteArrayOutputStream;

import com.lowagie.text.Document;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Font;
import com.lowagie.text.Element;

import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPCell;

@Service
@RequiredArgsConstructor
@Transactional
public class PayrollServiceImpl implements PayrollService {

    private final PayrollRepository payrollRepository;
    private final EmployeeRepository employeeRepository;

    @Override
    public Page<Payroll> getPayrolls(Pageable pageable, String month, String status) {
        if (month != null && status != null) {
            return payrollRepository.findByPayrollMonthAndStatus(
                    month, Payroll.PayrollStatus.valueOf(status), pageable);
        } else if (month != null) {
            return payrollRepository.findByPayrollMonth(month, pageable);
        } else if (status != null) {
            return payrollRepository.findByStatus(
                    Payroll.PayrollStatus.valueOf(status), pageable);
        } else {
            return payrollRepository.findAll(pageable);
        }
    }

    @Override
    public void calculateManualPayroll(ManualPayrollRequest request) {
        for (ManualPayrollRequest.PayrollItem item : request.getPayrolls()) {
            Employee employee = employeeRepository.findById(item.getEmployeeId())
                    .orElseThrow(() -> new RuntimeException("Employee not found"));

            Payroll payroll = new Payroll();
            payroll.setEmployee(employee);
            payroll.setPayrollMonth(item.getPayrollMonth());
            payroll.setTotalHours(item.getTotalHours());
            payroll.setHourlyRate(BigDecimal.valueOf(item.getHourlyRate()));
            payroll.setBonus(BigDecimal.valueOf(item.getBonus()));
            payroll.setAllowance(BigDecimal.valueOf(item.getAllowance()));
            payroll.setGrossSalary(BigDecimal.valueOf(item.getGrossSalary()));

            // Tính khấu trừ (ví dụ: 10% BHXH + thuế)
            BigDecimal deductions = payroll.getGrossSalary().multiply(BigDecimal.valueOf(0.10));
            payroll.setDeductions(deductions);

            // Net = Gross - Deductions
            payroll.setNetSalary(payroll.getGrossSalary().subtract(deductions));

            payroll.setStatus(Payroll.PayrollStatus.PENDING);

            payrollRepository.save(payroll);
        }
    }

    @Override
    public void calculateFromImport(ImportPayrollRequest request) {

        // 1. Check dữ liệu import
        if (request == null || request.getImportedData() == null || request.getImportedData().isEmpty()) {
            throw new RuntimeException("Imported data is empty");
        }

        // 2. Lấy tên nhân viên từ file Excel (frontend đã parse sẵn)
        String employeeName = request.getImportedData().get(0).getEmployeeName();
        if (employeeName == null || employeeName.isBlank()) {
            throw new RuntimeException("Employee name is missing in imported data");
        }

        // 3. Tìm nhân viên theo TÊN (cách đơn giản, đúng với code hiện tại)
        Employee employee = employeeRepository.findAll()
                .stream()
                .filter(e -> {
                    String fullName1 = (e.getFirstName() + " " + e.getLastName()).trim().toLowerCase();
                    String fullName2 = (e.getLastName() + " " + e.getFirstName()).trim().toLowerCase();
                    String target = employeeName.trim().toLowerCase();
                    return fullName1.equals(target) || fullName2.equals(target);
                })
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Employee not found: " + employeeName));

        // 4. Tạo bảng lương
        Payroll payroll = new Payroll();
        payroll.setEmployee(employee); // 🔴 DÒNG QUAN TRỌNG NHẤT (KHÔNG ĐƯỢC THIẾU)
        payroll.setPayrollMonth(request.getPayrollMonth());
        payroll.setTotalHours(request.getTotalHours());
        payroll.setHourlyRate(BigDecimal.valueOf(request.getHourlyRate()));
        payroll.setBonus(BigDecimal.valueOf(request.getBonus()));
        payroll.setAllowance(BigDecimal.valueOf(request.getAllowance()));
        payroll.setGrossSalary(BigDecimal.valueOf(request.getGrossSalary()));

        // 5. Tính khấu trừ (10%)
        BigDecimal deductions = payroll.getGrossSalary()
                .multiply(BigDecimal.valueOf(0.10));
        payroll.setDeductions(deductions);

        // 6. Lương NET
        payroll.setNetSalary(payroll.getGrossSalary().subtract(deductions));

        // 7. Trạng thái & thời gian
        payroll.setStatus(Payroll.PayrollStatus.PENDING);
        payroll.setCreatedAt(LocalDateTime.now()); // nếu entity có field này

        // 8. Lưu DB
        payrollRepository.save(payroll);
    }

    @Override
    public Payroll markAsPaid(Long id) {
        Payroll payroll = payrollRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payroll not found"));

        payroll.setStatus(Payroll.PayrollStatus.PAID);
        payroll.setPaidAt(LocalDateTime.now());

        return payrollRepository.save(payroll);
    }

    @Override
    public void deletePayroll(Long id) {
        payrollRepository.deleteById(id);
    }

    @Override
    public MonthlyReportDTO getMonthlyReport(String month) {

        Long totalEmployees = payrollRepository.countByMonth(month);
        BigDecimal totalGross = payrollRepository.sumGrossSalaryByMonth(month);
        BigDecimal totalNet = payrollRepository.sumNetSalaryByMonth(month);
        BigDecimal totalDeductions = payrollRepository.sumDeductionsByMonth(month);

        MonthlyReportDTO report = new MonthlyReportDTO();
        report.setTotalEmployees(totalEmployees != null ? totalEmployees : 0L);
        report.setTotalGross(totalGross != null ? totalGross : BigDecimal.ZERO);
        report.setTotalNet(totalNet != null ? totalNet : BigDecimal.ZERO);
        report.setTotalDeductions(totalDeductions != null ? totalDeductions : BigDecimal.ZERO);

        return report;
    }

    @Override
    public byte[] exportToExcel(String month) {
        // TODO: Implement Excel export using Apache POI
        return new byte[0];
    }

    @Override
    public byte[] exportToPdf(String month) {

        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();

            Document document = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, out);
            document.open();

            // ===== FONT =====
            Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
            Font subtitleFont = new Font(Font.HELVETICA, 12);
            Font headerFont = new Font(Font.HELVETICA, 11, Font.BOLD);
            Font normalFont = new Font(Font.HELVETICA, 11);
            Font moneyFont = new Font(Font.HELVETICA, 11, Font.BOLD);

            // ===== HEADER =====
            Paragraph title = new Paragraph("BẢNG LƯƠNG NHÂN VIÊN", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph subtitle = new Paragraph("Tháng " + month, subtitleFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(20);
            document.add(subtitle);

            // ===== TABLE =====
            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.setWidths(new float[] { 3, 1.2f, 2, 2, 2, 2 });

            addHeaderCell(table, "Nhân viên", headerFont);
            addHeaderCell(table, "Giờ công", headerFont);
            addHeaderCell(table, "Lương Gross", headerFont);
            addHeaderCell(table, "Thưởng + Phụ cấp", headerFont);
            addHeaderCell(table, "Lương Net", headerFont);
            addHeaderCell(table, "Trạng thái", headerFont);

            List<Payroll> payrolls = payrollRepository.findByPayrollMonth(month);

            for (Payroll p : payrolls) {

                addBodyCell(
                        table,
                        p.getEmployee().getFirstName() + " " + p.getEmployee().getLastName(),
                        normalFont);

                addBodyCell(table, p.getTotalHours() + "h", normalFont);

                addBodyCell(table, formatMoney(p.getGrossSalary()), moneyFont);

                BigDecimal extra = p.getBonus().add(p.getAllowance());
                addBodyCell(table, formatMoney(extra), normalFont);

                addBodyCell(table, formatMoney(p.getNetSalary()), moneyFont);

                String statusText = p.getStatus() == Payroll.PayrollStatus.PAID
                        ? "Đã thanh toán"
                        : "Chờ thanh toán";

                addBodyCell(table, statusText, normalFont);
            }

            document.add(table);

            // ===== FOOTER =====
            Paragraph footer = new Paragraph(
                    "\nXuất ngày: " + LocalDate.now(),
                    new Font(Font.HELVETICA, 10));
            footer.setAlignment(Element.ALIGN_RIGHT);
            document.add(footer);

            document.close();
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error exporting PDF", e);
        }
    }

    private void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new Color(240, 242, 247));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(8);
        table.addCell(cell);
    }

    private void addBodyCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(8);
        table.addCell(cell);
    }

    private String formatMoney(BigDecimal value) {
        if (value == null)
            return "0 ₫";
        return String.format("%,d ₫", value.longValue());
    }

}