package com.example.shop.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "images")
public class Image {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String imageUrl;
    private String altText;
    @ManyToOne
    @JoinColumn(name = "menuImage", nullable = false)
    private MenuItem menuItem;

    @ManyToOne
    @JoinColumn(name = "tableImage")
    private RestaurantTable restaurantTable;

    @ManyToOne
    @JoinColumn(name = "categoryMenuImage")
    private Category category;
}
