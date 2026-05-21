# 电商秒杀系统 - Spring Cloud Alibaba

<div align="center">

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.18-green)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2021.0.5-blue)
![Spring Cloud Alibaba](https://img.shields.io/badge/Spring%20Cloud%20Alibaba-2021.0.5.0-red)
![License](https://img.shields.io/badge/License-MIT-yellow)

一个基于 Spring Cloud Alibaba 的微服务电商秒杀系统

[快速开始](#快速开始) · [功能特性](#功能特性) · [技术架构](#技术架构) · [接口文档](docs/api.md)

</div>

---

## 项目简介

本项目是一个基于 **Spring Cloud Alibaba** 的电商秒杀系统，采用微服务架构设计，实现了高并发秒杀场景下的商品抢购功能。系统涵盖了用户管理、商品管理、订单处理、库存扣减等核心业务模块，并集成了服务注册发现、配置中心、服务网关、服务容错、消息队列等微服务核心技术。

## 功能特性

- 用户注册与登录（JWT Token认证）
- 秒杀商品展示与查询
- 高并发秒杀抢购
- 库存扣减与限购控制
- 异步订单处理（消息队列）
- 服务熔断与降级

## 技术架构

### 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 2.7.18 | 基础框架 |
| Spring Cloud | 2021.0.5 | 微服务框架 |
| Spring Cloud Alibaba | 2021.0.5.0 | 阿里巴巴微服务全家桶 |
| Nacos | 2.x | 注册中心/配置中心 |
| Spring Cloud Gateway | - | 服务网关 |
| OpenFeign | - | 声明式HTTP客户端 |
| Sentinel | - | 服务容错（限流、熔断、降级） |
| Spring Cloud Stream | 3.2.5 | 消息驱动框架 |
| RocketMQ | 4.9.5 | 消息队列 |
| MyBatis-Plus | 3.5.3.1 | ORM框架 |
| MySQL | 8.0 | 关系型数据库 |

### 系统架构图

```
┌─────────────┐
│   客户端    │
└──────┬──────┘
       │
       ▼
┌──────────────────────────────────────────────────────┐
│                  Spring Cloud Gateway                 │
│                     (端口: 9000)                      │
└──────────────────────────┬───────────────────────────┘
                           │
       ┌───────────────────┼───────────────────┐
       │                   │                   │
       ▼                   ▼                   ▼
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│ 用户服务    │     │ 商品服务    │     │ 订单服务    │
│ (端口:8081) │     │ (端口:8082) │     │ (端口:8083) │
└─────────────┘     └─────────────┘     └─────────────┘
       │                   │                   │
       │                   ▼                   │
       │           ┌─────────────┐             │
       │           │ 库存服务    │             │
       │           │ (端口:8084) │             │
       │           └─────────────┘             │
       │                   │                   │
       └───────────────────┼───────────────────┘
                           │
       ┌───────────────────┼───────────────────┐
       │                   │                   │
       ▼                   ▼                   ▼
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│    Nacos    │     │  RocketMQ   │     │    MySQL    │
│  (端口:8848)│     │ (端口:9876) │     │ (端口:3306) │
└─────────────┘     └─────────────┘     └─────────────┘
```

### 模块说明

| 模块 | 端口 | 说明 |
|------|------|------|
| seckill-gateway | 9000 | API网关，路由转发、负载均衡 |
| seckill-user | 8081 | 用户服务，注册、登录、Token管理 |
| seckill-product | 8082 | 商品服务，商品查询、秒杀逻辑 |
| seckill-order | 8083 | 订单服务，订单创建与查询 |
| seckill-stock | 8084 | 库存服务，库存管理与日志 |
| seckill-mq-consumer | 8085 | 消息消费者，异步处理订单 |

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Nacos 2.x
- RocketMQ 4.9.5

### 安装步骤

#### 1. 克隆项目

```bash
git clone https://github.com/your-username/seckill.git
cd seckill
```

#### 2. 初始化数据库

```bash
mysql -u root -p < seckill_db.sql
```

#### 3. 启动中间件

**启动 Nacos**：
```bash
# Windows
双击运行 0-start-nacos.bat

# 或手动启动
cd nacos/bin
startup.cmd -m standalone
```

**启动 RocketMQ**：
```bash
# Windows
双击运行 1-start-nameserver-fixed.bat
双击运行 2-start-broker-fixed.bat
```

#### 4. 修改配置

修改各服务的 `application.yml` 中的数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/seckill_db
    username: root
    password: your_password
```

#### 5. 启动微服务

在 IDEA 中按顺序启动以下服务：
1. SeckillGatewayApplication
2. SeckillUserApplication
3. SeckillProductApplication
4. SeckillOrderApplication
5. SeckillStockApplication
6. SeckillMqConsumerApplication

#### 6. 访问测试页面

打开浏览器访问 `seckill-test.html`

### 测试账号

| 用户名 | 密码 |
|--------|------|
| admin | 123456 |
| user1 | 123456 |
| user2 | 123456 |

## 项目结构

```
seckill-parent/
├── docs/                      # 文档目录
│   ├── architecture.md        # 架构设计文档
│   ├── database.md            # 数据库设计文档
│   └── api.md                 # 接口文档
├── seckill-gateway/           # 网关服务
├── seckill-user/              # 用户服务
├── seckill-product/           # 商品服务
├── seckill-order/             # 订单服务
├── seckill-stock/             # 库存服务
├── seckill-mq-consumer/       # 消息消费者
├── seckill-test.html          # 测试页面
├── seckill_db.sql             # 数据库脚本
├── 0-start-nacos.bat          # Nacos启动脚本
├── 1-start-nameserver-fixed.bat  # NameServer启动脚本
├── 2-start-broker-fixed.bat   # Broker启动脚本
├── check-env.bat              # 环境检查脚本
└── pom.xml                    # 父POM
```

## 核心功能演示

### 秒杀流程

1. 用户登录系统
2. 浏览秒杀商品列表
3. 选择商品点击"立即秒杀"
4. 系统检查库存和限购
5. 扣减秒杀库存
6. 发送消息到RocketMQ
7. 消费者异步创建订单
8. 返回秒杀结果

### 技术亮点

- **乐观锁防超卖**：使用数据库乐观锁扣减库存
- **限购控制**：用户ID + IP双重限购
- **异步处理**：RocketMQ异步创建订单
- **服务容错**：Sentinel熔断降级

## 工具脚本

| 脚本 | 说明 |
|------|------|
| `0-start-nacos.bat` | 启动Nacos服务 |
| `1-start-nameserver-fixed.bat` | 启动RocketMQ NameServer |
| `2-start-broker-fixed.bat` | 启动RocketMQ Broker |
| `check-env.bat` | 检查开发环境 |

## 文档

- [架构设计文档](docs/architecture.md)
- [数据库设计文档](docs/database.md)
- [接口文档](docs/api.md)

## 扩展方向

- [ ] 引入Redis缓存热点数据
- [ ] 集成Seata分布式事务
- [ ] 集成Sleuth+Zipkin链路追踪
- [ ] Docker容器化部署
- [ ] Prometheus+Grafana监控告警

## 贡献指南

欢迎提交 Issue 和 Pull Request！

## 许可证

[MIT License](LICENSE)

---

<div align="center">

**⭐ 如果这个项目对你有帮助，请给一个 Star ⭐**

</div>
