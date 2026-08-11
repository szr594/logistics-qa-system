# 物流行业智能问答系统 — API 接口文档

> **Base URL (Java Backend)**: `http://localhost:8080`
> **Base URL (AI Service)**: `http://localhost:8001`
> **认证方式**: JWT Bearer Token（请求头 `Authorization: Bearer <token>`）
> **版本**: v1.0

---

## 目录

- [1. 通用约定](#1-通用约定)
  - [1.1 统一响应格式](#11-统一响应格式)
  - [1.2 分页响应格式](#12-分页响应格式)
  - [1.3 JWT 认证规则](#13-jwt-认证规则)
  - [1.4 状态码说明](#14-状态码说明)
- [2. 用户管理](#2-用户管理)
  - [2.1 用户登录](#21-用户登录)
  - [2.2 用户注册](#22-用户注册)
  - [2.3 获取当前用户信息](#23-获取当前用户信息)
- [3. 运单管理](#3-运单管理)
  - [3.1 运单分页列表](#31-运单分页列表)
  - [3.2 创建运单](#32-创建运单)
  - [3.3 查询运单详情](#33-查询运单详情)
  - [3.4 更新运单状态](#34-更新运单状态)
  - [3.5 运单物流追踪](#35-运单物流追踪)
- [4. 货物管理](#4-货物管理)
  - [4.1 货物分页列表](#41-货物分页列表)
  - [4.2 创建货物](#42-创建货物)
  - [4.3 更新货物](#43-更新货物)
  - [4.4 删除货物](#44-删除货物)
- [5. 智能问答（Java 网关层）](#5-智能问答java-网关层)
  - [5.1 智能提问（SSE 流式）](#51-智能提问sse-流式)
  - [5.2 获取聊天历史](#52-获取聊天历史)
- [6. AI 服务 — 智能问答](#6-ai-服务--智能问答)
  - [6.1 问答（非流式）](#61-问答非流式)
  - [6.2 问答（SSE 流式）](#62-问答sse-流式)
- [7. AI 服务 — 知识库管理](#7-ai-服务--知识库管理)
  - [7.1 上传文档到向量库](#71-上传文档到向量库)
  - [7.2 检索知识库](#72-检索知识库)
- [8. 健康检查](#8-健康检查)
- [9. 接口总览表](#9-接口总览表)

---

## 1. 通用约定

### 1.1 统一响应格式

所有 Java Backend 接口统一返回以下 JSON 结构：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| `code` | `int` | 状态码：200=成功，400=请求错误，401=未认证，404=未找到，500=服务器错误 |
| `message` | `String` | 提示信息 |
| `data` | `T` | 业务数据，泛型 |

### 1.2 分页响应格式

分页接口返回 MyBatis-Plus 的 `Page<T>` 结构：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  }
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| `records` | `List<T>` | 当前页数据列表 |
| `total` | `long` | 总记录数 |
| `size` | `long` | 每页条数 |
| `current` | `long` | 当前页码 |
| `pages` | `long` | 总页数 |

### 1.3 JWT 认证规则

| 路径 | 是否需要认证 | 说明 |
|------|:---:|------|
| `/api/user/login` | ❌ | 登录接口 |
| `/api/user/register` | ❌ | 注册接口 |
| `/api/chat/ask` | ❌ | 问答接口（支持可选 userId） |
| 其他所有 `/api/**` | ✅ | 请求头需携带 `Authorization: Bearer <token>` |

**认证流程**：
1. 客户端登录获取 JWT Token
2. 后续请求在请求头添加 `Authorization: Bearer <token>`
3. 拦截器解析 Token，校验过期时间
4. 验证通过后将 `userId`、`username`、`role` 注入请求属性
5. 验证失败返回 `401` 状态码

### 1.4 状态码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 400 | 请求参数错误 / 业务校验失败 |
| 401 | 未认证或 Token 过期 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 2. 用户管理

### 2.1 用户登录

用户名密码登录，验证成功后返回 JWT 令牌。

```
POST /api/user/login
```

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|:---:|------|
| `username` | `String` | ✅ | 用户名 |
| `password` | `String` | ✅ | 密码 |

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
  "message": "操作成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "user": {
      "id": 1,
      "username": "admin",
      "role": "ADMIN",
      "phone": "13800138000",
      "createTime": "2025-07-01T10:00:00"
    }
  }
}
```

**错误响应**：

| code | message | 说明 |
|------|---------|------|
| 400 | 用户名或密码错误 | 凭证不正确 |

---

### 2.2 用户注册

注册新用户账号。

```
POST /api/user/register
```

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|:---:|------|
| `username` | `String` | ✅ | 用户名 |
| `password` | `String` | ✅ | 密码 |
| `role` | `String` | ✅ | 角色 |
| `phone` | `String` | ❌ | 手机号 |

```json
{
  "username": "newuser",
  "password": "123456",
  "role": "USER",
  "phone": "13900139000"
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 4,
    "username": "newuser",
    "role": "USER",
    "phone": "13900139000",
    "createTime": "2025-08-01T12:00:00"
  }
}
```

---

### 2.3 获取当前用户信息

根据 JWT 中的 userId 获取当前登录用户信息。

```
GET /api/user/info
```

**请求头**：

```
Authorization: Bearer <token>
```

**响应示例**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "admin",
    "role": "ADMIN",
    "phone": "13800138000",
    "createTime": "2025-07-01T10:00:00"
  }
}
```

---

## 3. 运单管理

### 3.1 运单分页列表

分页查询运单列表，支持按状态筛选。

```
GET /api/waybill/list
```

**查询参数**：

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|:---:|--------|------|
| `page` | `int` | ❌ | `1` | 页码 |
| `size` | `int` | ❌ | `10` | 每页条数 |
| `status` | `String` | ❌ | — | 运单状态筛选 |

**响应示例**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "waybillNo": "WB20250701120001",
        "senderName": "张三",
        "senderPhone": "13800001111",
        "senderAddr": "北京市朝阳区A路1号",
        "receiverName": "李四",
        "receiverPhone": "13800002222",
        "receiverAddr": "上海市浦东新区B路2号",
        "cargoName": "电子产品",
        "cargoWeight": 10.50,
        "cargoVolume": 2.30,
        "status": "运输中",
        "fee": 85.00,
        "createTime": "2025-07-01T12:00:00",
        "updateTime": "2025-07-02T08:00:00"
      }
    ],
    "total": 50,
    "size": 10,
    "current": 1,
    "pages": 5
  }
}
```

**运单状态流转**：`待揽收 → 已揽收 → 运输中 → 派送中 → 已签收`

---

### 3.2 创建运单

创建新运单，系统自动生成运单号并计算运费。

```
POST /api/waybill/create
```

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|:---:|------|
| `senderName` | `String` | ✅ | 寄件人姓名 |
| `senderPhone` | `String` | ✅ | 寄件人电话 |
| `senderAddr` | `String` | ✅ | 寄件人地址 |
| `receiverName` | `String` | ✅ | 收件人姓名 |
| `receiverPhone` | `String` | ✅ | 收件人电话 |
| `receiverAddr` | `String` | ✅ | 收件人地址 |
| `cargoName` | `String` | ✅ | 货物名称 |
| `cargoWeight` | `BigDecimal` | ✅ | 货物重量（kg） |
| `cargoVolume` | `BigDecimal` | ✅ | 货物体积（m³） |

```json
{
  "senderName": "张三",
  "senderPhone": "13800001111",
  "senderAddr": "北京市朝阳区A路1号",
  "receiverName": "李四",
  "receiverPhone": "13800002222",
  "receiverAddr": "上海市浦东新区B路2号",
  "cargoName": "电子产品",
  "cargoWeight": 10.50,
  "cargoVolume": 2.30
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 51,
    "waybillNo": "WB20250801143025",
    "senderName": "张三",
    "senderPhone": "13800001111",
    "senderAddr": "北京市朝阳区A路1号",
    "receiverName": "李四",
    "receiverPhone": "13800002222",
    "receiverAddr": "上海市浦东新区B路2号",
    "cargoName": "电子产品",
    "cargoWeight": 10.50,
    "cargoVolume": 2.30,
    "status": "待揽收",
    "fee": 85.00,
    "createTime": "2025-08-01T14:30:25",
    "updateTime": "2025-08-01T14:30:25"
  }
}
```

> **运单号生成规则**：`WB` + 时间戳（yyyyMMddHHmmss） + 4位随机数
> **运费计算规则**：按重量和体积取大值计费

---

### 3.3 查询运单详情

根据运单号查询单个运单详情。

```
GET /api/waybill/{waybillNo}
```

**路径参数**：

| 参数 | 类型 | 说明 |
|------|------|------|
| `waybillNo` | `String` | 运单号 |

**响应示例**：同 [3.1](#31-运单分页列表) 中 records 单条结构。

**错误响应**：

| code | message |
|------|---------|
| 404 | 运单不存在 |

---

### 3.4 更新运单状态

根据运单号更新运单状态。

```
PUT /api/waybill/status
```

**查询参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|:---:|------|
| `waybillNo` | `String` | ✅ | 运单号 |
| `status` | `String` | ✅ | 新状态值 |

**响应示例**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": true
}
```

---

### 3.5 运单物流追踪

根据运单号查询运单物流状态，用于前端物流追踪展示。

```
GET /api/waybill/track/{waybillNo}
```

**路径参数**：

| 参数 | 类型 | 说明 |
|------|------|------|
| `waybillNo` | `String` | 运单号 |

**响应示例**：同 [3.1](#31-运单分页列表) 中 records 单条结构。

---

## 4. 货物管理

### 4.1 货物分页列表

分页查询货物列表。

```
GET /api/cargo/list
```

**查询参数**：

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|:---:|--------|------|
| `page` | `int` | ❌ | `1` | 页码 |
| `size` | `int` | ❌ | `10` | 每页条数 |

**响应示例**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "cargoName": "电子产品",
        "cargoType": "贵重物品",
        "weight": 10.50,
        "volume": 2.30,
        "unit": "箱",
        "description": "精密电子设备，轻拿轻放"
      }
    ],
    "total": 30,
    "size": 10,
    "current": 1,
    "pages": 3
  }
}
```

---

### 4.2 创建货物

创建新货物记录。

```
POST /api/cargo/create
```

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|:---:|------|
| `cargoName` | `String` | ✅ | 货物名称 |
| `cargoType` | `String` | ❌ | 货物类型 |
| `weight` | `BigDecimal` | ❌ | 重量（kg） |
| `volume` | `BigDecimal` | ❌ | 体积（m³） |
| `unit` | `String` | ❌ | 单位 |
| `description` | `String` | ❌ | 描述 |

**响应示例**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 31,
    "cargoName": "家具",
    "cargoType": "大件物品",
    "weight": 50.00,
    "volume": 1.50,
    "unit": "件",
    "description": "实木家具"
  }
}
```

---

### 4.3 更新货物

根据货物 ID 更新货物信息。

```
PUT /api/cargo/update
```

**请求体**（需包含 `id`）：

```json
{
  "id": 1,
  "cargoName": "电子产品",
  "cargoType": "贵重物品",
  "weight": 12.00,
  "volume": 2.50,
  "unit": "箱",
  "description": "更新后的描述"
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": true
}
```

---

### 4.4 删除货物

根据货物 ID 删除货物记录。

```
DELETE /api/cargo/{id}
```

**路径参数**：

| 参数 | 类型 | 说明 |
|------|------|------|
| `id` | `Long` | 货物 ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": true
}
```

---

## 5. 智能问答（Java 网关层）

### 5.1 智能提问（SSE 流式）

用户提问，通过 SSE 流式返回 AI 回答。后端异步调用 Python AI 服务，先缓存热门问题到 Redis，再保存聊天记录。

```
POST /api/chat/ask
```

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|:---:|------|
| `question` | `String` | ✅ | 问题内容 |
| `sessionId` | `String` | ❌ | 会话 ID（多轮对话用） |

```json
{
  "question": "运单WB20250701120001到哪了？",
  "sessionId": "session-001"
}
```

**响应**：`Content-Type: text/event-stream`（SSE 事件流，超时 60000ms）

```
event: message
data: 根据运单号WB20250701120001查询，您的货物目前处于运输中状态...

event: done
data: [DONE]
```

| SSE 事件 | 说明 |
|----------|------|
| `message` | AI 回答内容（可能多次发送） |
| `done` | 标记流式输出结束，data 为 `[DONE]` |

> **缓存机制**：热门问题命中 Redis 缓存时直接返回，减少 AI 服务调用。

---

### 5.2 获取聊天历史

根据用户 ID 查询该用户的所有聊天历史记录。

```
GET /api/chat/history/{userId}
```

**路径参数**：

| 参数 | 类型 | 说明 |
|------|------|------|
| `userId` | `Long` | 用户 ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "userId": 1,
      "question": "怎么寄快递？",
      "answer": "您可以通过以下步骤寄快递...",
      "createTime": "2025-08-01T10:00:00"
    }
  ]
}
```

---

## 6. AI 服务 — 智能问答

> **Base URL**: `http://localhost:8001`
> AI 服务不实现 JWT 认证，由 Java 网关层统一鉴权。

### 6.1 问答（非流式）

调用 LangChain RAG Chain 获取完整回答后一次性返回。

```
POST /api/chat/ask
```

**请求体**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|:---:|------|
| `question` | `String` | ✅ | 问题内容 |
| `session_id` | `String` | ❌ | 会话 ID |
| `user_id` | `Integer` | ❌ | 用户 ID |

```json
{
  "question": "运费怎么计算？",
  "session_id": "session-001",
  "user_id": 1
}
```

**响应示例**：

```json
{
  "answer": "运费根据货物重量和体积计算，取两者中较大值...",
  "session_id": "session-001"
}
```

---

### 6.2 问答（SSE 流式）

SSE 流式返回，逐块输出 AI 回答内容。

```
POST /api/chat/ask/stream
```

**请求体**：同 [6.1](#61-问答非流式)

**响应**：`Content-Type: text/event-stream`

```
data: 运费根据货物

data: 重量和体积计算，

data: 取两者中较大值...

data: [DONE]
```

> **RAG 流程**：问题 → 向量检索（ChromaDB） → 提示词组装 → LLM 推理 → 流式输出

---

## 7. AI 服务 — 知识库管理

### 7.1 上传文档到向量库

上传文档到向量知识库，文档会自动切分、嵌入并存储到 ChromaDB。

```
POST /api/knowledge/upload
```

**Content-Type**: `multipart/form-data`

| 参数 | 位置 | 类型 | 必填 | 说明 |
|------|------|------|:---:|------|
| `file` | form-data | `File` | ✅ | 上传的文档文件 |

**响应示例**：

```json
{
  "message": "文档上传成功",
  "chunks": 15,
  "filename": "物流操作手册.pdf"
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| `message` | `String` | 上传结果消息 |
| `chunks` | `int` | 切分后的文档块数 |
| `filename` | `String` | 文件名 |

---

### 7.2 检索知识库

根据查询文本进行语义搜索，返回最相关的文档片段。

```
GET /api/knowledge/search
```

**查询参数**：

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|:---:|--------|------|
| `query` | `String` | ✅ | — | 检索查询文本 |
| `top_k` | `int` | ❌ | `5` | 返回结果数量 |

**响应示例**：

```json
{
  "results": [
    {
      "content": "运费计算标准：首重1kg以内10元，续重每kg加3元...",
      "metadata": {
        "source": "物流操作手册.pdf",
        "page": 5
      },
      "score": 0.95
    }
  ]
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| `results` | `List` | 检索结果列表 |
| `results[].content` | `String` | 匹配的文档内容 |
| `results[].metadata` | `Object` | 文档元数据 |
| `results[].score` | `float` | 相似度得分（0~1，越接近 1 越相关） |

---

## 8. 健康检查

AI 服务健康检查端点，用于探活。

```
GET /health
```

**响应示例**：

```json
{
  "status": "healthy",
  "service": "ai-service"
}
```

---

## 9. 接口总览表

### Java Backend（14 个接口）

| # | 方法 | 路径 | 认证 | SSE | 功能 |
|:-:|------|------|:---:|:---:|------|
| 1 | POST | `/api/user/login` | ❌ | ❌ | 用户登录 |
| 2 | POST | `/api/user/register` | ❌ | ❌ | 用户注册 |
| 3 | GET | `/api/user/info` | ✅ | ❌ | 获取当前用户信息 |
| 4 | GET | `/api/waybill/list` | ✅ | ❌ | 运单分页列表 |
| 5 | POST | `/api/waybill/create` | ✅ | ❌ | 创建运单 |
| 6 | GET | `/api/waybill/{waybillNo}` | ✅ | ❌ | 查询运单详情 |
| 7 | PUT | `/api/waybill/status` | ✅ | ❌ | 更新运单状态 |
| 8 | GET | `/api/waybill/track/{waybillNo}` | ✅ | ❌ | 运单物流追踪 |
| 9 | GET | `/api/cargo/list` | ✅ | ❌ | 货物分页列表 |
| 10 | POST | `/api/cargo/create` | ✅ | ❌ | 创建货物 |
| 11 | PUT | `/api/cargo/update` | ✅ | ❌ | 更新货物 |
| 12 | DELETE | `/api/cargo/{id}` | ✅ | ❌ | 删除货物 |
| 13 | POST | `/api/chat/ask` | ❌ | ✅ | 智能提问（SSE 流式） |
| 14 | GET | `/api/chat/history/{userId}` | ✅ | ❌ | 获取聊天历史 |

### AI Service（5 个接口）

| # | 方法 | 路径 | SSE | 功能 |
|:-:|------|------|:---:|------|
| 15 | POST | `/api/chat/ask` | ❌ | 问答（非流式） |
| 16 | POST | `/api/chat/ask/stream` | ✅ | 问答（SSE 流式） |
| 17 | POST | `/api/knowledge/upload` | ❌ | 上传文档到向量库 |
| 18 | GET | `/api/knowledge/search` | ❌ | 检索知识库 |
| 19 | GET | `/health` | ❌ | 健康检查 |
