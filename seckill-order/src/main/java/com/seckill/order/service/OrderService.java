package com.seckill.order.service;

import com.seckill.order.entity.Order;

import java.util.List;

public interface OrderService {

    Order createOrder(Long userId, Long productId, String productName, Double price);

    Order getByOrderNo(String orderNo);

    List<Order> getByUserId(Long userId);

    boolean updateStatus(String orderNo, Integer status);

    boolean existsByUserAndProduct(Long userId, Long productId);
}