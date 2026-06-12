# AI编程助手

基于 Java 17 + Spring Boot 3 构建的智能 AI 编程助手，集成 LangChain4j 框架，支持多种 AI 交互模式。

## 功能特性

- **普通对话** — 与 DeepSeek 大模型进行自由对话，解答编程问题
- **结构化输出** — 以结构化的 JSON 格式获取 AI 回复，便于程序解析与处理
- **工具调用** — 支持 AI 主动调用注册的工具函数（如文件操作、代码执行等），扩展助手能力
- **RAG 知识库问答** — 基于检索增强生成（Retrieval-Augmented Generation），从本地知识库中检索相关内容辅助回答，提升回答准确性
- **对话管理** — 支持多轮对话历史管理，创建、查看、删除对话会话

## 技术栈

| 技术 | 版本 |
|------|------|
| Java | 17 |
| Spring Boot | 3.1.8 |
| LangChain4j | 0.27.0 |
| SQLite | — |
| DeepSeek API | — |
| Maven | — |

## 项目结构

```
AI编程助手/
├── src/                  # 源代码
│   └── main/
│       ├── java/         # Java 源文件
│       └── resources/    # 配置文件
├── docs/                 # 文档
├── pom.xml               # Maven 构建配置
└── README.md             # 本文件
```

## 运行说明

### 前置条件

- JDK 17+
- Maven 3.8+

### 配置

在 `src/main/resources/application.yml` 中配置 DeepSeek API Key：

```yaml
deepseek:
  api-key: your-api-key-here
```

### 构建与运行

```bash
# 编译打包
mvn clean package

# 运行
java -jar target/ai-coding-assistant-*.jar
```

### 访问

启动后访问：`http://localhost:8080`

## 许可证

本项目仅供学习交流使用。
