# 保险公司风控合规系统 - API文档

## 基础信息

- **API基础路径**：`/api/v1`
- **数据格式**：JSON
- **字符编码**：UTF-8

## 1. 法规知识库服务 API

### 1.1 法规文档管理

#### 创建法规文档
```
POST /regulations/documents
Content-Type: application/json

{
  "regulationName": "中华人民共和国保险法",
  "regulationType": "法律",
  "publishOrg": "全国人民代表大会常务委员会",
  "publishDate": "2015-04-24",
  "effectiveDate": "2016-10-01",
  "regulationNo": "主席令第XX号",
  "version": "2015版"
}
```

#### 查询法规文档列表
```
GET /regulations/documents?page=0&size=20
```

#### 搜索法规文档
```
GET /regulations/documents/search?keyword=保险法&page=0&size=20
```

#### 根据ID查询法规文档
```
GET /regulations/documents/{id}
```

### 1.2 法规条款管理

#### 创建法规条款
```
POST /regulations/articles
Content-Type: application/json

{
  "regulationId": 1,
  "articleNumber": "第一百一十六条",
  "articleContent": "保险公司及其工作人员在保险业务活动中不得有下列行为：...",
  "articleType": "禁止性条款",
  "subject": "保险公司及其工作人员"
}
```

#### 根据法规ID查询所有条款
```
GET /regulations/articles/regulation/{regulationId}
```

#### 根据条款编号查询
```
GET /regulations/articles/number/{articleNumber}
```

#### 全文搜索条款
```
GET /regulations/articles/search?keyword=欺骗&page=0&size=20
```

## 2. 文档解析服务 API

### 2.1 文档解析

#### 上传文档并创建解析任务
```
POST /parsing/documents/parse
Content-Type: multipart/form-data

file: [文件]
parseType: full
```

响应：
```json
{
  "taskId": "uuid",
  "status": "processing",
  "message": "文档解析任务已创建"
}
```

#### 查询解析结果
```
GET /parsing/documents/{taskId}
```

响应：
```json
{
  "taskId": "uuid",
  "status": "SUCCESS",
  "parsedContent": "解析后的文本内容",
  "qualityScore": 90.0
}
```

#### 查询解析任务列表
```
GET /parsing/documents?page=0&size=20
```

## 3. 规则引擎服务 API

### 3.1 规则管理

#### 创建规则
```
POST /rules
Content-Type: application/json

{
  "ruleCode": "RULE_001",
  "ruleName": "条款费率备案检查",
  "ruleCategory": "条款费率规则",
  "ruleType": "义务性",
  "ruleContent": "保险条款和保险费率应当依法报保险监督管理机构批准或者备案",
  "ruleExpression": "contains(\"备案\") OR contains(\"批准\")",
  "priority": 10,
  "status": "ACTIVE"
}
```

#### 查询规则列表
```
GET /rules?page=0&size=20
```

#### 根据分类查询规则
```
GET /rules/category/{category}
```

#### 规则匹配
```
POST /rules/match
Content-Type: application/json

{
  "content": "产品条款内容...",
  "ruleCategories": ["条款费率规则"]
}
```

## 4. 合规检查服务 API

### 4.1 合规检查

#### 创建检查任务
```
POST /compliance/tasks
Content-Type: application/json

{
  "taskType": "PRODUCT_CLAUSE",
  "targetType": "PRODUCT",
  "targetContent": "{\"productName\":\"稳健分红型保险A\",\"fileName\":\"clause.docx\"}"
}
```

响应：
```json
{
  "taskId": "uuid",
  "status": "PENDING"
}
```

#### 查询检查结果
```
GET /compliance/tasks/{taskId}
```

响应：
```json
{
  "taskId": "uuid",
  "status": "SUCCESS",
  "complianceScore": 85.5,
  "riskLevel": "中风险"
}
```

## 5. AI服务 API

### 5.1 文档提取

#### 法规文档结构化提取
```
POST /api/v1/ai/extract
Content-Type: application/json

{
  "document_id": "doc_001",
  "extract_type": "full",
  "document_text": "法规文档文本内容..."
}
```

### 5.2 合规性分析

#### 合规性分析
```
POST /api/v1/ai/analyze
Content-Type: application/json

{
  "content": "产品条款内容...",
  "analysis_type": "compliance"
}
```

### 5.3 OCR识别

#### OCR识别
```
POST /api/v1/ai/ocr
Content-Type: multipart/form-data

file: [图片文件]
```

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

## 响应格式

### 成功响应
```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

### 错误响应
```json
{
  "code": 400,
  "message": "错误信息",
  "data": null
}
```


