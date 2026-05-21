package com.seckill.stock.service;

public interface StockService {

    boolean deductStock(Long productId, Integer quantity, String orderNo);

    Integer getStock(Long productId);

    boolean deductSeckillStock(Long productId, Integer quantity);
}