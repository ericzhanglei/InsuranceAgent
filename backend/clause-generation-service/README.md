# 产品条款自动生成服务

## 服务概述

产品条款自动生成服务（clause-generation-service）是一个基于Spring Boot的微服务，用于自动生成保险产品条款。支持分红险、万能险、投连险三种产品类型。

## 功能特性

### 第一阶段功能（已完成）

1. **数据层建设**
   - ✅ 条款模板数据库表
   - ✅ 历史条款库数据库表
   - ✅ 参数配置数据库表
   - ✅ 生成的条款数据库表

2. **模板库建设**
   - ✅ 分红险条款模板
   - ✅ 分红险利益演示模板（两档）
   - ✅ 分红险风险提示模板

3. **参数化输入功能**
   - ✅ 手动输入分红险产品参数
   - ✅ 参数验证（必填项、格式、逻辑一致性）
   - ✅ 参数保存和加载功能

4. **LLM生成引擎**
   - ✅ 集成DeepSeek API
   - ✅ 系统Prompt和用户Prompt模板
   - ✅ 条款结构生成功能
   - ✅ 条款内容生成功能
   - ✅ 参数化内容填充
   - ✅ 利益演示表自动生成
   - ✅ 风险提示自动生成

5. **基础合规检查**
   - ✅ 集成现有合规检查服务
   - ✅ 分红险利益演示合规性检查（两档检查）
   - ✅ 风险提示完整性检查

6. **前端界面开发**
   - ✅ 条款生成页面布局
   - ✅ 参数输入表单
   - ✅ 条款预览功能
   - ✅ 生成进度提示

### 第二阶段功能（已完成）

1. **投连险功能开发**
   - ✅ 投连险条款模板
   - ✅ 投连险利益演示模板（三档：乐观、中性、悲观，包含负收益）
   - ✅ 投连险参数输入功能
   - ✅ 投连险条款生成功能
   - ✅ 投连险风险告知问卷生成

2. **万能险功能开发**
   - ✅ 万能险条款模板
   - ✅ 万能险利益演示模板（两档）
   - ✅ 万能险参数输入功能
   - ✅ 万能险条款生成功能
   - ✅ 万能险风险告知问卷生成

3. **产品数据集成**
   - ✅ 从产品数据服务获取产品信息功能
   - ✅ 从分红险产品页面选择产品并自动填充参数
   - ✅ 从投连险产品页面选择产品并自动填充参数
   - ✅ 从万能险产品页面选择产品并自动填充参数
   - ✅ 参数一致性验证
   - ✅ 参数编辑和对比功能

4. **合规检查完善**
   - ✅ 投连险利益演示合规性检查（三档检查，包含负收益验证）
   - ✅ 万能险利益演示合规性检查（两档检查）
   - ✅ 风险告知问卷完整性检查
   - ✅ 信息披露合规性检查

5. **文档导出功能**
   - ✅ Word格式导出（.docx）
   - ✅ PDF格式导出
   - ✅ 自动生成目录功能
   - ✅ 自动生成页码功能
   - ✅ 页眉页脚功能
   - ✅ 公司LOGO插入功能

6. **知识库优化**
   - ✅ 历史条款库查询和检索功能
   - ✅ 监管法规库查询功能
   - ✅ 条款相似度匹配功能
   - ✅ LLM Prompt优化

## 技术栈

- **后端框架**: Spring Boot 3.2.0
- **数据库**: MySQL 8.0
- **ORM**: Spring Data JPA
- **文档生成**: Apache POI (Word), Apache PDFBox (PDF)
- **LLM集成**: DeepSeek API (支持豆包、千问等)
- **前端框架**: Vue 3 + Element Plus
- **服务通信**: Spring Cloud OpenFeign

## 数据库初始化

执行以下SQL脚本创建数据库表：

```bash
mysql -u root -p insurance_compliance < scripts/init-clause-generation-tables.sql
```

## 配置说明

### application.yml 配置

```yaml
server:
  port: 8086

llm:
  deepseek:
    api-url: https://api.deepseek.com/v1/chat/completions
    api-key: ${DEEPSEEK_API_KEY:your-api-key-here}
    model: deepseek-chat
    timeout: 300000

product-data:
  service-url: http://localhost:8085/api/v1/product-data

compliance:
  service-url: http://localhost:8084/api/v1/compliance
```

### 环境变量

- `DEEPSEEK_API_KEY`: DeepSeek API密钥（必需）
- `DOUBAO_API_KEY`: 豆包API密钥（可选）
- `QIANWEN_API_KEY`: 千问API密钥（可选）

## 启动服务

```bash
cd backend/clause-generation-service
mvn spring-boot:run
```

服务将在 `http://localhost:8086` 启动。

## API接口

### 条款生成

- `POST /api/v1/clause-generation/generate/from-product` - 从现有产品生成条款
- `POST /api/v1/clause-generation/generate/manual` - 手动输入生成条款
- `GET /api/v1/clause-generation/clauses/{clauseId}` - 获取生成的条款
- `GET /api/v1/clause-generation/clauses?productType={type}` - 查询生成的条款列表

### 文档导出

- `GET /api/v1/clause-generation/clauses/{clauseId}/export/word` - 导出Word格式
- `GET /api/v1/clause-generation/clauses/{clauseId}/export/pdf` - 导出PDF格式

### 模板管理

- `GET /api/v1/templates` - 获取模板列表
- `POST /api/v1/templates` - 创建模板
- `PUT /api/v1/templates/{id}` - 更新模板
- `DELETE /api/v1/templates/{id}` - 删除模板

### 历史条款

- `GET /api/v1/historical-clauses` - 查询历史条款
- `GET /api/v1/historical-clauses/{id}` - 获取历史条款详情

## 前端使用

### 从产品页面生成条款

1. 进入产品数据页面（分红险/万能险/投连险）
2. 在产品列表中找到目标产品
3. 点击"生成条款"按钮
4. 系统自动跳转到条款生成页面，并填充产品参数
5. 可以修改参数后点击"生成条款"

### 手动输入生成条款

1. 进入"产品条款自动生成"页面
2. 选择"手动输入"模式
3. 填写产品基本信息和参数
4. 点击"生成条款"
5. 等待生成完成后，可以预览、导出Word或PDF

## 开发计划

### 第三阶段（待开发）

- 版本管理功能
- 审核流程
- 系统优化

## 注意事项

1. **LLM API密钥**: 必须配置有效的DeepSeek API密钥才能生成条款
2. **服务依赖**: 需要确保产品数据服务（8085）和合规检查服务（8084）正常运行
3. **数据库**: 确保MySQL数据库已创建并执行了初始化脚本
4. **中文字体**: PDF导出需要中文字体支持，字体文件位于 `src/main/resources/fonts/`

## 故障排查

1. **生成失败**: 检查LLM API密钥是否正确配置
2. **导出失败**: 检查字体文件是否存在
3. **服务调用失败**: 检查相关服务是否正常运行

## 联系方式

如有问题，请联系开发团队。

