package com.seckill.stock.controller;

import com.seckill.stock.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/stock")
@CrossOrigin(origins = "*")
public class StockController {

    @Autowired
    private StockService stockService;

    @PostMapping("/deduct")
    public ResponseEntity<Map<String, Object>> deductStock(@RequestBody Map<String, Object> request) {
        Long productId = ((Number) request.get("productId")).longValue();
        Integer quantity = ((Number) request.get("quantity")).intValue();
        String orderNo = (String) request.get("orderNo");

        Map<String, Object> response = new HashMap<>();

        if (stockService.deductStock(productId, quantity, orderNo)) {
            response.put("code", 200);
            response.put("message", "库存扣减成功");
        } else {
            response.put("code", 400);
            response.put("message", "库存扣减失败");
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{productId}")
    public ResponseEntity<Map<String, Object>> getStock(@PathVariable Long productId) {
        Integer stock = stockService.getStock(productId);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("data", Map.of("productId", productId, "stock", stock));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/deduct-seckill")
    public ResponseEntity<Map<String, Object>> deductSeckillStock(@RequestBody Map<String, Object> request) {
        Long productId = ((Number) request.get("productId")).longValue();
        Integer quantity = ((Number) request.get("quantity")).intValue();

        Map<String, Object> response = new HashMap<>();

        if (stockService.deductSeckillStock(productId, quantity)) {
            response.put("code", 200);
            response.put("message", "秒杀库存扣减成功");
        } else {
            response.put("code", 400);
            response.put("message", "秒杀库存扣减失败");
        }
        return ResponseEntity.ok(response);
    }
}