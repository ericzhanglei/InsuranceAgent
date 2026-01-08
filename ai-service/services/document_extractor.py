"""
文档提取服务
使用配置的AI模型进行法规文档结构化提取
"""
import json
import httpx
from typing import Dict, List, Optional
import sys
from pathlib import Path

# 添加项目根目录到路径
sys.path.insert(0, str(Path(__file__).parent.parent))
from config import config


class DocumentExtractor:
    """文档提取器"""
    
    def __init__(self, model_name: Optional[str] = None):
        """
        初始化文档提取器
        
        Args:
            model_name: 模型名称，如果为None则使用默认模型
        """
        self.model_config = config.get_model_config(model_name)
        if self.model_config is None:
            raise ValueError(f"无法获取有效的模型配置: {model_name}")
        
        self.api_key = self.model_config.api_key
        self.api_url = self.model_config.api_url
        self.model = self.model_config.default_model
        self.temperature = self.model_config.temperature
        self.timeout = self.model_config.timeout
    
    async def extract_regulation_info(self, document_text: str) -> Dict:
        """
        提取法规基本信息
        """
        prompt = f"""
        请从以下法规文档中提取结构化信息，返回JSON格式：
        
        文档内容：
        {document_text[:5000]}  # 限制长度避免超出token限制
        
        请提取以下信息：
        1. 法规名称
        2. 法规类型（法律、行政法规、部门规章、监管规定）
        3. 发布机构
        4. 发布时间
        5. 生效时间
        6. 法规文号
        
        返回JSON格式，如果没有找到某项信息，使用null。
        """
        
        try:
            async with httpx.AsyncClient(timeout=self.timeout) as client:
                response = await client.post(
                    self.api_url,
                    headers={
                        "Authorization": f"Bearer {self.api_key}",
                        "Content-Type": "application/json"
                    },
                    json={
                        "model": self.model,
                        "messages": [
                            {"role": "user", "content": prompt}
                        ],
                        "temperature": self.temperature
                    }
                )
                
                if response.status_code == 200:
                    result = response.json()
                    content = result["choices"][0]["message"]["content"]
                    # 尝试解析JSON
                    try:
                        return json.loads(content)
                    except:
                        # 如果不是JSON，返回原始内容
                        return {"raw_content": content}
                else:
                    return {"error": f"API调用失败: {response.status_code}"}
        except Exception as e:
            return {"error": str(e)}
    
    async def extract_articles(self, document_text: str) -> List[Dict]:
        """
        提取法规条款
        """
        prompt = f"""
        请从以下法规文档中提取所有条款，返回JSON数组格式：
        
        文档内容：
        {document_text[:10000]}
        
        每个条款包含：
        1. article_number: 条款编号（如：第一百一十六条）
        2. article_title: 条款标题（如有）
        3. article_content: 条款完整内容
        4. article_type: 条款类型（禁止性条款、义务性条款、处罚性条款等）
        5. subject: 适用对象
        
        返回JSON数组格式。
        """
        
        try:
            async with httpx.AsyncClient(timeout=self.timeout * 2) as client:  # 提取条款需要更长时间
                response = await client.post(
                    self.api_url,
                    headers={
                        "Authorization": f"Bearer {self.api_key}",
                        "Content-Type": "application/json"
                    },
                    json={
                        "model": self.model,
                        "messages": [
                            {"role": "user", "content": prompt}
                        ],
                        "temperature": self.temperature
                    }
                )
                
                if response.status_code == 200:
                    result = response.json()
                    content = result["choices"][0]["message"]["content"]
                    try:
                        return json.loads(content)
                    except:
                        return [{"raw_content": content}]
                else:
                    return []
        except Exception as e:
            return [{"error": str(e)}]
    
    async def extract_violations(self, article_content: str) -> List[Dict]:
        """
        提取违规行为信息
        """
        prompt = f"""
        请从以下条款中提取违规行为信息，返回JSON数组格式：
        
        条款内容：
        {article_content}
        
        每个违规行为包含：
        1. item_number: 项号（如：（一））
        2. behavior: 违规行为描述
        3. violation_type: 违规类型
        4. severity: 严重程度（高风险、中风险、低风险）
        
        返回JSON数组格式。
        """
        
        try:
            async with httpx.AsyncClient(timeout=self.timeout) as client:
                response = await client.post(
                    self.api_url,
                    headers={
                        "Authorization": f"Bearer {self.api_key}",
                        "Content-Type": "application/json"
                    },
                    json={
                        "model": self.model,
                        "messages": [
                            {"role": "user", "content": prompt}
                        ],
                        "temperature": self.temperature
                    }
                )
                
                if response.status_code == 200:
                    result = response.json()
                    content = result["choices"][0]["message"]["content"]
                    try:
                        return json.loads(content)
                    except:
                        return []
                else:
                    return []
        except Exception as e:
            return []

