package com.example.shop.controller;

import com.example.shop.payloads.ProductDTO;
import com.example.shop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ProductController {

    @Autowired
    private ProductService productService;

    // Public endpoint
    @GetMapping("/public/products")
    public ResponseEntity<List<ProductDTO>> getPublicProducts() {
        List<ProductDTO> list = productService.getAllPublicProducts();
        return ResponseEntity.ok(list);
    }
}
