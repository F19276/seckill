package com.seckill.order.feign;

import com.seckill.order.feign.fallback.OrderFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(name = "seckill-product", path = "/product", fallback = OrderFeignFallback.class)
public interface ProductFeignClient {

    @GetMapping("/seckill/list")
    Map<String, Object> getSeckillProducts();

    @GetMapping("/seckill/detail")
    Map<String, Object> getProductDetail(@RequestParam("id") Long id);

    @PostMapping("/seckill/execute")
    Map<String, Object> executeSeckill(@RequestBody Map<String, Object> params);
}
