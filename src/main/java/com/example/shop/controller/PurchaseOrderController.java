package com.example.shop.controller;

import com.example.shop.entity.PurchaseOrder;
import com.example.shop.payloads.CreatePurchaseOrderRequest;
import com.example.shop.payloads.ReceivePurchaseOrderRequest;
import com.example.shop.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/admin/purchase-orders")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final InventoryService inventoryService;

    // Create PO
    @PostMapping
    public ResponseEntity<PurchaseOrder> createPO(@RequestBody CreatePurchaseOrderRequest request) {
        PurchaseOrder created = inventoryService.createPurchaseOrder(request);
        return ResponseEntity.created(URI.create("/api/admin/purchase-orders/" + created.getId())).body(created);
    }

    // List PO
    @GetMapping
    public ResponseEntity<List<PurchaseOrder>> getAllPOs() {
        return ResponseEntity.ok(inventoryService.getAllPurchaseOrders());
    }

    // Get PO detail
    @GetMapping("/{id}")
    public ResponseEntity<PurchaseOrder> getPO(@PathVariable Long id) {
        return ResponseEntity.ok(inventoryService.getPurchaseOrder(id));
    }

    // Receive PO
    @PostMapping("/{id}/receive")
    public ResponseEntity<PurchaseOrder> receivePurchaseOrder(@PathVariable Long id) {

        PurchaseOrder updated = inventoryService.receivePurchaseOrder(id);
        return ResponseEntity.ok(updated);
    }

}
