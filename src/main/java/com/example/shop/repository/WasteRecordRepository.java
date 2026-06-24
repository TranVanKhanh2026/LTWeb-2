package com.example.shop.repository;

import com.example.shop.entity.WasteRecord;
import com.example.shop.entity.enums.WasteStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface WasteRecordRepository extends JpaRepository<WasteRecord, Long> {

    List<WasteRecord> findByStatus(WasteStatus status);

    @Query("""
                SELECT w FROM WasteRecord w
                WHERE (:from IS NULL OR w.createdAt >= :from)
                  AND (:to IS NULL OR w.createdAt <= :to)
                  AND (:reason IS NULL OR w.reason = :reason)
            """)
    List<WasteRecord> filter(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("reason") String reason);

    @Query("""
                SELECT COALESCE(SUM(w.quantity * p.costPrice), 0)
                FROM WasteRecord w
                JOIN w.product p
                WHERE w.status = com.example.shop.entity.enums.WasteStatus.APPROVED
                  AND FUNCTION('MONTH', w.createdAt) = :month
                  AND FUNCTION('YEAR', w.createdAt) = :year
            """)
    BigDecimal totalLossByMonth(@Param("month") int month,
            @Param("year") int year);

}
