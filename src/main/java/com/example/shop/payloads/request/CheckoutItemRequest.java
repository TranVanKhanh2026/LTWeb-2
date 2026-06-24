package com.example.shop.payloads.request;

import lombok.Data;

@Data
public class CheckoutItemRequest {
    private Long productId;
    private int quantity;
}
