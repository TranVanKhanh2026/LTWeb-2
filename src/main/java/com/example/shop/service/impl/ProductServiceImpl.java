package com.example.shop.service.impl;

import com.example.shop.entity.Product;
import com.example.shop.payloads.ProductDTO;
import com.example.shop.payloads.request.CheckoutItemRequest;
import com.example.shop.payloads.request.CheckoutRequest;
import com.example.shop.repository.ProductRepository;
import com.example.shop.service.ProductService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Override
    public List<ProductDTO> getAllPublicProducts() {
        List<Product> products = productRepository.findAll();
        return products.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void processCheckout(CheckoutRequest request) {
        for (CheckoutItemRequest item : request.getItems()) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm ID = " + item.getProductId()));

            if (product.getQtyInStock() < item.getQuantity()) {
                throw new RuntimeException(
                        "Sản phẩm '" + product.getName() + "' không đủ tồn kho");
            }

            product.setQtyInStock(product.getQtyInStock() - item.getQuantity());
            productRepository.save(product);
        }
    }

    // ✅ FIXED: Map đầy đủ các field bao gồm barcode, qrCode, category
    private ProductDTO toDto(Product p) {
        return new ProductDTO(
                p.getId(),
                p.getSku(),
                p.getBarcode(), // ✅ THÊM
                p.getQrCode(), // ✅ THÊM
                p.getName(),
                p.getDescription(),
                p.getRetailPrice(),
                p.getQtyInStock(),
                p.getImage(),
                p.getCategory() != null ? p.getCategory().getName() : "food" // ✅ THÊM
        );
    }
}