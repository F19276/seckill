package com.seckill.order.controller;

import com.seckill.order.entity.Order;
import com.seckill.order.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/order")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createOrder(@RequestBody Map<String, Object> request) {
        Long userId = ((Number) request.get("userId")).longValue();
        Long productId = ((Number) request.get("productId")).longValue();
        String productName = (String) request.get("productName");
        Double price = ((Number) request.get("price")).doubleValue();

        Map<String, Object> response = new HashMap<>();

        try {
            Order order = orderService.createOrder(userId, productId, productName, price);
            response.put("code", 200);
            response.put("message", "订单创建成功");
            response.put("data", Map.of(
                    "orderNo", order.getOrderNo(),
                    "productName", order.getProductName(),
                    "totalAmount", order.getTotalAmount(),
                    "status", order.getStatus()
            ));
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "订单创建失败: " + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{orderNo}")
    public ResponseEntity<Map<String, Object>> getOrderByNo(@PathVariable String orderNo) {
        Order order = orderService.getByOrderNo(orderNo);
        Map<String, Object> response = new HashMap<>();

        if (order != null) {
            response.put("code", 200);
            response.put("data", order);
        } else {
            response.put("code", 404);
            response.put("message", "订单不存在");
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getOrdersByUser(@PathVariable Long userId) {
        List<Order> orders = orderService.getByUserId(userId);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("data", orders);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/status")
    public ResponseEntity<Map<String, Object>> updateStatus(@RequestBody Map<String, Object> request) {
        String orderNo = (String) request.get("orderNo");
        Integer status = ((Number) request.get("status")).intValue();

        Map<String, Object> response = new HashMap<>();

        if (orderService.updateStatus(orderNo, status)) {
            response.put("code", 200);
            response.put("message", "状态更新成功");
        } else {
            response.put("code", 400);
            response.put("message", "状态更新失败");
        }
        return ResponseEntity.ok(response);
    }
}