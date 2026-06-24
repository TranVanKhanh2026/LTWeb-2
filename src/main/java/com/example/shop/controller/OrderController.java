package com.example.shop.controller;

import com.example.shop.entity.Order;
import com.example.shop.exception.OutOfStockException;
import com.example.shop.exception.ResourceNotFoundException;
import com.example.shop.payloads.reponse.CheckoutResponse;
import com.example.shop.payloads.request.CheckoutRequest;
import com.example.shop.repository.OrderRepository;
import com.example.shop.repository.UserRepo;
import com.example.shop.service.OrderService;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.example.shop.exception.BadRequestException;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderRepository orderRepository;

    private final UserRepo userRepo;

    private final OrderService orderService;

    /**
     * POS CHECKOUT
     */
    @PostMapping("/pos/checkout")
    public ResponseEntity<?> checkout(
            @RequestBody CheckoutRequest request,
            Authentication authentication) {

        // 1) Authentication check
        if (authentication == null || !authentication.isAuthenticated()) {
            Map<String, Object> body = Map.of(
                    "status", false,
                    "message", "Bạn phải đăng nhập để thực hiện thanh toán");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body); // 401 - case 40
        }

        // 2) Resolve userId
        String email = authentication.getName();
        Long userId = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();

        // 3) Validate tableId presence (if your CheckoutRequest requires it)
        if (request.getTableId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", false, "message", "tableId là bắt buộc"));
        }

        try {
            Order order = orderService.processCheckout(request, userId, request.getTableId());
            Map<String, Object> resp = new HashMap<>();
            resp.put("status", true);
            resp.put("message", "Checkout success");
            resp.put("orderId", order.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(resp); // 201
        } catch (BadRequestException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", false, "message", e.getMessage()));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("status", false, "message", e.getMessage()));
        } catch (OutOfStockException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("status", false, "message", e.getMessage()));
        } catch (Exception e) {
            log.error("Checkout failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", false, "message", "Lỗi server khi checkout"));
        }
    }

    /**
     * XUẤT BILL PDF
     */
    @GetMapping(value = "/employee/staff/orders/{orderId}/bill", produces = MediaType.APPLICATION_PDF_VALUE)
    public void getBill(
            @PathVariable Long orderId,
            HttpServletResponse response) {
        byte[] pdf = orderService.generateBillPdf(orderId);

        response.setContentType(MediaType.APPLICATION_PDF_VALUE);
        response.setHeader(
                HttpHeaders.CONTENT_DISPOSITION,
                "inline; filename=bill-" + orderId + ".pdf");

        try {
            response.getOutputStream().write(pdf);
            response.flushBuffer();
        } catch (Exception e) {
            throw new RuntimeException("Cannot write PDF", e);
        }
    }

    @GetMapping("/employee/tables/{id}/order")
    public Order getCurrentOrderByTable(@PathVariable Long id) {
        return orderRepository.findLatestOrderByTable(id)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Bàn chưa có order"));
    }

    /**
     * ⚠️ Demo – bạn thay bằng UserRepo lookup
     */
    private Long getUserIdFromAuth(String email) {
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();
    }

}
