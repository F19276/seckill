package com.seckill.stock.mapper;

import com.seckill.stock.entity.StockLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface StockMapper {

    int updateStockWithLock(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    int getStock(@Param("productId") Long productId);

    int insertStockLog(StockLog stockLog);

    int updateSeckillStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);
}