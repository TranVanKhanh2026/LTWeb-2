package com.example.shop.controller;

import com.example.shop.entity.enums.OrderStatus;
import com.example.shop.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final OrderRepository orderRepository;

    /**
     * GET /api/reports/today-sales
     *
     * Trả về doanh thu (total) và số đơn (orderCount) trong ngày hôm nay.
     * Chỉ tính các order có status = PAID.
     *
     * Response ví dụ:
     * { "total": 1250000, "orderCount": 18 }
     */
    @GetMapping("/today-sales")
    public Map<String, Object> todaySales() {
        LocalDate today = LocalDate.now();

        LocalDateTime startOfDay = today.atStartOfDay(); // 00:00:00
        LocalDateTime endOfDay = today.atTime(23, 59, 59); // 23:59:59

        BigDecimal total = orderRepository.sumTotalByStatusAndDate(OrderStatus.PAID, startOfDay, endOfDay);
        Long count = orderRepository.countByStatusAndDate(OrderStatus.PAID, startOfDay, endOfDay);

        // guard nulls (repository uses COALESCE so normally won't be null, nhưng an
        // toàn)
        if (total == null)
            total = BigDecimal.ZERO;
        if (count == null)
            count = 0L;

        return Map.of(
                "total", total,
                "orderCount", count);
    }
}
