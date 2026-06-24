package com.example.shop.payloads;

import com.example.shop.entity.MenuItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CategoryDTO {
    private String name;
    private String description;
    private List<MenuItem> items;
}
