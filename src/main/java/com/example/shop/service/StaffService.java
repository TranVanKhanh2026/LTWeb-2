package com.example.shop.service;

import com.example.shop.entity.EmployeeProfile;
import com.example.shop.entity.SalaryRecord;
import com.example.shop.entity.WorkSchedule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface StaffService {

    // ✅ Thay đổi: Hỗ trợ phân trang
    Page<EmployeeProfile> getAllStaffPaged(Pageable pageable);

    List<EmployeeProfile> getAllStaff(); // Giữ lại cho backward compatibility

    EmployeeProfile saveProfile(Long userId, EmployeeProfile profile);

    // ✅ Thêm method delete
    void deleteProfile(Long userId);

    WorkSchedule addSchedule(Long userId, WorkSchedule schedule);

    SalaryRecord calculateSalary(Long userId, String yearMonth);
}