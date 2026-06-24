package com.example.shop.controller;

import com.example.shop.dto.CreateWasteRequest;
import com.example.shop.entity.User;
import com.example.shop.service.WasteService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class WasteController {

    private final WasteService wasteService;

    public WasteController(WasteService wasteService) {
        this.wasteService = wasteService;
    }

    @PostMapping("/waste")
    public ResponseEntity<?> create(
            @RequestBody CreateWasteRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(wasteService.create(request, user));
    }

    @GetMapping("/admin/waste")
    public ResponseEntity<?> list() {
        return ResponseEntity.ok(wasteService.getAll());
    }

    @GetMapping("/admin/waste/filter")
    public ResponseEntity<?> filter(
            @RequestParam(required = false) LocalDateTime from,
            @RequestParam(required = false) LocalDateTime to,
            @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(wasteService.filter(from, to, reason));
    }

    @PutMapping("/admin/waste/{id}/approve")
    public ResponseEntity<?> approve(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(wasteService.approve(id, user));
    }

    @PutMapping("/admin/waste/{id}/reject")
    public ResponseEntity<?> reject(
            @PathVariable Long id,
            @RequestParam String note,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(wasteService.reject(id, user, note));
    }

    @GetMapping("/admin/waste/report/monthly")
    public ResponseEntity<?> report(
            @RequestParam int month,
            @RequestParam int year) {
        return ResponseEntity.ok(
                Map.of("totalLoss", wasteService.getMonthlyLoss(month, year)));
    }
}
