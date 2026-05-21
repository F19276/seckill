package com.seckill.mq.consumer.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "seckill-order")
public interface OrderFeignClient {

    @PostMapping("/order/create")
    ResponseEntity<Map<String, Object>> createOrder(@RequestBody Map<String, Object> orderRequest);
}