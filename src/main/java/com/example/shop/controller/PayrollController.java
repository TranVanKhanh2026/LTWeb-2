package com.example.shop.controller;

import com.example.shop.dto.*;
import com.example.shop.entity.Payroll;
import com.example.shop.service.PayrollService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/payrolls")
@RequiredArgsConstructor
public class PayrollController {

    private final PayrollService payrollService;

    /**
     * GET /api/admin/payrolls
     * Lấy danh sách bảng lương với filter
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getPayrolls(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String month,
            @RequestParam(required = false) String status) {

        Page<Payroll> payrollPage = payrollService.getPayrolls(
                PageRequest.of(page, size), month, status);

        Map<String, Object> response = new HashMap<>();
        response.put("payrolls", payrollPage.getContent());
        response.put("totalPages", payrollPage.getTotalPages());
        response.put("currentPage", payrollPage.getNumber());
        response.put("totalElements", payrollPage.getTotalElements());

        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/admin/payrolls/calculate-manual
     * Tính lương thủ công (nhập giờ công)
     */
    @PostMapping("/calculate-manual")
    public ResponseEntity<?> calculateManual(
            @RequestBody ManualPayrollRequest request) {

        payrollService.calculateManualPayroll(request);
        return ResponseEntity.ok("Tính lương thành công!");
    }

    /**
     * POST /api/admin/payrolls/calculate-from-import
     * Tính lương từ file Excel import
     */
    @PostMapping("/calculate-from-import")
    public ResponseEntity<?> calculateFromImport(
            @RequestBody ImportPayrollRequest request) {

        payrollService.calculateFromImport(request);
        return ResponseEntity.ok("Tính lương từ Excel thành công!");
    }

    /**
     * PUT /api/admin/payrolls/{id}/mark-paid
     * Đánh dấu đã thanh toán
     */
    @PutMapping("/{id}/mark-paid")
    public ResponseEntity<Payroll> markAsPaid(@PathVariable Long id) {
        Payroll updated = payrollService.markAsPaid(id);
        return ResponseEntity.ok(updated);
    }

    /**
     * DELETE /api/admin/payrolls/{id}
     * Xóa bảng lương
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePayroll(@PathVariable Long id) {
        payrollService.deletePayroll(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/admin/payrolls/reports/monthly
     * Báo cáo tháng
     */
    @GetMapping("/reports/monthly")
    public ResponseEntity<MonthlyReportDTO> getMonthlyReport(
            @RequestParam String month) {

        MonthlyReportDTO report = payrollService.getMonthlyReport(month);
        return ResponseEntity.ok(report);
    }

    /**
     * GET /api/admin/payrolls/export/excel
     * Xuất Excel
     */
    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportExcel(@RequestParam String month) {
        byte[] data = payrollService.exportToExcel(month);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=payroll_" + month + ".xlsx")
                .body(data);
    }

    /**
     * GET /api/admin/payrolls/export/pdf
     * Xuất PDF
     */
    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportPdf(@RequestParam String month) {
        byte[] data = payrollService.exportToPdf(month);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=payroll_" + month + ".pdf")
                .body(data);
    }
}