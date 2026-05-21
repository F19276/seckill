package com.seckill.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.seckill.product.entity.SeckillLimit;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SeckillLimitMapper extends BaseMapper<SeckillLimit> {

    SeckillLimit selectByUserAndProduct(@Param("userId") Long userId, @Param("productId") Long productId);

    SeckillLimit selectByIpAndProduct(@Param("ipAddress") String ipAddress, @Param("productId") Long productId);

    int incrementPurchaseCount(@Param("userId") Long userId, @Param("productId") Long productId);

    int incrementPurchaseCountByIp(@Param("ipAddress") String ipAddress, @Param("productId") Long productId);
}