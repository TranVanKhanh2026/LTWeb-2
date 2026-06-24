package com.example.shop.service.impl;

import com.example.shop.entity.*;
import com.example.shop.repository.*;
import com.example.shop.service.StaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class StaffServiceImpl implements StaffService {

    private final UserRepo userRepo;
    private final EmployeeProfileRepository profileRepo;
    private final WorkScheduleRepository scheduleRepo;
    private final SalaryRecordRepository salaryRepo;

    /**
     * ✅ FIX: Trả về Page thay vì List
     */
    @Override
    public Page<EmployeeProfile> getAllStaffPaged(Pageable pageable) {
        return profileRepo.findAll(pageable);
    }

    @Override
    public List<EmployeeProfile> getAllStaff() {
        return profileRepo.findAll();
    }

    @Override
    public EmployeeProfile saveProfile(Long userId, EmployeeProfile profile) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        // Kiểm tra xem user đã có profile chưa
        EmployeeProfile existingProfile = profileRepo.findByUser_Id(userId).orElse(null);

        if (existingProfile != null) {
            // Update existing profile
            existingProfile.setEmployeeCode(profile.getEmployeeCode());
            existingProfile.setPosition(profile.getPosition());
            existingProfile.setBaseSalary(profile.getBaseSalary());
            existingProfile.setAllowance(profile.getAllowance());
            existingProfile.setJoinedDate(profile.getJoinedDate());
            existingProfile.setDob(profile.getDob());
            existingProfile.setAddress(profile.getAddress());
            return profileRepo.save(existingProfile);
        } else {
            // Create new profile
            profile.setUser(user);
            profile.setUserId(userId);
            return profileRepo.save(profile);
        }
    }

    /**
     * ✅ FIX: Implement delete method
     */
    @Override
    public void deleteProfile(Long userId) {
        EmployeeProfile profile = profileRepo.findByUser_Id(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found for userId: " + userId));
        profileRepo.delete(profile);
    }

    @Override
    public WorkSchedule addSchedule(Long userId, WorkSchedule schedule) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        schedule.setUser(user);
        return scheduleRepo.save(schedule);
    }

    @Override
    public SalaryRecord calculateSalary(Long userId, String yearMonth) {
        EmployeeProfile profile = profileRepo.findByUser_Id(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found for userId=" + userId));

        YearMonth ym = YearMonth.parse(yearMonth);
        LocalDate from = ym.atDay(1);
        LocalDate to = ym.atEndOfMonth();

        List<WorkSchedule> schedules = scheduleRepo.findByUserIdAndWorkDateBetween(userId, from, to);

        int workingDays = schedules.size();

        BigDecimal dailySalary = profile.getBaseSalary()
                .divide(BigDecimal.valueOf(26), BigDecimal.ROUND_HALF_UP);

        BigDecimal total = dailySalary.multiply(BigDecimal.valueOf(workingDays))
                .add(profile.getAllowance());

        SalaryRecord record = new SalaryRecord();
        record.setUser(profile.getUser());
        record.setYearMonth(yearMonth);
        record.setBaseSalary(profile.getBaseSalary());
        record.setAllowance(profile.getAllowance());
        record.setWorkingDays(workingDays);
        record.setTotalSalary(total);

        return salaryRepo.save(record);
    }
}