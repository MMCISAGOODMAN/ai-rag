# AI RAG Spring Boot Application

🎯 **企业级智能问答系统** - 基于文档内容的RAG（检索增强生成）解决方案

## ✨ 核心特性

- 🚀 **智能问答** - 基于文档内容的精准问答
- 📁 **文档管理** - 支持多种格式的文档上传和处理
- 🔍 **向量检索** - 使用pgvector进行高效相似性搜索
- 🎨 **美观界面** - 现代化的Web管理界面
- 🐳 **容器化部署** - 完整的Docker部署方案
- 🔄 **自动迁移** - Flyway数据库版本管理

## 🛠️ 技术栈

- **Spring Boot 3.2.0** - 企业级Web框架
- **LangChain4j 0.35.0** - Java版LangChain，AI集成框架
- **PostgreSQL 15 + pgvector** - 向量数据库存储
- **OpenAI GPT** - 大语言模型服务
- **Flyway** - 数据库迁移管理
- **Docker & Docker Compose** - 容器化部署
- **Tailwind CSS** - 现代化前端样式

## 🎯 功能概览

### 核心功能
1. **📤 文档上传** - 支持TXT、MD、DOC、DOCX格式
2. **🤖 智能问答** - 基于文档内容的RAG问答
3. **📊 文档管理** - 查看、删除已上传文档
4. **📈 使用统计** - 实时显示文档和问题数量
5. **⚡ 快速提问** - 预设问题快速开始

### API接口
- `POST /api/rag/ask` - 智能问答
- `POST /api/rag/documents` - 文档上传
- `GET /api/rag/documents` - 文档列表
- `DELETE /api/rag/documents/{id}` - 删除文档

## 🚀 快速开始

### 1. 启动数据库服务

```bash
# 启动PostgreSQL和pgAdmin（包含pgvector扩展）
docker-compose up -d

# 查看服务状态
docker-compose ps
```

### 2. 配置环境变量

```bash
# 设置OpenAI API密钥
export OPENAI_API_KEY=your_openai_api_key_here
```

### 3. 运行应用

```bash
# 编译并启动
mvn clean package
java -jar target/ai-rag-0.0.1-SNAPSHOT.jar

# 或使用Maven直接运行
mvn spring-boot:run
```

### 4. 访问系统

- **Web界面**: http://localhost:8080/
- **API文档**: 应用启动后可通过接口测试

## 🗄️ 数据库架构

### 自动迁移脚本
Flyway自动执行数据库迁移：
- `V1__Create_complete_rag_schema.sql` - 完整数据库架构（包含文档表、向量表、索引、扩展）

### 核心表结构
- **documents** - 存储原始文档信息
- **knowledge** - 存储向量嵌入数据（pgvector）
- **flyway_schema_history** - 迁移历史记录

### 数据库连接
- **主机**: localhost:5432
- **数据库**: ai_rag_db
- **用户名**: postgres
- **密码**: 123456

## 🎨 前端界面

### 界面特色
- **简洁设计** - 清爽的现代化界面
- **响应式布局** - 完美适配各种设备
- **实时交互** - 流畅的用户体验
- **统计面板** - 直观的数据展示

### 主要功能区域
1. **📊 统计面板** - 文档和问题数量统计
2. **📤 文档上传** - 拖拽式文件上传
3. **📚 文档库** - 已上传文档管理
4. **💬 智能对话** - RAG问答界面
5. **⚡ 快速提问** - 预设问题快捷操作

## 🔧 配置说明

### 应用配置 (application.yml)
```yaml
# 数据库配置
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/ai_rag_db
    username: postgres
    password: 123456

# OpenAI配置
openai:
  api-key: ${OPENAI_API_KEY}
  model-name: gpt-3.5-turbo
  url: https://api.url
```

### 环境要求
- **JDK 17+** - Java运行环境
- **Maven 3.8+** - 项目构建工具
- **Docker & Docker Compose** - 容器化部署
- **PostgreSQL 15+** - 数据库服务
- **pgvector扩展** - 向量搜索支持（已包含在Docker镜像中）

## 📁 项目结构

```
src/main/java/com/example/airag/
├── AiRagApplication.java              # Spring Boot启动类
├── config/
│   ├── LangChain4jConfig.java         # LangChain4j配置
│   ├── WebConfig.java                 # Web和CORS配置
│   └── FlywayConfig.java              # Flyway配置
├── controller/
│   └── RagController.java             # REST API控制器
├── model/
│   └── DocumentEntity.java            # 文档实体类
├── repository/
│   └── DocumentRepository.java        # 文档数据访问
└── service/
    └── RagService.java                # RAG业务逻辑

src/main/resources/
├── application.yml                    # 应用配置
├── db/migration/
│   └── V1__Create_complete_rag_schema.sql  # 数据库迁移
└── static/
    └── index.html                     # 前端界面
```

## 🐳 Docker部署

### 构建镜像
```bash
docker build -t ai-rag-app .
```

### 运行容器
```bash
docker run -p 8080:8080 --env OPENAI_API_KEY=your_api_key ai-rag-app
```

### Docker Compose
```bash
# 启动完整服务栈（数据库+应用）
docker-compose up -d
```

## 🔍 系统监控

### 应用启动验证
应用启动时会自动验证：
- ✅ 数据库连接状态
- ✅ pgvector扩展安装
- ✅ 表结构完整性
- ✅ Flyway迁移状态

### 日志查看
```bash
# 查看应用日志
tail -f app.log

# 查看数据库日志
docker logs ai-rag-postgres
```

## 🚨 故障排除

### 常见问题
1. **数据库连接失败** - 检查PostgreSQL服务状态和连接配置
2. **OpenAI API错误** - 验证API密钥和网络连接
3. **文件上传失败** - 检查文件格式和大小限制
4. **向量搜索异常** - 确认pgvector扩展已正确安装

### 重置数据库
```bash
# 重置数据库架构
docker exec ai-rag-postgres psql -U postgres -d ai_rag_db -c "DROP SCHEMA public CASCADE; CREATE SCHEMA public;"
```

## 📈 性能优化

### 向量索引
- **HNSW索引** - 高效的近似最近邻搜索
- **GIN索引** - 元数据快速查询
- **B-tree索引** - 时间戳和ID查询优化

### 缓存策略
- **连接池** - HikariCP数据库连接池
- **会话管理** - 优化的HTTP会话处理

## 🔒 安全考虑

1. **API密钥管理** - 使用环境变量存储敏感信息
2. **输入验证** - 所有用户输入都经过验证
3. **CORS配置** - 跨域请求安全控制
4. **文件上传** - 文件类型和大小限制

## 📝 开发指南

### 添加新功能
1. 在`RagService`中添加业务逻辑
2. 在`RagController`中添加API接口
3. 在前端界面添加对应功能
4. 运行测试确保功能正常

### 数据库变更
1. 创建新的Flyway迁移脚本
2. 测试迁移脚本
3. 部署到生产环境

## 🎯 最佳实践

1. **文档质量** - 上传高质量的文本文档
2. **问题描述** - 使用具体、明确的问题
3. **定期维护** - 清理不需要的文档
4. **监控使用** - 关注系统资源使用情况

---

🚀 **开始您的智能问答之旅！** 上传文档，提出问题，让AI为您快速找到答案。
