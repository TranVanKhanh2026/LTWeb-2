package com.example.shop.payloads.request;

import lombok.Data;
import java.util.List;

@Data
public class CheckoutRequest {
    private String paymentMethod; // CASH | TRANSFER
    private List<CheckoutItemRequest> items;
    private Long tableId; // ✅ THÊM TRƯỜNG NÀY (có thể null)
}