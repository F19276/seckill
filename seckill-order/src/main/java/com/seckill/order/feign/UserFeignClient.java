package com.seckill.order.feign;

import com.seckill.order.feign.fallback.OrderFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(name = "seckill-user", path = "/user", fallback = OrderFeignFallback.class)
public interface UserFeignClient {

    @GetMapping("/validate")
    Map<String, Object> validateUser(@RequestParam("userId") Long userId);

    @PostMapping("/credit")
    Map<String, Object> updateCredit(@RequestBody Map<String, Object> params);
}
