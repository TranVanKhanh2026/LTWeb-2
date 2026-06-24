package com.example.shop.repository;

import com.example.shop.entity.OrderItem;
import com.example.shop.entity.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("""
                SELECT COALESCE(SUM(oi.quantity), 0)
                FROM OrderItem oi
                JOIN oi.order o
                WHERE o.status = :status
                AND o.createdAt BETWEEN :start AND :end
            """)
    long sumProductsSold(
            OrderStatus status,
            LocalDateTime start,
            LocalDateTime end);
}
