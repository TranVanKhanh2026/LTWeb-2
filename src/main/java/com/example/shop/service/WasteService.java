package com.example.shop.service;

import com.example.shop.dto.CreateWasteRequest;
import com.example.shop.entity.User;
import com.example.shop.entity.WasteRecord;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface WasteService {

    WasteRecord create(CreateWasteRequest request, User user);

    WasteRecord approve(Long id, User approver);

    WasteRecord reject(Long id, User approver, String note);

    List<WasteRecord> getAll();

    List<WasteRecord> filter(LocalDateTime from, LocalDateTime to, String reason);

    BigDecimal getMonthlyLoss(int month, int year);
}
