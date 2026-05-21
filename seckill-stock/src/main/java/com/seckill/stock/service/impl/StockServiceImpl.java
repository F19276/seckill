package com.seckill.stock.service.impl;

import com.seckill.stock.entity.StockLog;
import com.seckill.stock.mapper.StockMapper;
import com.seckill.stock.service.StockService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class StockServiceImpl implements StockService {

    private static final Logger logger = LoggerFactory.getLogger(StockServiceImpl.class);

    @Autowired
    private StockMapper stockMapper;

    @Override
    @Transactional
    public boolean deductStock(Long productId, Integer quantity, String orderNo) {

        int currentStock = stockMapper.getStock(productId);
        if (currentStock < quantity) {
            logger.warn("库存不足，商品ID: {}, 当前库存: {}, 扣减数量: {}", productId, currentStock, quantity);
            return false;
        }

        int beforeStock = currentStock;
        int affectedRows = stockMapper.updateStockWithLock(productId, quantity);

        if (affectedRows > 0) {
            StockLog log = new StockLog();
            log.setProductId(productId);
            log.setBeforeStock(beforeStock);
            log.setAfterStock(beforeStock - quantity);
            log.setQuantity(quantity);
            log.setOrderNo(orderNo);
            log.setType(2);
            log.setCreatedAt(LocalDateTime.now());
            stockMapper.insertStockLog(log);
            return true;
        }
        return false;
    }

    @Override
    public Integer getStock(Long productId) {
        return stockMapper.getStock(productId);
    }

    @Override
    @Transactional
    public boolean deductSeckillStock(Long productId, Integer quantity) {
        int affectedRows = stockMapper.updateSeckillStock(productId, quantity);
        return affectedRows > 0;
    }
}