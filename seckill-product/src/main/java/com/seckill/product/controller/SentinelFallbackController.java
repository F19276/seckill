package com.seckill.product.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class SentinelFallbackController {

    @GetMapping("/seckill")
    public ResponseEntity<Map<String, Object>> seckillFallback(
            @RequestParam("userId") Long userId,
            @RequestParam("productId") Long productId,
            BlockException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 429);
        response.put("message", "请求过于频繁，请稍后再试");
        response.put("data", null);
        return ResponseEntity.status(429).body(response);
    }

    @GetMapping("/product")
    public ResponseEntity<Map<String, Object>> productFallback(
            @RequestParam("id") Long id,
            BlockException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 503);
        response.put("message", "服务暂不可用，请稍后再试");
        response.put("data", null);
        return ResponseEntity.status(503).body(response);
    }
}
