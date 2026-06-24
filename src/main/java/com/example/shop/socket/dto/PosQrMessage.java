// src/main/java/com/example/shop/socket/dto/PosQrMessage.java
package com.example.shop.socket.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PosQrMessage {
    private String qrUrl;
    private long amount;
}
