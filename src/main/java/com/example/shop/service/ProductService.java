package com.example.shop.service;

import com.example.shop.payloads.ProductDTO;
import com.example.shop.payloads.request.CheckoutRequest;

import java.util.List;

public interface ProductService {

    // PUBLIC – dùng cho POS load sản phẩm
    List<ProductDTO> getAllPublicProducts();

    // POS – trừ tồn kho sau thanh toán
    void processCheckout(CheckoutRequest request);
}
