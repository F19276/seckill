package com.seckill.mq.consumer.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "seckill-product")
public interface ProductFeignClient {

    @GetMapping("/product/{id}")
    ResponseEntity<Map<String, Object>> getProductById(@PathVariable("id") Long id);
}