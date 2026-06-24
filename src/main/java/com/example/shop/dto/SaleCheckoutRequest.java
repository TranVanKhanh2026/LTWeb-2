package com.example.shop.dto;

import lombok.Data;
import java.util.List;

@Data
public class SaleCheckoutRequest {
    private String saleNumber;
    private Long cashierId;
    private List<SaleItemRequest> items;
}
