# TASK - AI编程助手项目任务拆分文档

## 1. 任务依赖图

```mermaid
graph TD
    A[项目初始化] --> B[配置文件]
    B --> C[数据模型]
    C --> D[Repository层]
    D --> E[配置类]
    E --> F[工具类]
    F --> G[Service层]
    G --> H[Controller层]
    H --> I[异常处理]
    I --> J[测试用例]
```

---

## 2. 任务清单

### 任务1: 项目基础结构初始化

| 属性 | 内容 |
| :--- | :--- |
| ID | T001 |
| 名称 | 创建Spring Boot项目结构 |
| 优先级 | 高 |
| 前置依赖 | 无 |

**输入契约:**
- Java 21 开发环境
- Maven 构建工具

**输出契约:**
- `pom.xml` - Maven依赖管理
- `src/main/java/` - Java源码目录
- `src/main/resources/` - 资源文件目录
- `src/test/java/` - 测试目录
- `AiChatAssistantApplication.java` - Spring Boot启动类

**实现约束:**
- Spring Boot 3.2.x
- LangChain4j 最新稳定版
- SQLite JPA支持
- Spring Web

---

### 任务2: 配置文件创建

| 属性 | 内容 |
| :--- | :--- |
| ID | T002 |
| 名称 | 创建配置文件 |
| 优先级 | 高 |
| 前置依赖 | T001 |

**输入契约:**
- 项目结构已创建

**输出契约:**
- `application.yml` - 主配置文件
- `application-dev.yml` - 开发环境配置
- `application-prod.yml` - 生产环境配置

**实现约束:**
- 配置DeepSeek API参数
- SQLite数据库配置
- 向量存储路径配置

---

### 任务3: 数据模型定义

| 属性 | 内容 |
| :--- | :--- |
| ID | T003 |
| 名称 | 创建DTO和Entity类 |
| 优先级 | 高 |
| 前置依赖 | T001 |

**输入契约:**
- 项目结构已创建

**输出契约:**
- `entity/ChatMessage.java` - 对话消息实体
- `entity/Conversation.java` - 对话实体
- `entity/KnowledgeDocument.java` - 知识库文档实体
- `dto/ChatRequest.java` - 对话请求DTO
- `dto/ChatResponse.java` - 对话响应DTO
- `dto/RagQueryRequest.java` - RAG查询请求DTO
- `dto/ToolResult.java` - 工具调用结果DTO

**实现约束:**
- 使用JPA注解
- 使用Lombok简化代码
- 字段命名规范

---

### 任务4: Repository层实现

| 属性 | 内容 |
| :--- | :--- |
| ID | T004 |
| 名称 | 创建Repository接口 |
| 优先级 | 高 |
| 前置依赖 | T003 |

**输入契约:**
- Entity类已创建

**输出契约:**
- `repository/ChatMessageRepository.java`
- `repository/ConversationRepository.java`
- `repository/KnowledgeDocumentRepository.java`

**实现约束:**
- 继承JpaRepository
- 自定义查询方法

---

### 任务5: 配置类实现

| 属性 | 内容 |
| :--- | :--- |
| ID | T005 |
| 名称 | 创建配置类 |
| 优先级 | 高 |
| 前置依赖 | T002 |

**输入契约:**
- 配置文件已创建

**输出契约:**
- `config/ChatModelConfig.java` - AI模型配置
- `config/VectorStoreConfig.java` - 向量存储配置
- `config/AppConfig.java` - 应用配置

**实现约束:**
- 使用LangChain4j配置ChatModel
- 配置EmbeddingModel
- 配置VectorStore

---

### 任务6: 工具类实现

| 属性 | 内容 |
| :--- | :--- |
| ID | T006 |
| 名称 | 创建工具类 |
| 优先级 | 高 |
| 前置依赖 | T001 |

**输入契约:**
- 项目结构已创建

**输出契约:**
- `tool/CalculatorTool.java` - 计算器工具
- `tool/FileTool.java` - 文件操作工具
- `tool/WebRequestTool.java` - 网络请求工具
- `tool/BusinessTool.java` - 业务工具

**实现约束:**
- 使用LangChain4j @Tool注解
- 工具方法有明确用途描述

---

### 任务7: Service层实现

| 属性 | 内容 |
| :--- | :--- |
| ID | T007 |
| 名称 | 创建Service层 |
| 优先级 | 高 |
| 前置依赖 | T004, T005, T006 |

**输入契约:**
- Repository层已创建
- 配置类已创建
- 工具类已创建

**输出契约:**
- `service/AIService.java` - AI服务
- `service/ChatService.java` - 对话服务
- `service/RagService.java` - RAG服务
- `service/ToolService.java` - 工具服务
- `service/MemoryService.java` - 记忆服务

**实现约束:**
- 使用@Service注解
- 事务管理
- 异常处理

---

### 任务8: Controller层实现

| 属性 | 内容 |
| :--- | :--- |
| ID | T008 |
| 名称 | 创建Controller层 |
| 优先级 | 高 |
| 前置依赖 | T003, T007 |

**输入契约:**
- DTO类已创建
- Service层已创建

**输出契约:**
- `controller/ChatController.java` - 对话控制器
- `controller/RagController.java` - RAG控制器
- `controller/ToolController.java` - 工具控制器
- `controller/MemoryController.java` - 记忆控制器

**实现约束:**
- RESTful API设计
- 参数校验
- SSE流式支持

---

### 任务9: 异常处理实现

| 属性 | 内容 |
| :--- | :--- |
| ID | T009 |
| 名称 | 创建全局异常处理 |
| 优先级 | 中 |
| 前置依赖 | T001 |

**输入契约:**
- 项目结构已创建

**输出契约:**
- `exception/GlobalExceptionHandler.java` - 全局异常处理器
- `exception/CustomException.java` - 自定义异常基类
- `exception/BadRequestException.java` - 请求错误异常
- `exception/NotFoundException.java` - 资源不存在异常

**实现约束:**
- 使用@RestControllerAdvice
- 统一错误响应格式

---

### 任务10: 测试用例编写

| 属性 | 内容 |
| :--- | :--- |
| ID | T010 |
| 名称 | 创建测试用例 |
| 优先级 | 中 |
| 前置依赖 | T004, T007 |

**输入契约:**
- Repository层已创建
- Service层已创建

**输出契约:**
- `repository/ChatMessageRepositoryTest.java`
- `service/ChatServiceTest.java`
- `service/RagServiceTest.java`

**实现约束:**
- 使用Spring Boot Test
- 单元测试覆盖核心逻辑

---

## 3. 任务顺序说明

| 阶段 | 任务 | 说明 |
| :--- | :--- | :--- |
| 初始化 | T001, T002 | 创建项目基础 |
| 数据层 | T003, T004 | 定义数据模型和持久化 |
| 配置层 | T005 | AI模型和向量存储配置 |
| 工具层 | T006 | 创建工具调用类 |
| 业务层 | T007 | 实现业务逻辑 |
| 控制层 | T008 | 暴露API接口 |
| 保障层 | T009, T010 | 异常处理和测试 |

---

## 4. 验收标准汇总

| 任务 | 验收标准 |
| :--- | :--- |
| T001 | 项目结构完整，可编译通过 |
| T002 | 配置文件齐全，支持多环境 |
| T003 | 实体和DTO定义完整 |
| T004 | Repository接口正确继承JpaRepository |
| T005 | AI模型和向量存储配置正确 |
| T006 | 工具类使用@Tool注解，可被LangChain4j调用 |
| T007 | Service层实现完整业务逻辑 |
| T008 | API接口符合设计文档，支持SSE |
| T009 | 异常处理统一，返回标准化响应 |
| T010 | 单元测试覆盖核心功能，测试通过 |