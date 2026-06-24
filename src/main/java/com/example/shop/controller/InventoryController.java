package com.example.shop.controller;

import com.example.shop.entity.Product;
import com.example.shop.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * InventoryController – quản lý tồn kho
 * Nếu sau này bạn có thêm:
 * - Stock adjustment
 * - Stock history
 * - Export stock
 * - Dashboard tồn kho
 * thì cho vào đây.
 */
@RestController
@RequestMapping("/api/admin/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    /**
     * GET: Lấy danh sách tất cả sản phẩm và tồn kho hiện tại.
     * Dùng cho màn hình Inventory Dashboard.
     */
    @GetMapping("/products")
    public ResponseEntity<List<Product>> getAllInventoryProducts() {
        return ResponseEntity.ok(inventoryService.getInventoryProducts());
    }

    /**
     * GET: Lấy tồn kho của 1 sản phẩm (chi tiết).
     */
    @GetMapping("/products/{productId}")
    public ResponseEntity<Product> getProductInventory(@PathVariable Long productId) {
        return ResponseEntity.ok(inventoryService.getProductInventory(productId));
    }

    /**
     * POST: Điều chỉnh tồn kho (Stock Adjustment)
     */
    @PostMapping("/products/{productId}/adjust")
    public ResponseEntity<Product> adjustStock(
            @PathVariable Long productId,
            @RequestParam int adjustQty) {

        Product updated = inventoryService.adjustStock(productId, adjustQty);
        return ResponseEntity.ok(updated);
    }

}
