package com.example.shop.service.impl;

import com.example.shop.dto.CreateWasteRequest;
import com.example.shop.entity.Product;
import com.example.shop.entity.User;
import com.example.shop.entity.WasteRecord;
import com.example.shop.entity.enums.WasteStatus;
import com.example.shop.repository.ProductRepository;
import com.example.shop.repository.WasteRecordRepository;
import com.example.shop.service.WasteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class WasteServiceImpl implements WasteService {

    private final WasteRecordRepository wasteRepo;
    private final ProductRepository productRepo;

    public WasteServiceImpl(
            WasteRecordRepository wasteRepo,
            ProductRepository productRepo) {
        this.wasteRepo = wasteRepo;
        this.productRepo = productRepo;
    }

    /**
     * Tạo đề xuất hủy hàng (NHÂN VIÊN)
     */
    @Override
    public WasteRecord create(CreateWasteRequest req, User user) {

        Product product = productRepo.findById(req.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // ✅ Validate số lượng hủy
        if (req.getQuantity() == null || req.getQuantity() <= 0) {
            throw new RuntimeException("Waste quantity must be greater than 0");
        }

        if (req.getQuantity() > product.getQtyInStock()) {
            throw new RuntimeException("Waste quantity exceeds stock quantity");
        }

        WasteRecord w = new WasteRecord();
        w.setProduct(product);
        w.setQuantity(req.getQuantity());
        w.setReason(req.getReason());
        w.setNote(req.getNote());
        w.setBatchCode(req.getBatchCode());
        w.setExpiredDate(req.getExpiredDate());
        w.setImageUrl(req.getImageUrl());

        w.setStatus(WasteStatus.PENDING);
        w.setCreatedBy(user);
        w.setCreatedAt(LocalDateTime.now());

        return wasteRepo.save(w);
    }

    /**
     * Duyệt hủy hàng (QUẢN LÝ / ADMIN)
     */
    @Override
    public WasteRecord approve(Long id, User approver) {

        WasteRecord w = wasteRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Waste record not found"));

        if (w.getStatus() != WasteStatus.PENDING) {
            throw new RuntimeException("Waste record already processed");
        }

        Product product = w.getProduct();

        // ✅ Kiểm tra tồn kho tại thời điểm duyệt
        if (product.getQtyInStock() < w.getQuantity()) {
            throw new RuntimeException("Not enough stock to approve waste");
        }

        // 🔴 TRỪ TỒN KHO
        product.setQtyInStock(
                product.getQtyInStock() - w.getQuantity());

        w.setStatus(WasteStatus.APPROVED);
        w.setApprovedBy(approver);
        w.setApprovedAt(LocalDateTime.now());

        return w;
    }

    /**
     * Từ chối hủy hàng
     */
    @Override
    public WasteRecord reject(Long id, User approver, String note) {

        WasteRecord w = wasteRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Waste record not found"));

        if (w.getStatus() != WasteStatus.PENDING) {
            throw new RuntimeException("Waste record already processed");
        }

        w.setStatus(WasteStatus.REJECTED);
        w.setNote(note);
        w.setApprovedBy(approver);
        w.setApprovedAt(LocalDateTime.now());

        return w;
    }

    /**
     * Danh sách toàn bộ hủy hàng
     */
    @Override
    public List<WasteRecord> getAll() {
        return wasteRepo.findAll();
    }

    /**
     * Lọc hủy hàng theo thời gian / lý do
     */
    @Override
    public List<WasteRecord> filter(
            LocalDateTime from,
            LocalDateTime to,
            String reason) {
        return wasteRepo.filter(from, to, reason);
    }

    /**
     * Tổng giá trị hủy theo tháng
     */
    @Override
    public BigDecimal getMonthlyLoss(int month, int year) {
        BigDecimal loss = wasteRepo.totalLossByMonth(month, year);
        return loss != null ? loss : BigDecimal.ZERO;
    }
}
