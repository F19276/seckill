CREATE DATABASE IF NOT EXISTS `seckill_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `seckill_db`;

DROP TABLE IF EXISTS `undo_log`;
CREATE TABLE `undo_log` (
  `branch_id` bigint NOT NULL COMMENT 'branch transaction id',
  `xid` varchar(100) NOT NULL COMMENT 'global transaction id',
  `context` varchar(128) NOT NULL COMMENT 'undo_log context,such as serialization',
  `rollback_info` longblob NOT NULL COMMENT 'rollback info',
  `log_status` int NOT NULL COMMENT '0:normal status,1:defense status',
  `log_created` datetime NOT NULL COMMENT 'create datetime',
  `log_modified` datetime NOT NULL COMMENT 'modify datetime',
  UNIQUE KEY `ux_undo_log` (`xid`,`branch_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='AT transaction mode undo table';

DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(64) NOT NULL COMMENT '用户名',
  `password` varchar(128) NOT NULL COMMENT '密码(MD5加密)',
  `email` varchar(128) DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `status` tinyint DEFAULT '1' COMMENT '状态:0-禁用,1-启用',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `name` varchar(255) NOT NULL COMMENT '商品名称',
  `description` text COMMENT '商品描述',
  `original_price` decimal(10,2) NOT NULL COMMENT '原价',
  `seckill_price` decimal(10,2) NOT NULL COMMENT '秒杀价',
  `stock` int NOT NULL DEFAULT '0' COMMENT '库存数量',
  `seckill_stock` int NOT NULL DEFAULT '0' COMMENT '秒杀库存',
  `status` tinyint DEFAULT '1' COMMENT '状态:0-下架,1-上架',
  `seckill_status` tinyint DEFAULT '0' COMMENT '秒杀状态:0-未开始,1-进行中,2-已结束',
  `start_time` datetime DEFAULT NULL COMMENT '秒杀开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '秒杀结束时间',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_seckill_status` (`seckill_status`),
  KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

DROP TABLE IF EXISTS `order`;
CREATE TABLE `order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(64) NOT NULL COMMENT '订单编号',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `product_name` varchar(255) NOT NULL COMMENT '商品名称',
  `unit_price` decimal(10,2) NOT NULL COMMENT '单价',
  `quantity` int NOT NULL DEFAULT '1' COMMENT '数量',
  `total_amount` decimal(10,2) NOT NULL COMMENT '总金额',
  `status` tinyint DEFAULT '1' COMMENT '状态:0-取消,1-待支付,2-已支付,3-已发货,4-已完成',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

DROP TABLE IF EXISTS `stock_log`;
CREATE TABLE `stock_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `before_stock` int NOT NULL COMMENT '扣减前库存',
  `after_stock` int NOT NULL COMMENT '扣减后库存',
  `quantity` int NOT NULL COMMENT '扣减数量',
  `order_no` varchar(64) DEFAULT NULL COMMENT '关联订单号',
  `type` tinyint NOT NULL COMMENT '类型:1-预扣减,2-实际扣减,3-回滚',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_order_no` (`order_no`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='库存操作日志表';

DROP TABLE IF EXISTS `seckill_limit`;
CREATE TABLE `seckill_limit` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID(可为空表示IP限制)',
  `ip_address` varchar(50) DEFAULT NULL COMMENT 'IP地址',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `purchase_count` int NOT NULL DEFAULT '0' COMMENT '购买次数',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_product` (`user_id`,`product_id`),
  UNIQUE KEY `uk_ip_product` (`ip_address`,`product_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='秒杀限购表';

INSERT INTO `user` (`username`, `password`, `email`, `phone`, `status`) VALUES
('admin', '21232f297a57a5a743894a0e4a801fc3', 'admin@seckill.com', '13800138000', 1),
('user1', 'ee11cbb19052e40b07aac0ca060c23ee', 'user1@seckill.com', '13800138001', 1),
('user2', 'ee11cbb19052e40b07aac0ca060c23ee', 'user2@seckill.com', '13800138002', 1);

INSERT INTO `product` (`name`, `description`, `original_price`, `seckill_price`, `stock`, `seckill_stock`, `status`, `seckill_status`, `start_time`, `end_time`) VALUES
('iPhone 15 Pro Max', '苹果智能手机，256GB，钛金属材质，A17 Pro芯片', 8999.00, 6999.00, 100, 10, 1, 1, DATE_ADD(NOW(), INTERVAL 10 MINUTE), DATE_ADD(NOW(), INTERVAL 2 HOUR)),
('MacBook Pro 14寸', '苹果笔记本电脑，M3 Pro芯片，18GB内存，512GB SSD', 14999.00, 12999.00, 50, 5, 1, 1, DATE_ADD(NOW(), INTERVAL 10 MINUTE), DATE_ADD(NOW(), INTERVAL 2 HOUR)),
('iPad Pro 11寸', '苹果平板电脑，M2芯片，128GB，Wi-Fi版', 1899.00, 1499.00, 200, 20, 1, 1, DATE_ADD(NOW(), INTERVAL 10 MINUTE), DATE_ADD(NOW(), INTERVAL 2 HOUR)),
('华为Mate 60 Pro', '华为旗舰手机，麒麟9000S芯片，5G，512GB', 6999.00, 5499.00, 80, 8, 1, 1, DATE_ADD(NOW(), INTERVAL 10 MINUTE), DATE_ADD(NOW(), INTERVAL 2 HOUR)),
('小米14 Ultra', '小米旗舰手机，骁龙8 Gen3，徕卡影像，256GB', 5999.00, 4499.00, 120, 12, 1, 1, DATE_ADD(NOW(), INTERVAL 10 MINUTE), DATE_ADD(NOW(), INTERVAL 2 HOUR)),
('AirPods Pro 2', '苹果无线降噪耳机，USB-C充电盒', 1899.00, 1399.00, 300, 30, 1, 1, DATE_ADD(NOW(), INTERVAL 10 MINUTE), DATE_ADD(NOW(), INTERVAL 2 HOUR)),
('Apple Watch Series 9', '苹果智能手表，GPS版，45mm，星光色', 3199.00, 2599.00, 150, 15, 1, 1, DATE_ADD(NOW(), INTERVAL 10 MINUTE), DATE_ADD(NOW(), INTERVAL 2 HOUR)),
('索尼WH-1000XM5', '索尼无线降噪耳机，高解析音频，30小时续航', 2999.00, 2299.00, 60, 6, 1, 1, DATE_ADD(NOW(), INTERVAL 10 MINUTE), DATE_ADD(NOW(), INTERVAL 2 HOUR));