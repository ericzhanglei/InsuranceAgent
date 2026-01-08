# 保险公司风控合规系统 - 阶段一MVP

## 项目简介

基于2022-2024年保险公司罚款数据分析，构建智能合规审查系统，通过AI技术实现自动化合规检查，预防违规行为，降低合规风险。

## 技术栈

### 后端
- **Java 17+**
- **Spring Boot 3.2.0+**
- **Spring Cloud 2023.0.0+**
- **MySQL 8.0+**
- **MongoDB 7.0+**
- **Redis 7.0+**

### 前端
- **Vue.js 3.3+**
- **Element Plus 2.4+**
- **TypeScript 5.0+**

### AI服务
- **Python 3.10+**
- **FastAPI 0.104+**
- **DeepSeek API**（大语言模型）
- **DeepSeek OCR**（OCR识别）
- **BERT/RoBERTa**（NLP模型）

## 项目结构

```
insurance-compliance-system/
├── backend/                    # 后端服务
│   ├── regulation-service/     # 法规知识库服务
│   ├── parsing-service/        # 文档解析服务
│   ├── rule-engine-service/    # 规则引擎服务
│   ├── compliance-service/     # 合规检查服务
│   └── file-service/           # 文件服务
├── ai-service/                 # AI服务（Python）
├── frontend/                    # 前端项目
├── docs/                        # 文档
└── scripts/                     # 部署脚本
```

## 核心功能模块

### 1. 法规知识库建设
- 法规文档管理（上传、存储、版本管理）
- 法规文档结构化提取
- 法规检索（全文检索、按条款号检索）
- 法规更新管理

### 2. 文档解析引擎
- 多格式文档解析（PDF、Word、Excel、HTML）
- OCR识别（DeepSeek OCR）
- 文档结构化提取
- 文档质量检测

### 3. 合规规则引擎
- 规则库管理
- 规则匹配
- 规则验证
- 规则更新

### 4. 基础合规检查功能
- 产品条款合规性检查
- 费率合规性检查
- 文档合规性检查
- 检查报告生成

## 快速开始

### 环境要求
- JDK 17+
- Node.js 18+
- Python 3.10+
- MySQL 8.0+
- MongoDB 7.0+
- Redis 7.0+
- Maven 3.8+

### 启动步骤

1. **初始化数据库**
```bash
# 创建数据库和表结构
mysql -u root -p < scripts/init-database.sql

# 插入示例数据
mysql -u root -p < scripts/init-sample-data.sql
```

2. **配置AI服务**
```bash
cd ai-service

# 复制配置文件模板
cp config.yaml.example config.yaml

# 编辑配置文件，填入实际的API Key
# Windows: notepad config.yaml
# Linux/Mac: vim config.yaml
```

在 `config.yaml` 中配置：
- `models.deepseek.api_key`: DeepSeek API Key（必填）
- `default_model`: 默认使用的模型（默认：deepseek）
- 支持多模型配置（DeepSeek、OpenAI、通义千问等）

3. **启动后端服务**

**法规知识库服务（端口8081）**：
```bash
cd backend/regulation-service
mvn clean install
mvn spring-boot:run
```

**文档解析服务（端口8082）**：
```bash
cd backend/parsing-service
mvn clean install
mvn spring-boot:run
```

**规则引擎服务（端口8083）**：
```bash
cd backend/rule-engine-service
mvn clean install
mvn spring-boot:run
```

**合规检查服务（端口8084）**：
```bash
cd backend/compliance-service
mvn clean install
mvn spring-boot:run
```

4. **启动AI服务（端口8000）**
```bash
cd ai-service
pip install -r requirements.txt
python main.py
```

**注意**：确保已配置 `config.yaml` 文件中的API Key，否则服务无法正常工作

5. **启动前端（端口3002）**
```bash
cd frontend
npm install
npm run dev
```

6. **访问系统**
- 前端地址：http://localhost:3002
- API文档：http://localhost:8000/docs（AI服务）

## 文档

- [需求分析文档](./保险公司风控合规系统-阶段一MVP需求分析文档.md)
- [架构设计文档](./保险公司风控合规系统-阶段一MVP架构设计文档.md)
- [MVP功能清单](./docs/MVP功能清单.md)
- [API文档](./docs/API文档.md)
- [部署指南](./docs/部署指南.md)
- [开发指南](./docs/开发指南.md)

## 开发计划

- **第1-2个月**：需求分析、系统设计
- **第3-4个月**：核心功能开发
- **第5个月**：系统测试
- **第6个月**：上线部署、用户培训

## 许可证

内部项目，仅供公司内部使用。

