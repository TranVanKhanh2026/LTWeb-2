package com.example.shop.socket;

import java.util.Map;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class PosSocketController {

    @MessageMapping("/pos/update")
    @SendTo("/topic/pos/update")
    public Map<String, Object> update(@Payload Map<String, Object> payload) {
        return payload;
    }

    @MessageMapping("/pos/payment")
    @SendTo("/topic/pos/payment")
    public String payment(@Payload String method) {
        return method;
    }

    @MessageMapping("/pos/request-qr")
    @SendTo("/topic/pos/qr")
    public String requestQr() {
        return "REQUEST_QR";
    }

    @MessageMapping("/pos/clear")
    @SendTo("/topic/pos/clear")
    public String clear() {
        return "CLEAR";
    }
}
