package com.example.shop.entity;

import com.example.shop.entity.enums.TableStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor

@Table(name = "restaurant_table")
public class RestaurantTable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "table_id") // ✅ MAP ĐÚNG
    private Long id;

    @Column(name = "number_table") // ✅ MAP ĐÚNG
    private Long tableNumber;

    @Column(name = "seat_count") // ✅ MAP ĐÚNG
    private Integer capacity;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TableStatus status;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "table_type_id", nullable = false)
    private TableType tableType;

}
