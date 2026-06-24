package com.example.shop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id")
    private Long productId;

    @Column(name = "change_qty")
    private Integer changeQty;

    @Column(name = "type")
    private String type; // "PURCHASE_IN", "SALE_OUT", ...

    @Column(name = "related_id")
    private Long relatedId; // liên quan đến purchase_order id hoặc sale_id

    private String note;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
