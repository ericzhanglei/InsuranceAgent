"""
配置管理模块
支持从配置文件读取多模型配置
"""
import yaml
import os
from typing import Dict, Optional
from pathlib import Path


class ModelConfig:
    """模型配置类"""
    def __init__(self, config: Dict):
        self.name = config.get("name", "")
        self.provider = config.get("provider", "")
        self.api_key = config.get("api_key", "")
        self.api_url = config.get("api_url", "")
        self.default_model = config.get("default_model", "")
        self.temperature = config.get("temperature", 0.3)
        self.max_tokens = config.get("max_tokens", 4096)
        self.timeout = config.get("timeout", 30)
        self.enabled = config.get("enabled", False)
    
    def is_valid(self) -> bool:
        """检查配置是否有效"""
        return (
            self.enabled and
            self.api_key and
            self.api_key != f"your_{self.provider}_api_key_here" and
            self.api_url and
            self.default_model
        )


class Config:
    """配置管理类"""
    _instance = None
    _config = None
    
    def __new__(cls):
        if cls._instance is None:
            cls._instance = super(Config, cls).__new__(cls)
            cls._instance._load_config()
        return cls._instance
    
    def _load_config(self):
        """加载配置文件"""
        config_path = Path(__file__).parent / "config.yaml"
        
        # 如果配置文件不存在，使用默认配置
        if not config_path.exists():
            print(f"警告: 配置文件 {config_path} 不存在，使用默认配置")
            self._config = self._get_default_config()
            return
        
        try:
            with open(config_path, 'r', encoding='utf-8') as f:
                self._config = yaml.safe_load(f)
        except Exception as e:
            print(f"加载配置文件失败: {e}，使用默认配置")
            self._config = self._get_default_config()
    
    def _get_default_config(self) -> Dict:
        """获取默认配置"""
        return {
            "default_model": "deepseek",
            "models": {
                "deepseek": {
                    "name": "DeepSeek",
                    "provider": "deepseek",
                    "api_key": os.getenv("DEEPSEEK_API_KEY", ""),
                    "api_url": "https://api.deepseek.com/v1/chat/completions",
                    "default_model": "deepseek-chat",
                    "temperature": 0.3,
                    "max_tokens": 4096,
                    "timeout": 30,
                    "enabled": True
                }
            }
        }
    
    def get_model_config(self, model_name: Optional[str] = None) -> Optional[ModelConfig]:
        """
        获取模型配置
        
        Args:
            model_name: 模型名称，如果为None则使用默认模型
        
        Returns:
            ModelConfig对象，如果模型不存在或未启用则返回None
        """
        if model_name is None:
            model_name = self._config.get("default_model", "deepseek")
        
        models = self._config.get("models", {})
        if model_name not in models:
            print(f"警告: 模型 {model_name} 不存在")
            return None
        
        model_config = ModelConfig(models[model_name])
        if not model_config.is_valid():
            print(f"警告: 模型 {model_name} 配置无效或未启用")
            return None
        
        return model_config
    
    def get_all_enabled_models(self) -> Dict[str, ModelConfig]:
        """获取所有启用的模型"""
        enabled_models = {}
        models = self._config.get("models", {})
        
        for model_name, model_config in models.items():
            config = ModelConfig(model_config)
            if config.is_valid():
                enabled_models[model_name] = config
        
        return enabled_models
    
    def get_ocr_config(self) -> Dict:
        """获取OCR配置"""
        return self._config.get("ocr", {})
    
    def get_service_config(self) -> Dict:
        """获取服务配置"""
        return self._config.get("service", {
            "port": 8000,
            "host": "0.0.0.0",
            "log_level": "INFO"
        })


# 全局配置实例
config = Config()


