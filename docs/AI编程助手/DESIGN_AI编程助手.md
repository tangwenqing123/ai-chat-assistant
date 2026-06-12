# DESIGN - AI编程助手项目架构设计文档

## 1. 整体架构

### 1.1 架构图

```mermaid
graph TB
    subgraph Client
        A[客户端]
    end
    
    subgraph API层
        B[ChatController]
        C[RagController]
        D[ToolController]
        E[MemoryController]
    end
    
    subgraph Service层
        F[ChatService]
        G[RagService]
        H[ToolService]
        I[MemoryService]
        J[AIService]
    end
    
    subgraph LangChain4j层
        K[ChatModel]
        L[EmbeddingModel]
        M[VectorStore]
        N[ToolExecutor]
        O[Memory]
    end
    
    subgraph 数据源
        P[(SQLite)]
        Q[(知识库文件)]
        R[DeepSeek API]
    end
    
    A --> B & C & D & E
    B --> F
    C --> G
    D --> H
    E --> I
    F --> J & I
    G --> J & M
    H --> N
    J --> K
    K --> R
    M --> L & Q
    I --> P
    H --> P
```

### 1.2 架构风格
采用集成式单体应用（Integrated Monolith）架构，分层清晰，便于学习和扩展。

---

## 2. 分层设计

### 2.1 分层结构

| 层级 | 名称 | 职责 | 技术实现 |
| :--- | :--- | :--- | :--- |
| Layer 1 | Controller层 | 处理HTTP请求，参数校验，响应封装 | Spring Web |
| Layer 2 | Service层 | 业务逻辑处理，事务管理 | Spring Service |
| Layer 3 | LangChain4j层 | AI能力封装，工具调用，RAG处理 | LangChain4j |
| Layer 4 | 数据源层 | 数据持久化，外部API调用 | Spring Data JPA + SQLite |

### 2.2 模块划分

```mermaid
graph LR
    subgraph ai-chat-assistant
        A[controller] --> B[service]
        B --> C[langchain4j]
        B --> D[repository]
        C --> E[model]
        F[config] --> B & C
        G[dto] --> A & B
    end
```

---

## 3. 核心组件

### 3.1 组件列表

| 组件 | 职责 | 所属模块 |
| :--- | :--- | :--- |
| ChatController | 对话API入口 | controller |
| RagController | RAG知识库API入口 | controller |
| ToolController | 工具调用API入口 | controller |
| MemoryController | 对话记忆管理API | controller |
| ChatService | 对话业务逻辑 | service |
| RagService | RAG问答逻辑 | service |
| ToolService | 工具注册与调用 | service |
| MemoryService | 对话记忆管理 | service |
| AIService | AI模型调用封装 | service |
| ChatModelConfig | AI模型配置 | config |
| VectorStoreConfig | 向量存储配置 | config |
| ChatMessageRepository | 对话消息持久化 | repository |
| KnowledgeDocumentRepository | 知识库文档持久化 | repository |

### 3.2 组件关系图

```mermaid
sequenceDiagram
    participant Client
    participant ChatController
    participant ChatService
    participant AIService
    participant MemoryService
    participant ChatModel
    participant DeepSeek

    Client->>ChatController: POST /api/chat
    ChatController->>ChatService: chat(request)
    ChatService->>MemoryService: loadConversation(chatId)
    MemoryService-->>ChatService: List<ChatMessage>
    ChatService->>AIService: generate(messages)
    AIService->>ChatModel: generate(messages)
    ChatModel->>DeepSeek: API Request
    DeepSeek-->>ChatModel: API Response
    ChatModel-->>AIService: AiMessage
    AIService-->>ChatService: String response
    ChatService->>MemoryService: saveMessage(chatId, message)
    ChatService-->>ChatController: ChatResponse
    ChatController-->>Client: 200 OK
```

---

## 4. 接口契约定义

### 4.1 对话接口

| API路径 | HTTP方法 | Controller | 功能描述 |
| :--- | :--- | :--- | :--- |
| `/api/chat` | POST | ChatController | 发送消息，获取AI响应 |
| `/api/chat/stream` | GET | ChatController | 流式消息响应（SSE） |
| `/api/chat/{chatId}` | GET | ChatController | 获取对话历史 |
| `/api/chat/{chatId}` | DELETE | ChatController | 删除对话 |
| `/api/chat/list` | GET | ChatController | 获取对话列表 |

**POST /api/chat 请求体**
```json
{
    "chatId": "string (可选，不传则新建对话)",
    "message": "string (必填，用户消息)",
    "structuredOutput": "boolean (可选，是否结构化输出)",
    "toolEnabled": "boolean (可选，是否启用工具调用)"
}
```

**POST /api/chat 响应体**
```json
{
    "chatId": "string",
    "messageId": "string",
    "response": "string",
    "timestamp": "datetime",
    "sources": ["string"] (RAG来源),
    "toolUsed": "boolean"
}
```

### 4.2 RAG知识库接口

| API路径 | HTTP方法 | Controller | 功能描述 |
| :--- | :--- | :--- | :--- |
| `/api/rag/docs` | POST | RagController | 上传文档到知识库 |
| `/api/rag/docs` | GET | RagController | 获取文档列表 |
| `/api/rag/docs/{docId}` | GET | RagController | 获取文档详情 |
| `/api/rag/docs/{docId}` | DELETE | RagController | 删除文档 |
| `/api/rag/query` | POST | RagController | RAG问答 |

### 4.3 工具调用接口

| API路径 | HTTP方法 | Controller | 功能描述 |
| :--- | :--- | :--- | :--- |
| `/api/tools` | GET | ToolController | 获取可用工具列表 |
| `/api/tools/{toolName}` | POST | ToolController | 手动调用工具 |

### 4.4 对话记忆接口

| API路径 | HTTP方法 | Controller | 功能描述 |
| :--- | :--- | :--- | :--- |
| `/api/memory/{chatId}` | GET | MemoryController | 获取对话记忆 |
| `/api/memory/{chatId}` | DELETE | MemoryController | 清除对话记忆 |

---

## 5. 数据流向图

### 5.1 对话流程

```mermaid
flowchart LR
    A[用户发送消息] --> B[ChatController]
    B --> C[ChatService]
    C --> D{是否有chatId?}
    D -->|是| E[MemoryService加载历史]
    D -->|否| F[创建新对话]
    E --> G[AIService调用AI]
    F --> G
    G --> H[ChatModel调用DeepSeek]
    H --> I[返回响应]
    I --> J[MemoryService保存消息]
    J --> K[返回给用户]
```

### 5.2 RAG流程

```mermaid
flowchart LR
    A[上传文档] --> B[RagController]
    B --> C[RagService]
    C --> D[EmbeddingModel向量化]
    D --> E[VectorStore存储]
    E --> F[SQLite记录元数据]
    
    G[RAG查询] --> H[RagController]
    H --> I[RagService]
    I --> J[EmbeddingModel向量化查询]
    J --> K[VectorStore相似度检索]
    K --> L[返回相关文档片段]
    L --> M[AIService基于文档生成回答]
    M --> N[返回带来源的回答]
```

---

## 6. 异常处理策略

### 6.1 异常类型

| 异常类型 | HTTP状态码 | 场景 |
| :--- | :--- | :--- |
| BadRequestException | 400 | 请求参数错误 |
| NotFoundException | 404 | 资源不存在 |
| ServiceUnavailableException | 503 | AI服务不可用 |
| RateLimitException | 429 | 请求频率超限 |
| InternalServerError | 500 | 系统内部错误 |

### 6.2 全局异常处理

使用 `@RestControllerAdvice` 统一处理异常，返回标准化错误响应：

```json
{
    "code": "string (错误码)",
    "message": "string (错误信息)",
    "timestamp": "datetime",
    "path": "string (请求路径)"
}
```

---

## 7. 配置与环境

### 7.1 配置文件结构

```
src/main/resources/
├── application.yml          # 主配置文件
├── application-dev.yml      # 开发环境
├── application-prod.yml     # 生产环境
└── schema.sql               # 数据库初始化
```

### 7.2 关键配置项

| 配置项 | 说明 | 示例值 |
| :--- | :--- | :--- |
| ai.api-key | DeepSeek API Key | sk-xxx |
| ai.base-url | DeepSeek API 地址 | https://api.deepseek.com |
| ai.model | 模型名称 | deepseek-chat |
| vector-store.path | 向量存储路径 | ./data/vectorstore |
| knowledge-base.path | 知识库文件路径 | ./data/docs |