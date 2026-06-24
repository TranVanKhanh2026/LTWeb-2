package com.example.shop.repository;

import com.example.shop.entity.Order;
import com.example.shop.entity.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;
import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("""
                SELECT COALESCE(SUM(o.totalPrice), 0)
                FROM Order o
                WHERE o.status = :status
                AND o.createdAt BETWEEN :start AND :end
            """)
    BigDecimal sumRevenueToday(
            OrderStatus status,
            LocalDateTime start,
            LocalDateTime end);

    @Query("""
                SELECT COUNT(o)
                FROM Order o
                WHERE o.status = :status
                AND o.createdAt BETWEEN :start AND :end
            """)
    long countOrdersToday(
            OrderStatus status,
            LocalDateTime start,
            LocalDateTime end);

    @Query("""
                SELECT HOUR(o.createdAt), COUNT(o)
                FROM Order o
                WHERE o.status = :status
                AND o.createdAt BETWEEN :start AND :end
                GROUP BY HOUR(o.createdAt)
                ORDER BY HOUR(o.createdAt)
            """)
    List<Object[]> ordersByHour(
            OrderStatus status,
            LocalDateTime start,
            LocalDateTime end);

    @Query("""
            SELECT o FROM Order o
            JOIN FETCH o.user
            JOIN FETCH o.table
            JOIN FETCH o.orderItems oi
            JOIN FETCH oi.product
            WHERE o.id = :id
            """)
    Optional<Order> findByIdWithItems(@Param("id") Long id);

    @Query("""
                SELECT o FROM Order o
                JOIN FETCH o.orderItems oi
                JOIN FETCH oi.product
                WHERE o.table.id = :tableId
                ORDER BY o.createdAt DESC
            """)
    List<Order> findLatestOrderByTable(@Param("tableId") Long tableId);

    /**
     * Tổng tiền (totalPrice) cho các đơn theo status trong khoảng thời gian.
     * Trả về null nếu không có hàng => caller nên xử lý null thành BigDecimal.ZERO
     */
    @Query("""
            SELECT COALESCE(SUM(o.totalPrice), 0)
            FROM Order o
            WHERE o.status = :status
              AND o.createdAt BETWEEN :start AND :end
            """)
    BigDecimal sumTotalByStatusAndDate(
            @Param("status") OrderStatus status,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    /**
     * Đếm số đơn theo status trong khoảng thời gian.
     */
    @Query("""
            SELECT COALESCE(COUNT(o), 0)
            FROM Order o
            WHERE o.status = :status
              AND o.createdAt BETWEEN :start AND :end
            """)
    Long countByStatusAndDate(
            @Param("status") OrderStatus status,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);
}
