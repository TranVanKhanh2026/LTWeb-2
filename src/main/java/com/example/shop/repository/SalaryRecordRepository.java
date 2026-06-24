package com.example.shop.repository;

import com.example.shop.entity.SalaryRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SalaryRecordRepository extends JpaRepository<SalaryRecord, Long> {

    Optional<SalaryRecord> findByUserIdAndYearMonth(Long userId, String yearMonth);
}
