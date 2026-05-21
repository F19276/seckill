package com.seckill.order.feign.fallback;

import com.seckill.order.feign.ProductFeignClient;
import com.seckill.order.feign.StockFeignClient;
import com.seckill.order.feign.UserFeignClient;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class OrderFeignFallback implements ProductFeignClient, StockFeignClient, UserFeignClient {

    @Override
    public Map<String, Object> getSeckillProducts() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", "Product service is unavailable");
        return result;
    }

    @Override
    public Map<String, Object> getProductDetail(Long id) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", "Product service is unavailable");
        return result;
    }

    @Override
    public Map<String, Object> executeSeckill(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", "Product service is unavailable");
        return result;
    }

    @Override
    public Map<String, Object> queryStock(Long productId) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", "Stock service is unavailable");
        return result;
    }

    @Override
    public Map<String, Object> deductStock(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", "Stock service is unavailable");
        return result;
    }

    @Override
    public Map<String, Object> rollbackStock(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", "Stock service is unavailable");
        return result;
    }

    @Override
    public Map<String, Object> validateUser(Long userId) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", "User service is unavailable");
        return result;
    }

    @Override
    public Map<String, Object> updateCredit(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", "User service is unavailable");
        return result;
    }
}
