package com.example.shop.payloads;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private Long id;
    private String sku;
    private String barcode;
    private String qrCode;
    private String name;
    private String description;
    private BigDecimal retailPrice;
    private Integer qtyInStock;
    private String image;
    private String category;
}
