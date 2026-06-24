package com.example.shop.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String sku;

    @Column(unique = true)
    private String barcode;

    @Column(name = "qr_code", unique = true) // ✅ THÊM - map đúng tên cột DB
    private String qrCode;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    private BigDecimal costPrice = BigDecimal.ZERO;
    private BigDecimal retailPrice = BigDecimal.ZERO;
    private Integer qtyInStock = 0;

    @Version
    @Column(nullable = false)
    private long version;

    private Integer reorderLevel = 0;
    private String image;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long updatedBy;
}