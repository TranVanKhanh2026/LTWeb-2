package com.example.shop.payloads;

import lombok.Data;

@Data
public class ReceivePurchaseOrderRequest {
    private Long performedByUserId;
}
