package com.example.shop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "sales")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String saleNumber; // mã hóa đơn

    private Long cashierId; // id người bán

    private BigDecimal totalAmount = BigDecimal.ZERO;

    private String paymentMethod; // CASH, CARD, BANKING...

    private LocalDateTime createdAt;
}
