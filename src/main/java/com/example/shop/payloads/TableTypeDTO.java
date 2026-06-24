package com.example.shop.payloads;

import com.example.shop.entity.RestaurantTable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TableTypeDTO {
    private String name;
    private List<RestaurantTable> tables;
    private String description;
    private Long seatCount;
}
