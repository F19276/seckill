package com.seckill.mq.consumer.listener;

import com.seckill.mq.consumer.stream.SeckillSink;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.stream.annotation.StreamListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class SeckillMessageListener {

    private static final Logger logger = LoggerFactory.getLogger(SeckillMessageListener.class);

    @StreamListener(SeckillSink.INPUT)
    public void handleSeckillMessage(@Payload Map<String, Object> message) {
        logger.info("Received seckill message: {}", message);

        try {
            Long userId = ((Number) message.get("userId")).longValue();
            Long productId = ((Number) message.get("productId")).longValue();
            String orderNo = (String) message.get("orderNo");
            String status = (String) message.get("status");

            logger.info("Processing order: userId={}, productId={}, orderNo={}, status={}",
                    userId, productId, orderNo, status);

            if ("PENDING".equals(status)) {
                processOrder(orderNo, userId, productId);
            } else if ("COMPLETED".equals(status)) {
                logger.info("Order completed: {}", orderNo);
            } else if ("CANCELLED".equals(status)) {
                logger.info("Order cancelled: {}", orderNo);
            }
        } catch (Exception e) {
            logger.error("Error processing seckill message", e);
        }
    }

    private void processOrder(String orderNo, Long userId, Long productId) {
        logger.info("Processing order creation: {}", orderNo);

        try {
            Thread.sleep(100);

            logger.info("Order created successfully: {}", orderNo);
        } catch (Exception e) {
            logger.error("Failed to create order: {}", orderNo, e);
        }
    }
}
