package com.example.shop.service.impl;

import com.example.shop.dto.StaffDashboardResponse;
import com.example.shop.entity.enums.OrderStatus;
import com.example.shop.repository.OrderItemRepository;
import com.example.shop.repository.OrderRepository;
import com.example.shop.service.StaffDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffDashboardServiceImpl implements StaffDashboardService {

        private final OrderRepository orderRepository;
        private final OrderItemRepository orderItemRepository;

        @Override
        public StaffDashboardResponse getDashboard() {

                LocalDate today = LocalDate.now();
                LocalDateTime start = today.atStartOfDay();
                LocalDateTime end = today.atTime(LocalTime.MAX);

                var revenue = orderRepository.sumRevenueToday(
                                OrderStatus.PAID, start, end);

                var orders = orderRepository.countOrdersToday(
                                OrderStatus.PAID, start, end);

                var productsSold = orderItemRepository.sumProductsSold(
                                OrderStatus.PAID, start, end);

                var byHour = orderRepository.ordersByHour(
                                OrderStatus.PAID, start, end)
                                .stream()
                                .map(o -> new StaffDashboardResponse.OrderByHour(
                                                o[0] + ":00",
                                                (Long) o[1]))
                                .collect(Collectors.toList());

                return new StaffDashboardResponse(
                                revenue,
                                orders,
                                productsSold,
                                "IN_SHIFT",
                                LocalDateTime.now(),
                                byHour);
        }
}
