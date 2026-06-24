package com.example.shop.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class StaffDashboardResponse {

    private BigDecimal revenueToday;
    private long ordersToday;
    private long productsSold;
    private String shiftStatus;
    private LocalDateTime lastUpdated;
    private List<OrderByHour> ordersByHour;

    @Data
    @AllArgsConstructor
    public static class OrderByHour {
        private String hour;
        private long count;
    }
}
