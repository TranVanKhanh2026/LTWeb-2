package com.example.shop.repository;

import com.example.shop.entity.EmployeeProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmployeeProfileRepository extends JpaRepository<EmployeeProfile, Long> {

    /**
     * ✅ Tìm profile theo userId
     */
    Optional<EmployeeProfile> findByUser_Id(Long userId);

    /**
     * ✅ Kiểm tra employeeCode đã tồn tại chưa
     */
    boolean existsByEmployeeCode(String employeeCode);
}