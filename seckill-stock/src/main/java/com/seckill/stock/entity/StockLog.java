package com.seckill.stock.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("stock_log")
public class StockLog {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("product_id")
    private Long productId;

    @TableField("before_stock")
    private Integer beforeStock;

    @TableField("after_stock")
    private Integer afterStock;

    @TableField("quantity")
    private Integer quantity;

    @TableField("order_no")
    private String orderNo;

    @TableField("type")
    private Integer type;

    @TableField("created_at")
    private LocalDateTime createdAt;
}