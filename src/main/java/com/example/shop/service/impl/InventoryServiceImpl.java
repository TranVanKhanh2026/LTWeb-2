package com.example.shop.service.impl;

import com.example.shop.entity.Product;
import com.example.shop.entity.PurchaseItem;
import com.example.shop.entity.PurchaseOrder;
import com.example.shop.entity.Supplier;
import com.example.shop.payloads.CreatePurchaseOrderRequest;
import com.example.shop.payloads.PurchaseItemRequest;
import com.example.shop.repository.ProductRepository;
import com.example.shop.repository.PurchaseItemRepository;
import com.example.shop.repository.PurchaseOrderRepository;
import com.example.shop.repository.SupplierRepository;
import com.example.shop.repository.UserRepo;
import com.example.shop.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * InventoryServiceImpl
 * - Create PO (support productId OR productSku)
 * - Receive PO (auto get logged-in admin)
 * - Adjust stock
 */
@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseItemRepository purchaseItemRepository;
    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final UserRepo userRepo;

    /**
     * ===== COMMON =====
     * Get current logged-in userId from Spring Security
     */
    private Long getCurrentUserId() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof UserDetails userDetails) {

            String loginValue = userDetails.getUsername();
            // loginValue = email HOẶC phone (tuỳ hệ thống bạn config)

            return userRepo.findByEmail(loginValue)
                    .or(() -> userRepo.findByPhone(loginValue))
                    .orElseThrow(() -> new RuntimeException("User not found with email/phone: " + loginValue))
                    .getId();
        }

        throw new RuntimeException("Invalid authentication principal");
    }

    /**
     * ===== CREATE PURCHASE ORDER =====
     */
    @Override
    @Transactional
    public PurchaseOrder createPurchaseOrder(CreatePurchaseOrderRequest request) {

        if (request == null || request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("items must not be empty");
        }

        // validate items + prevent duplicate product
        Set<String> seenKeys = new HashSet<>();
        for (PurchaseItemRequest it : request.getItems()) {

            if (it == null) {
                throw new IllegalArgumentException("item cannot be null");
            }

            if (it.getProductId() == null &&
                    (it.getProductSku() == null || it.getProductSku().isBlank())) {
                throw new IllegalArgumentException("productId or productSku is required");
            }

            if (it.getQty() == null || it.getQty() <= 0) {
                throw new IllegalArgumentException("qty must be > 0");
            }

            if (it.getUnitPrice() == null || it.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("unitPrice must be >= 0");
            }

            String key = (it.getProductId() != null)
                    ? "ID:" + it.getProductId()
                    : "SKU:" + it.getProductSku().trim().toUpperCase();

            if (!seenKeys.add(key)) {
                throw new IllegalArgumentException("Duplicate product in items: " + key);
            }
        }

        Long currentUserId = getCurrentUserId();

        PurchaseOrder po = new PurchaseOrder();
        po.setCreatedBy(currentUserId);
        po.setCreatedAt(LocalDateTime.now());
        po.setStatus("PENDING");

        if (request.getSupplierId() != null) {
            Supplier supplier = supplierRepository
                    .findById(request.getSupplierId())
                    .orElse(null);
            po.setSupplier(supplier);
        }

        // generate PO number
        String base = "PO-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String poNumber = base;
        int suffix = 0;
        while (purchaseOrderRepository.findByPoNumber(poNumber).isPresent()) {
            suffix++;
            poNumber = base + "-" + suffix;
        }
        po.setPoNumber(poNumber);

        List<PurchaseItem> items = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (PurchaseItemRequest ir : request.getItems()) {

            Product product = null;

            if (ir.getProductId() != null) {
                product = productRepository.findById(ir.getProductId()).orElse(null);
            }

            if (product == null &&
                    ir.getProductSku() != null &&
                    !ir.getProductSku().isBlank()) {

                String sku = ir.getProductSku().trim();
                product = productRepository.findBySku(sku).orElse(null);

                if (product == null) {
                    Product newProduct = new Product();
                    newProduct.setSku(sku);
                    newProduct.setName(
                            ir.getProductName() != null && !ir.getProductName().isBlank()
                                    ? ir.getProductName()
                                    : sku);
                    newProduct.setQtyInStock(0);
                    newProduct.setCostPrice(ir.getUnitPrice());
                    newProduct.setRetailPrice(BigDecimal.ZERO);
                    newProduct.setCreatedAt(LocalDateTime.now());
                    newProduct.setUpdatedAt(LocalDateTime.now());
                    newProduct.setVersion(0L);

                    product = productRepository.save(newProduct);
                }
            }

            if (product == null) {
                throw new RuntimeException("Product not found");
            }

            PurchaseItem item = new PurchaseItem();
            item.setPurchaseOrder(po);
            item.setProduct(product);
            item.setQty(ir.getQty());
            item.setUnitPrice(ir.getUnitPrice());

            BigDecimal lineTotal = ir.getUnitPrice().multiply(BigDecimal.valueOf(ir.getQty()));
            item.setTotalPrice(lineTotal);

            items.add(item);
            totalAmount = totalAmount.add(lineTotal);
        }

        po.setItems(items);
        po.setTotalAmount(totalAmount);

        try {
            PurchaseOrder saved = purchaseOrderRepository.save(po);
            for (PurchaseItem it : saved.getItems()) {
                it.setPurchaseOrder(saved);
                purchaseItemRepository.save(it);
            }
            return saved;
        } catch (DataIntegrityViolationException e) {
            throw new RuntimeException("Duplicate or invalid data", e);
        }
    }

    /**
     * ===== RECEIVE PURCHASE ORDER =====
     */
    @Override
    @Transactional
    public PurchaseOrder receivePurchaseOrder(Long id) {

        // 🔴 PHẢI LOAD BẰNG FETCH JOIN
        PurchaseOrder po = purchaseOrderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new RuntimeException("PurchaseOrder not found: " + id));

        if ("RECEIVED".equalsIgnoreCase(po.getStatus())) {
            throw new RuntimeException("PurchaseOrder already received");
        }

        for (PurchaseItem item : po.getItems()) {
            Product product = item.getProduct();
            int currentStock = product.getQtyInStock() == null ? 0 : product.getQtyInStock();
            product.setQtyInStock(currentStock + item.getQty());
            product.setCostPrice(item.getUnitPrice());
            product.setUpdatedAt(LocalDateTime.now());
            productRepository.save(product);
        }

        po.setStatus("RECEIVED");
        po.setUpdatedBy(getCurrentUserId());
        po.setUpdatedAt(LocalDateTime.now());

        purchaseOrderRepository.save(po);

        // 🔴 LOAD LẠI PO ĐÃ FETCH ĐỦ (supplier + items + product)
        return purchaseOrderRepository.findByIdWithItems(id)
                .orElseThrow();
    }

    /**
     * ===== QUERY =====
     */
    @Override
    @Transactional(readOnly = true)
    public List<PurchaseOrder> getAllPurchaseOrders() {
        return purchaseOrderRepository.findAllWithItems();
    }

    @Override
    @Transactional(readOnly = true)
    public PurchaseOrder getPurchaseOrder(Long id) {
        return purchaseOrderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new RuntimeException("PurchaseOrder not found: " + id));
    }

    @Override
    public List<Product> getInventoryProducts() {
        return productRepository.findAll();
    }

    @Override
    public Product getProductInventory(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));
    }

    /**
     * ===== ADJUST STOCK =====
     */
    @Override
    @Transactional
    public Product adjustStock(Long productId, int adjustQty) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));

        int newStock = (product.getQtyInStock() == null ? 0 : product.getQtyInStock()) + adjustQty;

        if (newStock < 0) {
            throw new RuntimeException("Stock cannot be negative");
        }

        product.setQtyInStock(newStock);
        product.setUpdatedAt(LocalDateTime.now());
        product.setUpdatedBy(getCurrentUserId());

        return productRepository.save(product);
    }
}
