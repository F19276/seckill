package com.seckill.product.service;

import com.seckill.product.stream.SeckillSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class SeckillMessageService {

    @Autowired
    private SeckillSource seckillSource;

    public void sendSeckillMessage(Long userId, Long productId, String orderNo) {
        Map<String, Object> message = new HashMap<>();
        message.put("userId", userId);
        message.put("productId", productId);
        message.put("orderNo", orderNo);
        message.put("timestamp", System.currentTimeMillis());
        message.put("status", "PENDING");

        seckillSource.seckillOutput().send(MessageBuilder.withPayload(message).build());
    }

    public void sendSeckillResultMessage(String orderNo, String status) {
        Map<String, Object> message = new HashMap<>();
        message.put("orderNo", orderNo);
        message.put("status", status);
        message.put("timestamp", System.currentTimeMillis());

        seckillSource.seckillOutput().send(MessageBuilder.withPayload(message).build());
    }
}
