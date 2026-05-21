package com.seckill.product.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.seckill.product.entity.Product;
import com.seckill.product.service.ProductService;
import com.seckill.product.service.SeckillMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/product")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private SeckillMessageService seckillMessageService;

    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getSeckillProducts() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Product> products = productService.getSeckillProducts();
            response.put("code", 200);
            response.put("message", "查询成功");
            response.put("data", products);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "查询失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/{id}")
    @SentinelResource(value = "productDetail", fallback = "getProductFallback")
    public ResponseEntity<Map<String, Object>> getProductById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Product product = productService.getById(id);
            if (product != null) {
                response.put("code", 200);
                response.put("data", product);
                return ResponseEntity.ok(response);
            } else {
                response.put("code", 404);
                response.put("message", "商品不存在");
                return ResponseEntity.status(404).body(response);
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "查询失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    public ResponseEntity<Map<String, Object>> getProductFallback(Long id, Throwable throwable) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 503);
        response.put("message", "服务暂不可用，请稍后再试");
        response.put("error", throwable.getMessage());
        return ResponseEntity.status(503).body(response);
    }

    @PostMapping("/prepare/{productId}")
    public ResponseEntity<Map<String, Object>> prepareStock(@PathVariable Long productId) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (productService.prepareSeckillStock(productId)) {
                response.put("code", 200);
                response.put("message", "库存预加载成功");
            } else {
                response.put("code", 400);
                response.put("message", "库存预加载失败");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "预加载失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @PostMapping("/seckill")
    @SentinelResource(value = "seckillOperation", fallback = "seckillFallback")
    public ResponseEntity<Map<String, Object>> seckill(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            System.out.println("收到秒杀请求，参数: " + request);
            
            Object userIdObj = request.get("userId");
            Object productIdObj = request.get("productId");
            Long userId = null;
            Long productId = null;
            
            try {
                if (userIdObj != null) {
                    userId = Long.valueOf(String.valueOf(userIdObj));
                }
                if (productIdObj != null) {
                    productId = Long.valueOf(String.valueOf(productIdObj));
                }
            } catch (Exception e) {
                System.out.println("参数转换异常: " + e.getMessage());
            }
            
            String ipAddress = (String) request.getOrDefault("ipAddress", "unknown");

            System.out.println("解析后: userId=" + userId + ", productId=" + productId + ", ipAddress=" + ipAddress);

            if (userId == null || productId == null) {
                response.put("code", 400);
                response.put("message", "参数错误");
                response.put("debug", "userId=" + userIdObj + ", productId=" + productIdObj);
                return ResponseEntity.badRequest().body(response);
            }

            Product product = productService.getById(productId);
            if (product == null) {
                response.put("code", 404);
                response.put("message", "商品不存在");
                return ResponseEntity.status(404).body(response);
            }

            if (!productService.checkLimit(userId, productId, ipAddress)) {
                response.put("code", 403);
                response.put("message", "超过限购数量");
                return ResponseEntity.status(403).body(response);
            }

            if (productService.seckill(userId, productId, ipAddress)) {
                String orderNo = "SK" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                seckillMessageService.sendSeckillMessage(userId, productId, orderNo);

                response.put("code", 200);
                response.put("message", "秒杀成功，排队中");
                response.put("orderNo", orderNo);
            } else {
                response.put("code", 400);
                response.put("message", "秒杀失败，商品已抢光");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "秒杀失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    public ResponseEntity<Map<String, Object>> seckillFallback(
            Map<String, Object> request,
            Throwable throwable) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 503);
        response.put("message", "秒杀服务暂不可用，请稍后再试");
        response.put("error", throwable.getMessage());
        return ResponseEntity.status(503).body(response);
    }
}
