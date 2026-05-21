# 数据库设计文档

## 一、数据库概述

- **数据库名称**：seckill_db
- **字符集**：utf8mb4
- **排序规则**：utf8mb4_unicode_ci
- **存储引擎**：InnoDB

## 二、ER 图

```mermaid
erDiagram
    USER ||--o{ ORDER : "下单"
    PRODUCT ||--o{ ORDER : "包含"
    PRODUCT ||--o{ STOCK_LOG : "库存变动"
    PRODUCT ||--o{ SECKILL_LIMIT : "限购记录"
    USER ||--o{ SECKILL_LIMIT : "购买记录"
    ORDER ||--o{ STOCK_LOG : "关联"
    
    USER {
        bigint id PK "用户ID"
        varchar username UK "用户名"
        varchar password "密码(MD5)"
        varchar email "邮箱"
        varchar phone UK "手机号"
        tinyint status "状态"
        datetime created_at "创建时间"
        datetime updated_at "更新时间"
    }
    
    PRODUCT {
        bigint id PK "商品ID"
        varchar name "商品名称"
        text description "商品描述"
        decimal original_price "原价"
        decimal seckill_price "秒杀价"
        int stock "库存数量"
        int seckill_stock "秒杀库存"
        tinyint status "状态"
        tinyint seckill_status "秒杀状态"
        datetime start_time "开始时间"
        datetime end_time "结束时间"
        datetime created_at "创建时间"
        datetime updated_at "更新时间"
    }
    
    ORDER {
        bigint id PK "订单ID"
        varchar order_no UK "订单编号"
        bigint user_id FK "用户ID"
        bigint product_id FK "商品ID"
        varchar product_name "商品名称"
        decimal unit_price "单价"
        int quantity "数量"
        decimal total_amount "总金额"
        tinyint status "状态"
        datetime created_at "创建时间"
        datetime updated_at "更新时间"
    }
    
    STOCK_LOG {
        bigint id PK "日志ID"
        bigint product_id FK "商品ID"
        int before_stock "扣减前库存"
        int after_stock "扣减后库存"
        int quantity "扣减数量"
        varchar order_no "关联订单号"
        tinyint type "类型"
        datetime created_at "创建时间"
    }
    
    SECKILL_LIMIT {
        bigint id PK "记录ID"
        bigint user_id FK "用户ID"
        varchar ip_address "IP地址"
        bigint product_id FK "商品ID"
        int purchase_count "购买次数"
        datetime created_at "创建时间"
        datetime updated_at "更新时间"
    }
```

## 三、数据表详情

### 3.1 用户表 (user)

**表说明**：存储系统用户信息

| 字段名 | 类型 | 约束 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | bigint | PRIMARY KEY, AUTO_INCREMENT | - | 用户ID |
| username | varchar(64) | NOT NULL, UNIQUE | - | 用户名 |
| password | varchar(128) | NOT NULL | - | 密码(MD5加密) |
| email | varchar(128) | NULL | NULL | 邮箱 |
| phone | varchar(20) | NULL, UNIQUE | NULL | 手机号 |
| status | tinyint | DEFAULT | 1 | 状态: 0-禁用, 1-启用 |
| created_at | datetime | DEFAULT | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | DEFAULT | CURRENT_TIMESTAMP | 更新时间 |

**索引设计**：
| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| PRIMARY | 主键索引 | id | 主键 |
| uk_username | 唯一索引 | username | 用户名唯一 |
| uk_phone | 唯一索引 | phone | 手机号唯一 |

**初始数据**：
| ID | 用户名 | 密码(MD5) | 邮箱 | 手机号 |
|----|--------|-----------|------|--------|
| 1 | admin | 21232f297a57a5a743894a0e4a801fc3 | admin@seckill.com | 13800138000 |
| 2 | user1 | ee11cbb19052e40b07aac0ca060c23ee | user1@seckill.com | 13800138001 |
| 3 | user2 | ee11cbb19052e40b07aac0ca060c23ee | user2@seckill.com | 13800138002 |

> 注：初始密码均为 `123456`，MD5加密后存储

---

### 3.2 商品表 (product)

**表说明**：存储秒杀商品信息

| 字段名 | 类型 | 约束 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | bigint | PRIMARY KEY, AUTO_INCREMENT | - | 商品ID |
| name | varchar(255) | NOT NULL | - | 商品名称 |
| description | text | NULL | NULL | 商品描述 |
| original_price | decimal(10,2) | NOT NULL | - | 原价 |
| seckill_price | decimal(10,2) | NOT NULL | - | 秒杀价 |
| stock | int | NOT NULL | 0 | 库存数量 |
| seckill_stock | int | NOT NULL | 0 | 秒杀库存 |
| status | tinyint | DEFAULT | 1 | 状态: 0-下架, 1-上架 |
| seckill_status | tinyint | DEFAULT | 0 | 秒杀状态: 0-未开始, 1-进行中, 2-已结束 |
| start_time | datetime | NULL | NULL | 秒杀开始时间 |
| end_time | datetime | NULL | NULL | 秒杀结束时间 |
| created_at | datetime | DEFAULT | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | DEFAULT | CURRENT_TIMESTAMP | 更新时间 |

**索引设计**：
| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| PRIMARY | 主键索引 | id | 主键 |
| idx_seckill_status | 普通索引 | seckill_status | 秒杀状态查询优化 |
| idx_start_time | 普通索引 | start_time | 开始时间查询优化 |

**初始数据**：
| ID | 商品名称 | 原价 | 秒杀价 | 库存 | 秒杀库存 |
|----|----------|------|--------|------|----------|
| 1 | iPhone 15 Pro Max | 8999.00 | 6999.00 | 100 | 10 |
| 2 | MacBook Pro 14寸 | 14999.00 | 12999.00 | 50 | 5 |
| 3 | iPad Pro 11寸 | 1899.00 | 1499.00 | 200 | 20 |
| 4 | 华为Mate 60 Pro | 6999.00 | 5499.00 | 80 | 8 |
| 5 | 小米14 Ultra | 5999.00 | 4499.00 | 120 | 12 |
| 6 | AirPods Pro 2 | 1899.00 | 1399.00 | 300 | 30 |
| 7 | Apple Watch Series 9 | 3199.00 | 2599.00 | 150 | 15 |
| 8 | 索尼WH-1000XM5 | 2999.00 | 2299.00 | 60 | 6 |

---

### 3.3 订单表 (order)

**表说明**：存储用户订单信息

| 字段名 | 类型 | 约束 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | bigint | PRIMARY KEY, AUTO_INCREMENT | - | 订单ID |
| order_no | varchar(64) | NOT NULL, UNIQUE | - | 订单编号 |
| user_id | bigint | NOT NULL | - | 用户ID |
| product_id | bigint | NOT NULL | - | 商品ID |
| product_name | varchar(255) | NOT NULL | - | 商品名称(冗余) |
| unit_price | decimal(10,2) | NOT NULL | - | 单价 |
| quantity | int | NOT NULL | 1 | 数量 |
| total_amount | decimal(10,2) | NOT NULL | - | 总金额 |
| status | tinyint | DEFAULT | 1 | 状态: 0-取消, 1-待支付, 2-已支付, 3-已发货, 4-已完成 |
| created_at | datetime | DEFAULT | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | DEFAULT | CURRENT_TIMESTAMP | 更新时间 |

**索引设计**：
| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| PRIMARY | 主键索引 | id | 主键 |
| uk_order_no | 唯一索引 | order_no | 订单号唯一 |
| idx_user_id | 普通索引 | user_id | 用户ID查询优化 |
| idx_status | 普通索引 | status | 状态查询优化 |

**状态说明**：
| 状态值 | 说明 |
|--------|------|
| 0 | 已取消 |
| 1 | 待支付 |
| 2 | 已支付 |
| 3 | 已发货 |
| 4 | 已完成 |

---

### 3.4 库存操作日志表 (stock_log)

**表说明**：记录库存变动日志

| 字段名 | 类型 | 约束 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | bigint | PRIMARY KEY, AUTO_INCREMENT | - | 日志ID |
| product_id | bigint | NOT NULL | - | 商品ID |
| before_stock | int | NOT NULL | - | 扣减前库存 |
| after_stock | int | NOT NULL | - | 扣减后库存 |
| quantity | int | NOT NULL | - | 扣减数量 |
| order_no | varchar(64) | NULL | NULL | 关联订单号 |
| type | tinyint | NOT NULL | - | 类型: 1-预扣减, 2-实际扣减, 3-回滚 |
| created_at | datetime | DEFAULT | CURRENT_TIMESTAMP | 创建时间 |

**索引设计**：
| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| PRIMARY | 主键索引 | id | 主键 |
| idx_product_id | 普通索引 | product_id | 商品ID查询优化 |
| idx_order_no | 普通索引 | order_no | 订单号查询优化 |

**类型说明**：
| 类型值 | 说明 |
|--------|------|
| 1 | 预扣减 |
| 2 | 实际扣减 |
| 3 | 回滚 |

---

### 3.5 秒杀限购表 (seckill_limit)

**表说明**：记录用户/IP的秒杀购买次数，实现限购功能

| 字段名 | 类型 | 约束 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | bigint | PRIMARY KEY, AUTO_INCREMENT | - | 记录ID |
| user_id | bigint | NULL | NULL | 用户ID(可为空表示IP限制) |
| ip_address | varchar(50) | NULL | NULL | IP地址 |
| product_id | bigint | NOT NULL | - | 商品ID |
| purchase_count | int | NOT NULL | 0 | 购买次数 |
| created_at | datetime | DEFAULT | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | datetime | DEFAULT | CURRENT_TIMESTAMP | 更新时间 |

**索引设计**：
| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| PRIMARY | 主键索引 | id | 主键 |
| uk_user_product | 唯一索引 | user_id, product_id | 用户商品唯一 |
| uk_ip_product | 唯一索引 | ip_address, product_id | IP商品唯一 |

**限购规则**：
- 每个用户每个商品限购 1 次
- 每个 IP 每个商品限购 3 次

---

### 3.6 事务回滚日志表 (undo_log)

**表说明**：Seata分布式事务AT模式的回滚日志表

| 字段名 | 类型 | 约束 | 默认值 | 说明 |
|--------|------|------|--------|------|
| branch_id | bigint | NOT NULL | - | 分支事务ID |
| xid | varchar(100) | NOT NULL | - | 全局事务ID |
| context | varchar(128) | NOT NULL | - | undo_log上下文 |
| rollback_info | longblob | NOT NULL | - | 回滚信息 |
| log_status | int | NOT NULL | - | 日志状态: 0-正常, 1-防御 |
| log_created | datetime | NOT NULL | - | 创建时间 |
| log_modified | datetime | NOT NULL | - | 修改时间 |

**索引设计**：
| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| ux_undo_log | 唯一索引 | xid, branch_id | 事务唯一 |

> 注：此表为Seata分布式事务预留，当前版本未启用Seata

---

## 四、表关系说明

### 4.1 关系概述

| 关系 | 类型 | 说明 |
|------|------|------|
| user → order | 一对多 | 一个用户可以有多个订单 |
| product → order | 一对多 | 一个商品可以被多个订单包含 |
| product → stock_log | 一对多 | 一个商品可以有多条库存变动记录 |
| product → seckill_limit | 一对多 | 一个商品可以有多条限购记录 |
| user → seckill_limit | 一对多 | 一个用户可以有多条购买记录 |
| order → stock_log | 一对多 | 一个订单可以关联多条库存日志 |

### 4.2 外键约束

> 注：当前版本未使用数据库外键约束，由应用层维护数据一致性

---

## 五、数据库初始化

### 5.1 执行脚本

```bash
mysql -u root -p < seckill_db.sql
```

### 5.2 连接配置

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/seckill_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
    username: root
    password: 123456
    driver-class-name: com.mysql.cj.jdbc.Driver
```

---

## 六、数据字典

### 6.1 用户状态 (user.status)

| 值 | 说明 |
|----|------|
| 0 | 禁用 |
| 1 | 启用 |

### 6.2 商品状态 (product.status)

| 值 | 说明 |
|----|------|
| 0 | 下架 |
| 1 | 上架 |

### 6.3 秒杀状态 (product.seckill_status)

| 值 | 说明 |
|----|------|
| 0 | 未开始 |
| 1 | 进行中 |
| 2 | 已结束 |

### 6.4 订单状态 (order.status)

| 值 | 说明 |
|----|------|
| 0 | 已取消 |
| 1 | 待支付 |
| 2 | 已支付 |
| 3 | 已发货 |
| 4 | 已完成 |

### 6.5 库存日志类型 (stock_log.type)

| 值 | 说明 |
|----|------|
| 1 | 预扣减 |
| 2 | 实际扣减 |
| 3 | 回滚 |
