package com.example.shop.payloads;

import com.example.shop.entity.Category;
import com.example.shop.entity.OrderItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;


import java.math.BigDecimal;
import java.util.List;
@AllArgsConstructor
@NoArgsConstructor
@Data
public class MenuItemDTO {
    private String name;
    private BigDecimal price;
    private String description;
    private List<MultipartFile> files;
    private Category category;
    private List<OrderItem> orderItems;
}
