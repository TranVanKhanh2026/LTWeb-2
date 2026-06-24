package com.example.shop.service;

import com.example.shop.entity.*;
import com.example.shop.entity.enums.OrderStatus;
import com.example.shop.entity.enums.TableStatus;
import com.example.shop.exception.BadRequestException;
import com.example.shop.exception.OutOfStockException;
import com.example.shop.exception.ResourceNotFoundException;
import com.example.shop.payloads.request.CheckoutRequest;
import com.example.shop.payloads.request.CheckoutItemRequest;
import com.example.shop.repository.*;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.example.shop.exception.APIException;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;
import com.example.shop.config.BillHellper;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepo userRepo;
    private final RestaurantTableRepository tableRepository;
    private final TableTypeRepository tableTypeRepository;

    @Transactional
    public Order processCheckout(CheckoutRequest request, Long userId, Long tableId) {

        // 1. Validate request basic
        if (request == null || request.getItems() == null || request.getItems().isEmpty()) {
            throw new BadRequestException("Giỏ hàng trống");
        }

        // 2. Validate user
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // 3. Table: nếu không có tableId hoặc table không tồn tại -> tạo/throw tùy
        // nghiệp vụ
        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("RestaurantTable", "id", tableId));

        // 4. Bàn phải đang OCCUPIED mới được checkout (theo nghiệp vụ bạn gửi)
        if (table.getStatus() != TableStatus.OCCUPIED) {
            throw new BadRequestException("Bàn chưa được nhận khách");
        }

        // 5. Process item list: validate, compute totals, reserve stock
        BigDecimal totalPrice = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        // We'll track products to update stock after all checks
        Map<Product, Integer> stockDelta = new HashMap<>();

        for (CheckoutItemRequest itemReq : request.getItems()) {
            // Validate fields
            if (itemReq == null) {
                throw new BadRequestException("Item không hợp lệ");
            }
            if (itemReq.getProductId() == null) {
                throw new BadRequestException("productId không được để trống");
            }
            if (itemReq.getQuantity() <= 0) {
                throw new BadRequestException("Số lượng phải lớn hơn 0");
            }

            // Load product
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "id", itemReq.getProductId()));

            // Check stock
            int available = Optional.ofNullable(product.getQtyInStock()).orElse(0);
            if (available < itemReq.getQuantity()) {
                throw new OutOfStockException(String.format("Sản phẩm '%s' chỉ còn %d", product.getName(), available));
            }

            // Price calculation (use retailPrice; if you have sale logic, insert here)
            BigDecimal unitPrice = product.getRetailPrice() == null ? BigDecimal.ZERO : product.getRetailPrice();
            BigDecimal itemTotal = unitPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity()));

            // Build order item
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(null); // will set after order created
            orderItem.setProduct(product);
            orderItem.setQuantity(itemReq.getQuantity());
            orderItem.setPrice(itemTotal); // price for the line (unit * qty)

            orderItems.add(orderItem);
            totalPrice = totalPrice.add(itemTotal);

            // accumulate stock change
            stockDelta.put(product, stockDelta.getOrDefault(product, 0) + itemReq.getQuantity());
        }

        // 6. Update stock (reserve / subtract)
        for (Map.Entry<Product, Integer> e : stockDelta.entrySet()) {
            Product p = e.getKey();
            int qtyToSubtract = e.getValue();
            int newStock = Optional.ofNullable(p.getQtyInStock()).orElse(0) - qtyToSubtract;
            if (newStock < 0) { // double-check
                throw new OutOfStockException("Không đủ tồn kho cho sản phẩm: " + p.getName());
            }
            p.setQtyInStock(newStock);
            productRepository.save(p);
            log.info("Updated stock for {}: {}", p.getName(), newStock);
        }

        // 7. Create Order and persist
        Order order = new Order();
        order.setUser(user);
        order.setTable(table);
        order.setStatus(OrderStatus.PAID);
        order.setCreatedAt(LocalDateTime.now());
        order.setTotalPrice(totalPrice);

        // attach order to items
        for (OrderItem oi : orderItems) {
            oi.setOrder(order);
        }
        order.setOrderItems(orderItems);

        Order saved = orderRepository.save(order);

        // 8. Return saved order
        return saved;
    }

    public byte[] generateBillPdf(Long orderId) {

        Order order = orderRepository.findByIdWithItems(orderId)
                .orElseThrow(() -> new APIException("Order not found"));

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Document document = new Document(PageSize.A5, 20, 20, 20, 20);
            PdfWriter.getInstance(document, out);
            document.open();

            Font normal = new Font(Font.HELVETICA, 9);
            Font bold = new Font(Font.HELVETICA, 9, Font.BOLD);
            Font title = new Font(Font.HELVETICA, 12, Font.BOLD);

            // ===== HEADER =====
            Paragraph shop = new Paragraph("Khanh Xiao", bold);
            shop.setAlignment(Element.ALIGN_CENTER);
            document.add(shop);

            document.add(new Paragraph("23/57 Thái Thịnh,Phước Long B, Thành Phố Hồ Chí Minh", normal));
            document.add(new Paragraph("0327568095", normal));

            Paragraph billTitle = new Paragraph("HÓA ĐƠN THANH TOÁN", title);
            billTitle.setAlignment(Element.ALIGN_CENTER);
            billTitle.setSpacingBefore(8);
            document.add(billTitle);

            document.add(new Paragraph("Số HD: " + order.getId(), normal));
            document.add(Chunk.NEWLINE);

            // ===== INFO =====
            document.add(new Paragraph("Ngày: " + order.getCreatedAt(), normal));
            document.add(new Paragraph("Bàn: " + order.getTable().getTableNumber(), normal));
            document.add(new Paragraph("Thu ngân: " + order.getUser().getEmail(), normal));
            document.add(Chunk.NEWLINE);

            // ===== LINE =====
            document.add(new LineSeparator());

            // ===== ITEMS TABLE =====
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[] { 4, 1, 2, 2 });
            BillHellper billHellper = new BillHellper();
            billHellper.addCell(table, "Tên sản phẩm", bold, Element.ALIGN_LEFT);
            billHellper.addCell(table, "SL", bold, Element.ALIGN_CENTER);
            billHellper.addCell(table, "Đơn giá", bold, Element.ALIGN_RIGHT);
            billHellper.addCell(table, "Thành tiền", bold, Element.ALIGN_RIGHT);

            document.add(new LineSeparator());

            for (OrderItem item : order.getOrderItems()) {
                billHellper.addCell(table, item.getProduct().getName(), normal, Element.ALIGN_LEFT);
                billHellper.addCell(table, String.valueOf(item.getQuantity()), normal, Element.ALIGN_CENTER);
                billHellper.addCell(table, billHellper.formatMoney(item.getPrice()), normal, Element.ALIGN_RIGHT);
                billHellper.addCell(
                        table,
                        billHellper.formatMoney(item.getPrice()),
                        normal,
                        Element.ALIGN_RIGHT);

            }

            document.add(table);
            document.add(new LineSeparator());
            // ===== TOTAL =====
            document.add(billHellper.totalLine("Thành tiền", order.getTotalPrice(), normal));

            document.add(Chunk.NEWLINE);

            // ===== FOOTER =====
            Paragraph thanks = new Paragraph("Trân trọng cảm ơn!", bold);
            thanks.setAlignment(Element.ALIGN_CENTER);
            document.add(thanks);

            Paragraph note = new Paragraph("(Hóa đơn chưa bao gồm thuế GTGT)", normal);
            note.setAlignment(Element.ALIGN_CENTER);
            document.add(note);

            document.close();
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Generate PDF failed", e);
        }
    }
}