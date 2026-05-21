package com.seckill.mq.consumer.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "seckill-stock")
public interface StockFeignClient {

    @PostMapping("/stock/deduct")
    ResponseEntity<Map<String, Object>> deductStock(@RequestBody Map<String, Object> stockRequest);
}