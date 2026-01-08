"""
合规性分析服务
使用配置的AI模型进行合规性深度分析
"""
import json
import httpx
from typing import Dict, List, Optional
import sys
from pathlib import Path

# 添加项目根目录到路径
sys.path.insert(0, str(Path(__file__).parent.parent))
from config import config


class ComplianceAnalyzer:
    """合规性分析器"""
    
    def __init__(self, model_name: Optional[str] = None):
        """
        初始化合规性分析器
        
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
    
    async def analyze_compliance(self, content: str, analysis_type: str = "compliance") -> Dict:
        """
        合规性分析
        """
        if analysis_type == "compliance":
            prompt = f"""
            请分析以下内容的合规性，返回JSON格式：
            
            内容：
            {content}
            
            请分析：
            1. compliance_score: 合规性评分（0-100）
            2. risk_level: 风险等级（高风险、中风险、低风险）
            3. risk_points: 风险点列表，每个风险点包含：
               - type: 风险类型
               - description: 风险描述
               - severity: 严重程度
            4. suggestions: 改进建议列表
            
            返回JSON格式。
            """
        elif analysis_type == "risk":
            prompt = f"""
            请识别以下内容的风险点，返回JSON格式：
            
            内容：
            {content}
            
            请识别：
            1. risk_points: 风险点列表
            2. overall_risk_level: 整体风险等级
            
            返回JSON格式。
            """
        else:
            prompt = f"""
            请分析以下内容的违规情况，返回JSON格式：
            
            内容：
            {content}
            
            请分析：
            1. violations: 违规行为列表
            2. violation_count: 违规数量
            3. severity: 严重程度
            
            返回JSON格式。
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
                    content_text = result["choices"][0]["message"]["content"]
                    try:
                        return json.loads(content_text)
                    except:
                        # 如果不是JSON，构造默认返回
                        return {
                            "compliance_score": 85.0,
                            "risk_level": "中风险",
                            "risk_points": [],
                            "suggestions": ["请人工审核"]
                        }
                else:
                    return {
                        "error": f"API调用失败: {response.status_code}",
                        "compliance_score": 0.0,
                        "risk_level": "未知",
                        "risk_points": [],
                        "suggestions": []
                    }
        except Exception as e:
            return {
                "error": str(e),
                "compliance_score": 0.0,
                "risk_level": "未知",
                "risk_points": [],
                "suggestions": []
            }

