package com.example.shop.controller;

import com.example.shop.entity.EmployeeProfile;
import com.example.shop.entity.SalaryRecord;
import com.example.shop.entity.WorkSchedule;
import com.example.shop.service.StaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;

    /**
     * ✅ FIX: Trả về định dạng phân trang đúng chuẩn
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllStaff(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<EmployeeProfile> staffPage = staffService.getAllStaffPaged(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("content", staffPage.getContent());
        response.put("totalElements", staffPage.getTotalElements());
        response.put("totalPages", staffPage.getTotalPages());
        response.put("currentPage", staffPage.getNumber());
        response.put("pageSize", staffPage.getSize());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{userId}/profile")
    public ResponseEntity<EmployeeProfile> saveProfile(
            @PathVariable Long userId,
            @RequestBody EmployeeProfile profile) {
        return ResponseEntity.ok(staffService.saveProfile(userId, profile));
    }

    /**
     * ✅ FIX: Thêm endpoint PUT để update
     */
    @PutMapping("/{userId}/profile")
    public ResponseEntity<EmployeeProfile> updateProfile(
            @PathVariable Long userId,
            @RequestBody EmployeeProfile profile) {
        return ResponseEntity.ok(staffService.saveProfile(userId, profile));
    }

    /**
     * ✅ FIX: Thêm endpoint DELETE
     */
    @DeleteMapping("/{userId}/profile")
    public ResponseEntity<Void> deleteProfile(@PathVariable Long userId) {
        staffService.deleteProfile(userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{userId}/schedule")
    public ResponseEntity<WorkSchedule> addSchedule(
            @PathVariable Long userId,
            @RequestBody WorkSchedule schedule) {
        return ResponseEntity.ok(staffService.addSchedule(userId, schedule));
    }

    @GetMapping("/{userId}/salary")
    public ResponseEntity<SalaryRecord> calculateSalary(
            @PathVariable Long userId,
            @RequestParam String month) {
        return ResponseEntity.ok(staffService.calculateSalary(userId, month));
    }
}