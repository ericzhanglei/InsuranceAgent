# AI服务配置说明

## 配置文件

AI服务使用 `config.yaml` 文件进行配置，支持多模型切换。

## 快速配置

1. **复制配置文件模板**
```bash
cp config.yaml.example config.yaml
```

2. **编辑配置文件**
```bash
# Windows
notepad config.yaml

# Linux/Mac
vim config.yaml
# 或
nano config.yaml
```

3. **填入API Key**
在 `config.yaml` 中找到对应模型的 `api_key` 字段，填入实际的API Key：

```yaml
models:
  deepseek:
    api_key: "sk-your-actual-api-key-here"  # 替换为实际Key
    enabled: true
```

## 配置结构

### 默认模型
```yaml
default_model: "deepseek"  # 可选: deepseek, openai, qwen
```

### 模型配置
每个模型包含以下配置项：

- `name`: 模型显示名称
- `provider`: 模型提供商
- `api_key`: API密钥（必填）
- `api_url`: API地址
- `default_model`: 该提供商使用的模型名称
- `temperature`: 温度参数（0-1）
- `max_tokens`: 最大token数
- `timeout`: 请求超时时间（秒）
- `enabled`: 是否启用（true/false）

### 示例配置

#### DeepSeek配置
```yaml
deepseek:
  name: "DeepSeek"
  provider: "deepseek"
  api_key: "sk-xxxxxxxxxxxxx"
  api_url: "https://api.deepseek.com/v1/chat/completions"
  default_model: "deepseek-chat"
  temperature: 0.3
  max_tokens: 4096
  timeout: 30
  enabled: true
```

```

## 切换模型

要切换使用的模型，有两种方式：

1. **修改默认模型**：在 `config.yaml` 中修改 `default_model` 字段
2. **代码中指定**：在创建服务实例时传入模型名称（未来功能）

## 安全提示

⚠️ **重要**：
- `config.yaml` 文件包含敏感信息，已添加到 `.gitignore`
- 不要将包含真实API Key的配置文件提交到版本控制
- 生产环境建议使用环境变量或密钥管理服务

## 故障排查

### 服务启动失败
- 检查 `config.yaml` 文件是否存在
- 检查API Key是否正确配置
- 检查模型是否已启用（`enabled: true`）

### API调用失败
- 检查API Key是否有效
- 检查网络连接
- 查看服务日志获取详细错误信息

## 环境变量支持（向后兼容）

如果 `config.yaml` 不存在，系统会尝试从环境变量读取：
```bash
export DEEPSEEK_API_KEY=your_api_key
```

但建议使用配置文件方式，更便于管理和切换模型。


