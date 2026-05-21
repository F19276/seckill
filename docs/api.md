# 接口文档

## 一、接口概述

本文档描述了电商秒杀系统的所有REST API接口。

**基础URL**：
- 开发环境：`http://localhost:{port}`
- 通过网关：`http://localhost:9000/{service}`

**服务端口映射**：
| 服务 | 端口 | 网关路径 |
|------|------|----------|
| 用户服务 | 8081 | /user |
| 商品服务 | 8082 | /product |
| 订单服务 | 8083 | /order |
| 库存服务 | 8084 | /stock |

**通用响应格式**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

**通用错误码**：
| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未授权/认证失败 |
| 403 | 禁止访问/超过限购 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |
| 503 | 服务暂不可用 |

---

## 二、用户服务接口 (seckill-user)

### 2.1 用户登录

**接口描述**：用户登录认证

**请求信息**：
- **URL**：`POST /user/login`
- **Content-Type**：`application/json`

**请求参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 密码（明文） |

**请求示例**：
```json
{
  "username": "admin",
  "password": "123456"
}
```

**响应示例**：
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "userId": 1,
    "username": "admin",
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }
}
```

**错误响应**：
```json
{
  "code": 401,
  "message": "用户名或密码错误"
}
```

---

### 2.2 用户注册

**接口描述**：注册新用户

**请求信息**：
- **URL**：`POST /user/register`
- **Content-Type**：`application/json`

**请求参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 密码 |
| email | String | 否 | 邮箱 |
| phone | String | 否 | 手机号 |

**请求示例**：
```json
{
  "username": "newuser",
  "password": "123456",
  "email": "newuser@example.com",
  "phone": "13800138003"
}
```

**响应示例**：
```json
{
  "code": 200,
  "message": "注册成功"
}
```

**错误响应**：
```json
{
  "code": 400,
  "message": "用户名已存在"
}
```

---

### 2.3 获取用户列表

**接口描述**：获取所有用户列表

**请求信息**：
- **URL**：`GET /user/list`

**响应示例**：
```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "username": "admin",
      "email": "admin@seckill.com",
      "phone": "13800138000",
      "status": 1,
      "createdAt": "2024-01-01T00:00:00"
    }
  ]
}
```

---

### 2.4 根据ID获取用户

**接口描述**：根据用户ID获取用户信息

**请求信息**：
- **URL**：`GET /user/{id}`

**路径参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 用户ID |

**响应示例**：
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "username": "admin",
    "email": "admin@seckill.com",
    "phone": "13800138000",
    "status": 1
  }
}
```

---

### 2.5 Token验证

**接口描述**：验证JWT Token有效性

**请求信息**：
- **URL**：`POST /user/validate`
- **Content-Type**：`application/json`

**请求参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| token | String | 是 | JWT Token |

**请求示例**：
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**响应示例**：
```json
{
  "code": 200,
  "data": {
    "userId": 1
  }
}
```

---

## 三、商品服务接口 (seckill-product)

### 3.1 获取秒杀商品列表

**接口描述**：获取所有参与秒杀的商品列表

**请求信息**：
- **URL**：`GET /product/list`

**响应示例**：
```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "name": "iPhone 15 Pro Max",
      "description": "苹果智能手机，256GB",
      "originalPrice": 8999.00,
      "seckillPrice": 6999.00,
      "stock": 100,
      "seckillStock": 10,
      "status": 1,
      "seckillStatus": 1,
      "startTime": "2024-01-01T10:00:00",
      "endTime": "2024-01-01T12:00:00"
    }
  ]
}
```

---

### 3.2 根据ID获取商品

**接口描述**：根据商品ID获取商品详情

**请求信息**：
- **URL**：`GET /product/{id}`

**路径参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 商品ID |

**响应示例**：
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "name": "iPhone 15 Pro Max",
    "description": "苹果智能手机，256GB",
    "originalPrice": 8999.00,
    "seckillPrice": 6999.00,
    "stock": 100,
    "seckillStock": 10,
    "status": 1,
    "seckillStatus": 1
  }
}
```

---

### 3.3 秒杀接口

**接口描述**：执行秒杀操作

**请求信息**：
- **URL**：`POST /product/seckill`
- **Content-Type**：`application/json`

**请求参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | Long | 是 | 用户ID |
| productId | Long | 是 | 商品ID |
| ipAddress | String | 否 | 用户IP地址 |

**请求示例**：
```json
{
  "userId": 1,
  "productId": 1,
  "ipAddress": "127.0.0.1"
}
```

**响应示例（成功）**：
```json
{
  "code": 200,
  "message": "秒杀成功，排队中",
  "orderNo": "SK1704067200000ABCD1234"
}
```

**响应示例（失败）**：
```json
{
  "code": 400,
  "message": "秒杀失败，商品已抢光"
}
```

**错误响应（超过限购）**：
```json
{
  "code": 403,
  "message": "超过限购数量"
}
```

---

### 3.4 库存预加载

**接口描述**：重置商品秒杀库存

**请求信息**：
- **URL**：`POST /product/prepare/{productId}`

**路径参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| productId | Long | 是 | 商品ID |

**响应示例**：
```json
{
  "code": 200,
  "message": "库存预加载成功"
}
```

---

## 四、订单服务接口 (seckill-order)

### 4.1 创建订单

**接口描述**：创建新订单

**请求信息**：
- **URL**：`POST /order/create`
- **Content-Type**：`application/json`

**请求参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | Long | 是 | 用户ID |
| productId | Long | 是 | 商品ID |
| quantity | Integer | 是 | 数量 |
| orderNo | String | 是 | 订单编号 |

**请求示例**：
```json
{
  "userId": 1,
  "productId": 1,
  "quantity": 1,
  "orderNo": "SK1704067200000ABCD1234"
}
```

**响应示例**：
```json
{
  "code": 200,
  "message": "订单创建成功",
  "data": {
    "orderId": 1,
    "orderNo": "SK1704067200000ABCD1234"
  }
}
```

---

### 4.2 获取用户订单列表

**接口描述**：获取指定用户的订单列表

**请求信息**：
- **URL**：`GET /order/list/{userId}`

**路径参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | Long | 是 | 用户ID |

**响应示例**：
```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "orderNo": "SK1704067200000ABCD1234",
      "userId": 1,
      "productId": 1,
      "productName": "iPhone 15 Pro Max",
      "unitPrice": 6999.00,
      "quantity": 1,
      "totalAmount": 6999.00,
      "status": 1,
      "createdAt": "2024-01-01T10:00:00"
    }
  ]
}
```

---

### 4.3 根据订单号获取订单

**接口描述**：根据订单编号获取订单详情

**请求信息**：
- **URL**：`GET /order/{orderNo}`

**路径参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderNo | String | 是 | 订单编号 |

**响应示例**：
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "orderNo": "SK1704067200000ABCD1234",
    "userId": 1,
    "productId": 1,
    "productName": "iPhone 15 Pro Max",
    "unitPrice": 6999.00,
    "quantity": 1,
    "totalAmount": 6999.00,
    "status": 1
  }
}
```

---

## 五、库存服务接口 (seckill-stock)

### 5.1 扣减库存

**接口描述**：扣减商品库存

**请求信息**：
- **URL**：`POST /stock/deduct`
- **Content-Type**：`application/json`

**请求参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| productId | Long | 是 | 商品ID |
| quantity | Integer | 是 | 扣减数量 |
| orderNo | String | 否 | 关联订单号 |

**请求示例**：
```json
{
  "productId": 1,
  "quantity": 1,
  "orderNo": "SK1704067200000ABCD1234"
}
```

**响应示例**：
```json
{
  "code": 200,
  "message": "库存扣减成功"
}
```

---

### 5.2 查询库存

**接口描述**：查询商品当前库存

**请求信息**：
- **URL**：`GET /stock/{productId}`

**路径参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| productId | Long | 是 | 商品ID |

**响应示例**：
```json
{
  "code": 200,
  "data": {
    "productId": 1,
    "stock": 99,
    "seckillStock": 9
  }
}
```

---

### 5.3 获取库存日志

**接口描述**：获取商品库存变动日志

**请求信息**：
- **URL**：`GET /stock/logs/{productId}`

**路径参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| productId | Long | 是 | 商品ID |

**响应示例**：
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "productId": 1,
      "beforeStock": 100,
      "afterStock": 99,
      "quantity": 1,
      "orderNo": "SK1704067200000ABCD1234",
      "type": 2,
      "createdAt": "2024-01-01T10:00:00"
    }
  ]
}
```

---

## 六、错误码说明

### 6.1 通用错误码

| 错误码 | 说明 | 处理建议 |
|--------|------|----------|
| 200 | 成功 | - |
| 400 | 请求参数错误 | 检查请求参数格式 |
| 401 | 未授权 | 重新登录获取Token |
| 403 | 禁止访问 | 检查权限或限购规则 |
| 404 | 资源不存在 | 检查请求的资源ID |
| 500 | 服务器内部错误 | 联系管理员查看日志 |
| 503 | 服务暂不可用 | 稍后重试（触发熔断） |

### 6.2 业务错误码

| 错误码 | 说明 | 场景 |
|--------|------|------|
| 401 | 用户名或密码错误 | 登录失败 |
| 400 | 用户名已存在 | 注册失败 |
| 403 | 超过限购数量 | 秒杀限购 |
| 400 | 秒杀失败，商品已抢光 | 库存不足 |
| 404 | 商品不存在 | 商品查询 |

---

## 七、接口调用示例

### 7.1 完整秒杀流程

```bash
# 1. 用户登录
curl -X POST http://localhost:8081/user/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'

# 2. 获取商品列表
curl http://localhost:8082/product/list

# 3. 执行秒杀
curl -X POST http://localhost:8082/product/seckill \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"productId":1,"ipAddress":"127.0.0.1"}'

# 4. 查询订单
curl http://localhost:8083/order/list/1
```

### 7.2 通过网关调用

```bash
# 通过网关访问用户服务
curl -X POST http://localhost:9000/user/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'

# 通过网关访问商品服务
curl http://localhost:9000/product/list
```
