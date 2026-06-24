package com.example.shop.repository;

import com.example.shop.entity.WorkSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface WorkScheduleRepository extends JpaRepository<WorkSchedule, Long> {

    List<WorkSchedule> findByUserIdAndWorkDateBetween(
            Long userId,
            LocalDate from,
            LocalDate to);
}
