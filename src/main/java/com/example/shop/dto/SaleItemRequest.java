package com.example.shop.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class SaleItemRequest {
    private Long productId;
    private Integer qty;
    private BigDecimal unitPrice;
}
