# 物流行业智能问答系统

## 项目简介

物流行业智能问答系统是一个基于 **Java + Python 混合架构**的全栈项目，面向物流行业提供智能问答、运单管理、货物管理等核心功能。系统采用前后端分离架构，后端使用 SpringBoot 3 + MyBatisPlus + Redis 提供业务服务，AI 服务使用 Python FastAPI + LangChain + ChromaDB 实现 RAG 知识检索与 LLM 推理，前端使用 Vue3 + ElementPlus 构建交互界面。

## 技术栈

| 模块 | 技术 |
|------|------|
| 后端 | Java 17, SpringBoot 3.2, MyBatisPlus 3.5.5, Redis, JWT, SSE |
| AI服务 | Python 3.11, FastAPI, LangChain, ChromaDB, Sentence-Transformers |
| 前端 | Vue3 3.4, ElementPlus, Pinia, Vue Router, Axios |
| 数据库 | MySQL 8.0 |
| 部署 | Docker, Docker Compose |

## 系统架构

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│   Vue3      │────▶│  SpringBoot │────▶│  FastAPI    │
│  Frontend   │     │   Backend   │     │  AI Service │
│  :5173      │     │   :8080     │     │   :8001     │
└─────────────┘     └─────────────┘     └─────────────┘
                          │                    │
                    ┌─────┴─────┐        ┌─────┴─────┐
                    │  MySQL    │        │ ChromaDB  │
                    │  Redis    │        │ LLM API   │
                    └───────────┘        └───────────┘
```

**核心架构设计：**

- **前端 → 后端**：Axios + JWT 无状态认证，SSE 流式接收 AI 回答
- **后端 → AI 服务**：Java 线程池异步调用 AI 接口，SseEmitter 推流到前端
- **AI 服务 → LLM**：LangChain RAG Chain，`asyncio.to_thread` 线程池隔离，RunnableParallel 并行检索
- **缓存层**：Redis 热门问题缓存 30 分钟，命中后直接返回，降低 LLM 调用成本

## 核心功能

### 1. 用户认证
- JWT 无状态登录/注册，拦截器白名单放行
- Token 设定 24h 有效期

### 2. 运单管理（全生命周期）
- 运单号自动生成：`LQ` + 时间戳 + 4位随机数
- 费用自动计算：基础10元 + max(重量×5元/kg, 体积×2元/m³)
- 状态流转校验：8 种状态、结构化流转规则表
- 运单追踪时间线可视化

### 3. 货物管理
- 货物 CRUD，分页查询
- 支持贵重/普通/冷链/大件/特殊货物分类

### 4. 智能问答（RAG + 四种提示工程）
- **RAG 检索增强生成**（默认）：先查向量库再回答
- **Zero-shot**：直接 LLM 问答，无示例
- **Few-shot**：3个物流 QA 示例引导
- **Chain-of-Thought**：逐步推理式分析
- SSE 流式输出，实时打字效果
- Redis 热门问题缓存 30 分钟

### 5. 知识库管理
- MySQL 存储知识条目（CRUD + 分类筛选）
- ChromaDB 向量化存储，启动时自动播种物流知识
- 文档上传自动文本分割 + 向量化
- RecursiveCharacterTextSplitter 中文优化分隔

### 6. Docker 一键部署
- 5 服务编排：MySQL + Redis + Backend + AI Service + Frontend
- 健康检查 + 自动重启
- nginx 反向代理，SSE 长连接支持

## 目录结构

```
logistics-qa-system/
├── backend/                    # Java SpringBoot 后端
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/
│       ├── resources/application.yml
│       └── java/com/logistics/qa/
│           ├── LogisticsQaApplication.java
│           ├── config/         # Redis, MyBatisPlus, CORS, WebMvc 配置
│           ├── interceptor/    # JWT 拦截器
│           ├── utils/          # JWT, Result, PageResult, Redis 工具类
│           ├── entity/         # User, Waybill, Cargo, KnowledgeBase, ChatHistory
│           ├── dto/            # LoginDTO, WaybillDTO, ChatDTO
│           ├── mapper/         # MyBatisPlus Mapper
│           ├── service/impl/   # 业务逻辑实现
│           └── controller/     # REST API 控制器
├── ai-service/                 # Python FastAPI AI 服务
│   ├── requirements.txt
│   ├── Dockerfile
│   ├── .env.example
│   └── app/
│       ├── main.py             # FastAPI 入口 + 知识播种
│       ├── api/                # 路由：chat (4种模式), knowledge (上传/搜索)
│       ├── core/               # config, vectorstore, llm, prompt (4种模板), chain (模式切换)
│       ├── services/           # chat_service (流式+非流式), knowledge_service
│       └── models/             # Pydantic 数据模型
├── frontend/                   # Vue3 + ElementPlus 前端
│   ├── package.json
│   ├── vite.config.js
│   ├── Dockerfile
│   ├── nginx.conf              # SSE 长连接支持
│   └── src/
│       ├── main.js
│       ├── App.vue
│       ├── router/
│       ├── store/
│       ├── api/                # request, waybill, chat (SSE)
│       └── views/              # Login, Waybill (时间线), Cargo, Chat (四模式), Knowledge
├── database/
│   └── init.sql                # MySQL 初始化脚本（5表 + 15条种子数据）
├── docker-compose.yml
└── .gitignore
```

## 快速启动

### Docker Compose 一键部署

```bash
# 1. 配置环境变量
cp ai-service/.env.example ai-service/.env
# 编辑 .env 填入 OPENAI_API_KEY

# 2. 启动所有服务
docker-compose up -d

# 3. 访问前端
http://localhost

# 默认账号: admin / 123456
```

### 本地开发启动

```bash
# 1. 启动 MySQL 和 Redis
docker-compose up -d mysql redis

# 2. 初始化数据库
mysql -u root -proot123 logistics_db < database/init.sql

# 3. 启动后端 (Java 17 + Maven)
cd backend
mvn spring-boot:run

# 4. 启动 AI 服务 (Python 3.11)
cd ai-service
pip install -r requirements.txt
cp .env.example .env  # 编辑填入 OPENAI_API_KEY
uvicorn app.main:app --port 8001 --reload

# 5. 启动前端 (Node 18+)
cd frontend
npm install
npm run dev
```

访问 http://localhost:5173

## API 文档

### 用户接口
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/user/login | 用户登录 |
| POST | /api/user/register | 用户注册 |
| GET | /api/user/info | 获取用户信息 |

### 运单接口
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/waybill/list | 运单列表(分页+状态筛选) |
| POST | /api/waybill/create | 创建运单(自动生成单号+费用) |
| GET | /api/waybill/{waybillNo} | 运单详情 |
| PUT | /api/waybill/status | 更新状态(流转校验) |
| GET | /api/waybill/track/{waybillNo} | 运单追踪 |
| GET | /api/waybill/phone/{phone} | 按手机号查询 |

### 货物接口
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/cargo/list | 货物列表(分页) |
| POST | /api/cargo/create | 新增货物 |
| PUT | /api/cargo/update | 更新货物 |
| DELETE | /api/cargo/{id} | 删除货物 |

### 知识库接口
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/knowledge/list | 知识列表(分页+分类筛选) |
| POST | /api/knowledge/create | 新增知识 |
| PUT | /api/knowledge/update | 更新知识 |
| DELETE | /api/knowledge/{id} | 删除知识 |
| GET | /api/knowledge/search | 关键词搜索 |

### 问答接口
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/chat/sync-ask | 同步问答 |
| POST | /api/chat/ask | 流式问答(SSE) |
| GET | /api/chat/history/{userId} | 聊天历史 |

**问答请求参数：**
```json
{
  "question": "物流费用怎么计算？",
  "sessionId": "session_xxx",
  "userId": 1,
  "promptMode": "rag"
}
```
`promptMode` 可选值：`rag`（默认）、`zero_shot`、`few_shot`、`cot`

### AI服务接口
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/chat/ask | AI问答(支持prompt_mode) |
| POST | /api/chat/ask/stream | AI流式问答(SSE) |
| POST | /api/knowledge/upload | 上传知识文档(自动向量化) |
| GET | /api/knowledge/search | 向量库知识检索 |

## 核心设计亮点

### 1. JWT + Redis 双层缓存
- JWT 无状态认证，白名单放行登录注册
- Redis 热点问题缓存 30 分钟，降低 LLM API 调用量约 30%
- 缓存命中直接返回，避免重复调用 AI 服务

### 2. 运单全生命周期
- 8 种状态 + 结构化流转规则表
- 费用 = 基础费(10元) + max(重量费, 体积费)
- 运单号 = LQ + yyyyMMddHHmmss + 4位随机数

### 3. 四种提示词工程
- `RAG`：检索增强，基于 ChromaDB 向量库知识回答
- `Zero-shot`：直接 LLM 回答，适合简单问题
- `Few-shot`：3个物流示例引导，回答格式统一
- `CoT (Chain-of-Thought)`：五步推理法，适合复杂问题

### 4. SSE 流式输出
- Python 端：`asyncio.to_thread` 线程池运行同步 Chain，不阻塞事件循环
- Java 端：`SseEmitter` + CachedThreadPool 异步推流
- 前端：`fetch + ReadableStream` 逐字渲染，带闪烁光标

### 5. ChromaDB 持久化 + 启动播种
- 向量数据持久化到本地目录
- 启动时自动播种 10 条物流行业专业知识
- 文档上传自动文本分割（RecursiveCharacterTextSplitter 中文优化）
