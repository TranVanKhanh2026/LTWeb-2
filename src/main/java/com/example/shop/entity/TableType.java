package com.example.shop.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "table_types") // ✅ Đổi tên bảng cho đúng quy ước
public class TableType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // ✅ Đổi Id -> id (quy ước Java)

    @Column(nullable = false)
    @Size(min = 1, message = "The name type of table cannot be empty")
    private String name;

    @OneToMany(mappedBy = "tableType", cascade = CascadeType.ALL, orphanRemoval = false)
    @JsonIgnore
    private List<RestaurantTable> tables = new ArrayList<>();

    @Size(max = 255)
    private String description;

    @NotNull(message = "The number of seat has to be greater than zero")
    private Integer seatCount; // ✅ Đổi Long -> Integer (phù hợp hơn cho số ghế)
}