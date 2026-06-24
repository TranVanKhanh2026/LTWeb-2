package com.example.shop.service;

import com.example.shop.entity.Product;
import com.example.shop.entity.PurchaseOrder;
import com.example.shop.payloads.CreatePurchaseOrderRequest;

import java.util.List;

public interface InventoryService {
    PurchaseOrder createPurchaseOrder(CreatePurchaseOrderRequest request);

    PurchaseOrder receivePurchaseOrder(Long id);

    List<PurchaseOrder> getAllPurchaseOrders();

    PurchaseOrder getPurchaseOrder(Long id);

    List<Product> getInventoryProducts();

    Product getProductInventory(Long productId);

    Product adjustStock(Long productId, int adjustQty);

}
