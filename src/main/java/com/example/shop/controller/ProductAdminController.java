package com.example.shop.controller;

import com.example.shop.entity.Product;
import com.example.shop.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.IOException;

@RestController
@RequestMapping("/api/admin/products")
@CrossOrigin(origins = "http://localhost:3000") // chỉnh nếu frontend ở địa chỉ khác
public class ProductAdminController {

    @Autowired
    private ProductRepository productRepository;
    private static final String UPLOAD_DIR = "uploads/products/";

    private String saveImage(MultipartFile file) {
        try {
            Files.createDirectories(Paths.get(UPLOAD_DIR));

            String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path path = Paths.get(UPLOAD_DIR + filename);

            Files.write(path, file.getBytes());

            // URL frontend sẽ dùng
            return "/uploads/products/" + filename;

        } catch (IOException e) {
            throw new RuntimeException("Không thể lưu ảnh", e);
        }
    }

    // LIST ALL - ADMIN only
    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<Product>> listAll() {
        List<Product> all = productRepository.findAll();
        return ResponseEntity.ok(all);
    }

    // GET single
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> getOne(@PathVariable Long id) {
        Optional<Product> p = productRepository.findById(id);
        return p.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // CREATE (multipart for image)
    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> create(
            @RequestParam String name,
            @RequestParam(required = false) String sku,
            @RequestParam(required = false) String barcode,
            @RequestParam(required = false) String qrCode,
            @RequestParam(required = false) BigDecimal retailPrice,
            @RequestParam(required = false) Integer qtyInStock,
            @RequestParam(required = false) String description,
            @RequestPart(required = false) MultipartFile image) {
        Product p = new Product();
        p.setName(name);
        p.setSku(sku);
        p.setBarcode(barcode);
        p.setQrCode(qrCode);
        p.setRetailPrice(retailPrice != null ? retailPrice : BigDecimal.ZERO);
        p.setQtyInStock(qtyInStock != null ? qtyInStock : 0);
        p.setDescription(description);

        // Simple: if you want to save image, implement storage and set p.setImage(url)
        if (image != null && !image.isEmpty()) {
            String imageUrl = saveImage(image);
            p.setImage(imageUrl);
        }

        Product saved = productRepository.save(p);
        return ResponseEntity.ok(saved);
    }

    // UPDATE
    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String sku,
            @RequestParam(required = false) String barcode,
            @RequestParam(required = false) String qrCode,
            @RequestParam(required = false) BigDecimal retailPrice,
            @RequestParam(required = false) Integer qtyInStock,
            @RequestParam(required = false) String description,
            @RequestPart(required = false) MultipartFile image) {
        Optional<Product> op = productRepository.findById(id);
        if (op.isEmpty())
            return ResponseEntity.notFound().build();

        Product p = op.get();
        if (name != null)
            p.setName(name);
        if (sku != null)
            p.setSku(sku);
        if (barcode != null)
            p.setBarcode(barcode);
        if (qrCode != null)
            p.setQrCode(qrCode);
        if (retailPrice != null)
            p.setRetailPrice(retailPrice);
        if (qtyInStock != null)
            p.setQtyInStock(qtyInStock);
        if (description != null)
            p.setDescription(description);

        if (image != null && !image.isEmpty()) {
            String imageUrl = saveImage(image);
            p.setImage(imageUrl);
        }

        Product saved = productRepository.save(p);
        return ResponseEntity.ok(saved);
    }

    // DELETE
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!productRepository.existsById(id))
            return ResponseEntity.notFound().build();
        productRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
