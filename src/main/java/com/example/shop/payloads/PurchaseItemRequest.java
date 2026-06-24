package com.example.shop.payloads;

import lombok.Data;

import java.math.BigDecimal;

/**
 * PurchaseItemRequest - trong PO frontend có thể gửi:
 * - productId (nếu sản phẩm đã tồn tại)
 * - hoặc productSku + productName (nếu hàng mới, chưa có trong bảng products)
 */
@Data
public class PurchaseItemRequest {
    private Long productId; // optional, prefer this if known
    private String productSku; // optional, used to find/create product
    private String productName; // optional, used when creating new product
    private Integer qty;
    private BigDecimal unitPrice;
}
