package com.seckill.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.seckill.product.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    List<Product> selectSeckillProducts();

    Product selectByIdForUpdate(@Param("id") Long id);

    int updateSeckillStock(@Param("id") Long id, @Param("quantity") Integer quantity);

    int decrementSeckillStock(@Param("id") Long id);

    int resetSeckillStock(@Param("id") Long id);
}