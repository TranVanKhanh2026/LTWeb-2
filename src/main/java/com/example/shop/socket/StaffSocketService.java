package com.example.shop.socket;

import com.example.shop.dto.StaffDashboardResponse;
import com.example.shop.service.StaffDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StaffSocketService {

    private final SimpMessagingTemplate messagingTemplate;
    private final StaffDashboardService dashboardService;

    public void pushDashboardUpdate() {
        System.out.println("🔥 PUSH STAFF DASHBOARD WS");

        StaffDashboardResponse data = dashboardService.getDashboard();
        messagingTemplate.convertAndSend(
                "/topic/staff/dashboard",
                data);
    }
}
