package com.example.shop.payloads;

import lombok.Data;

import java.util.List;

/**
 * Request payload to create a purchase order.
 */
@Data
public class CreatePurchaseOrderRequest {
    private Long supplierId; // optional
    private Long createdByUserId; // user id who created PO
    private List<PurchaseItemRequest> items;
}
