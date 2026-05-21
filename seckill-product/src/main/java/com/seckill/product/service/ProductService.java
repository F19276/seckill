package com.seckill.product.service;

import com.seckill.product.entity.Product;

import java.util.List;

public interface ProductService {

    List<Product> getSeckillProducts();

    Product getById(Long id);

    boolean prepareSeckillStock(Long productId);

    boolean resetSeckillStock(Long productId);

    boolean seckill(Long userId, Long productId, String ipAddress);

    boolean checkLimit(Long userId, Long productId, String ipAddress);
}