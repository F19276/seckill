# 架构设计文档

## 一、项目概述

本项目是一个基于 Spring Cloud Alibaba 的电商秒杀系统，采用微服务架构设计，实现了高并发秒杀场景下的商品抢购功能。系统涵盖了用户管理、商品管理、订单处理、库存扣减等核心业务模块，并集成了服务注册发现、配置中心、服务网关、服务容错、消息队列等微服务核心技术。

## 二、系统架构图

### 2.1 整体架构

```mermaid
graph TB
    subgraph 客户端
        A[Web浏览器]
        A2[移动端APP]
    end
    
    subgraph 网关层
        B[Spring Cloud Gateway<br/>端口: 9000]
    end
    
    subgraph 服务层
        C[seckill-user<br/>用户服务<br/>端口: 8081]
        D[seckill-product<br/>商品服务<br/>端口: 8082]
        E[seckill-order<br/>订单服务<br/>端口: 8083]
        F[seckill-stock<br/>库存服务<br/>端口: 8084]
        G[seckill-mq-consumer<br/>消息消费者<br/>端口: 8085]
    end
    
    subgraph 中间件层
        H[Nacos<br/>注册中心/配置中心<br/>端口: 8848]
        I[RocketMQ<br/>消息队列<br/>端口: 9876/10911]
        J[MySQL<br/>数据库<br/>端口: 3306]
    end
    
    A --> B
    A2 --> B
    B --> C
    B --> D
    B --> E
    B --> F
    C --> H
    D --> H
    E --> H
    F --> H
    G --> H
    D --> I
    G --> I
    C --> J
    D --> J
    E --> J
    F --> J
    G --> J
```

### 2.2 服务调用关系

```mermaid
graph LR
    subgraph 服务间调用
        A[seckill-order] -->|Feign| B[seckill-product]
        A -->|Feign| C[seckill-stock]
        A -->|Feign| D[seckill-user]
        E[seckill-mq-consumer] -->|Feign| B
        E -->|Feign| C
        E -->|Feign| A
    end
```

### 2.3 秒杀流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant GW as 网关
    participant P as 商品服务
    participant MQ as RocketMQ
    participant C as 消息消费者
    participant O as 订单服务
    participant S as 库存服务
    participant DB as MySQL
    
    U->>GW: 1. 发起秒杀请求
    GW->>P: 2. 路由到商品服务
    P->>DB: 3. 查询商品库存
    DB-->>P: 4. 返回商品信息
    P->>DB: 5. 扣减秒杀库存
    DB-->>P: 6. 扣减成功
    P->>MQ: 7. 发送秒杀消息
    P-->>U: 8. 返回秒杀成功
    MQ->>C: 9. 消费秒杀消息
    C->>O: 10. 创建订单
    C->>S: 11. 扣减实际库存
    C->>DB: 12. 记录库存日志
```

## 三、技术栈及选型理由

### 3.1 核心框架

| 技术 | 版本 | 选型理由 |
|------|------|----------|
| Spring Boot | 2.7.18 | 快速开发框架，简化配置 |
| Spring Cloud | 2021.0.5 | 微服务治理框架 |
| Spring Cloud Alibaba | 2021.0.5.0 | 阿里巴巴微服务全家桶，国内生态完善 |

### 3.2 微服务组件

| 组件 | 作用 | 选型理由 |
|------|------|----------|
| Nacos | 注册中心/配置中心 | 相比Eureka，支持配置中心，国内文档完善 |
| Spring Cloud Gateway | 服务网关 | 响应式编程，性能优于Zuul |
| OpenFeign | 声明式HTTP客户端 | 简化服务间调用，支持负载均衡 |
| Sentinel | 服务容错 | 阿里开源，支持限流、熔断、降级 |
| Spring Cloud Stream | 消息驱动框架 | 统一消息编程模型，支持多种MQ |

### 3.3 数据层

| 技术 | 版本 | 选型理由 |
|------|------|----------|
| MyBatis-Plus | 3.5.3.1 | 增强MyBatis，简化CRUD操作 |
| MySQL | 8.0.33 | 主流关系型数据库，事务支持完善 |
| RocketMQ | 4.9.5 | 阿里开源消息队列，高吞吐、低延迟 |

### 3.4 其他组件

| 技术 | 作用 |
|------|------|
| Lombok | 简化Java代码，自动生成getter/setter |
| JWT | 用户认证Token生成 |

## 四、模块划分与职责

### 4.1 模块结构

```
seckill-parent (父工程)
├── seckill-gateway      # 网关服务
├── seckill-user         # 用户服务
├── seckill-product      # 商品服务
├── seckill-order        # 订单服务
├── seckill-stock        # 库存服务
└── seckill-mq-consumer  # 消息消费者
```

### 4.2 各模块职责

| 模块 | 端口 | 职责 | 核心功能 |
|------|------|------|----------|
| seckill-gateway | 9000 | API网关 | 路由转发、负载均衡、链路追踪、CORS处理 |
| seckill-user | 8081 | 用户服务 | 用户注册、登录、Token管理 |
| seckill-product | 8082 | 商品服务 | 商品查询、秒杀逻辑、库存扣减、消息发送 |
| seckill-order | 8083 | 订单服务 | 订单创建、订单查询、服务调用 |
| seckill-stock | 8084 | 库存服务 | 库存管理、库存日志记录 |
| seckill-mq-consumer | 8085 | 消息消费者 | 消费秒杀消息、创建订单、扣减库存 |

### 4.3 模块依赖关系

```mermaid
graph TD
    A[seckill-gateway] --> B[seckill-user]
    A --> C[seckill-product]
    A --> D[seckill-order]
    A --> E[seckill-stock]
    
    D --> C
    D --> E
    D --> B
    
    F[seckill-mq-consumer] --> C
    F --> D
    F --> E
```

## 五、核心流程说明

### 5.1 用户登录流程

1. 用户输入用户名和密码
2. 网关路由请求到用户服务
3. 用户服务查询数据库验证用户
4. 验证成功后生成JWT Token
5. 返回用户信息和Token

### 5.2 秒杀流程

1. **前置检查**
   - 验证用户登录状态
   - 检查商品是否存在
   - 检查秒杀库存是否充足
   - 检查用户是否超过限购数量

2. **库存扣减**
   - 使用数据库乐观锁扣减库存
   - 记录用户购买记录（限购控制）

3. **异步处理**
   - 发送秒杀消息到RocketMQ
   - 返回用户秒杀成功提示

4. **消息消费**
   - 消费者接收消息
   - 创建订单记录
   - 扣减实际库存
   - 记录库存操作日志

### 5.3 库存重置流程

1. 管理员输入商品ID
2. 调用商品服务的库存重置接口
3. 将秒杀库存重置为原始库存数量

## 六、部署架构说明

### 6.1 开发环境部署

```mermaid
graph LR
    subgraph 开发机
        A[IDEA] --> B[Maven构建]
        B --> C[启动微服务]
    end
    
    subgraph 本地中间件
        D[Nacos]
        E[RocketMQ]
        F[MySQL]
    end
    
    C --> D
    C --> E
    C --> F
```

### 6.2 生产环境部署建议

```mermaid
graph TB
    subgraph 负载均衡层
        LB[Nginx负载均衡]
    end
    
    subgraph 网关集群
        GW1[Gateway实例1]
        GW2[Gateway实例2]
    end
    
    subgraph 服务集群
        S1[微服务实例]
        S2[微服务实例]
        S3[微服务实例]
    end
    
    subgraph 中间件集群
        NACOS[Nacos集群]
        MQ[RocketMQ集群]
        DB[MySQL主从]
    end
    
    LB --> GW1
    LB --> GW2
    GW1 --> S1
    GW1 --> S2
    GW2 --> S2
    GW2 --> S3
    S1 --> NACOS
    S1 --> MQ
    S1 --> DB
```

### 6.3 端口规划

| 服务 | 开发端口 | 生产端口 |
|------|----------|----------|
| Nacos | 8848 | 8848 |
| RocketMQ NameServer | 9876 | 9876 |
| RocketMQ Broker | 10911 | 10911 |
| MySQL | 3306 | 3306 |
| Gateway | 9000 | 80/443 |
| seckill-user | 8081 | 动态分配 |
| seckill-product | 8082 | 动态分配 |
| seckill-order | 8083 | 动态分配 |
| seckill-stock | 8084 | 动态分配 |
| seckill-mq-consumer | 8085 | 动态分配 |

## 七、设计亮点

### 7.1 高并发处理

- **异步处理**：秒杀成功后通过消息队列异步创建订单，降低系统耦合度
- **库存预热**：秒杀前预加载库存数据，减少数据库压力
- **限购控制**：通过用户ID和IP地址双重限购，防止黄牛刷单

### 7.2 服务治理

- **服务注册发现**：Nacos实现服务自动注册和发现
- **负载均衡**：Spring Cloud LoadBalancer实现客户端负载均衡
- **服务容错**：Sentinel实现熔断降级，防止雪崩效应

### 7.3 数据一致性

- **乐观锁**：库存扣减使用数据库乐观锁，防止超卖
- **事务管理**：关键操作使用Spring事务保证原子性
- **消息可靠**：RocketMQ保证消息不丢失

## 八、扩展方向

1. **缓存优化**：引入Redis缓存热点数据
2. **分布式事务**：集成Seata实现分布式事务
3. **链路追踪**：集成Sleuth+Zipkin实现全链路追踪
4. **容器化部署**：Docker+K8s实现容器化部署
5. **监控告警**：Prometheus+Grafana实现监控告警
