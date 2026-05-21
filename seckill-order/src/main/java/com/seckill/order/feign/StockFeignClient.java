package com.seckill.order.feign;

import com.seckill.order.feign.fallback.OrderFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(name = "seckill-stock", path = "/stock", fallback = OrderFeignFallback.class)
public interface StockFeignClient {

    @GetMapping("/query")
    Map<String, Object> queryStock(@RequestParam("productId") Long productId);

    @PostMapping("/deduct")
    Map<String, Object> deductStock(@RequestBody Map<String, Object> params);

    @PostMapping("/rollback")
    Map<String, Object> rollbackStock(@RequestBody Map<String, Object> params);
}
