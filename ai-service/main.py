"""
保险公司风控合规系统 - AI服务
提供法规文档提取、合规性分析等AI功能
"""
from fastapi import FastAPI, File, UploadFile, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from typing import List, Optional
import uvicorn
from services.document_extractor import DocumentExtractor
from services.compliance_analyzer import ComplianceAnalyzer
from config import config, ModelConfig
from typing import Dict, List, Optional

app = FastAPI(
    title="保险公司风控合规系统 - AI服务",
    description="提供法规文档提取、合规性分析等AI功能",
    version="1.0.0"
)

# CORS配置
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 初始化服务（使用默认模型）
try:
    document_extractor = DocumentExtractor()
    compliance_analyzer = ComplianceAnalyzer()
    print(f"AI服务初始化成功，使用模型: {config.get_model_config().name}")
except Exception as e:
    print(f"AI服务初始化失败: {e}")
    print("请检查 config.yaml 配置文件中的API Key配置")
    document_extractor = None
    compliance_analyzer = None


class ExtractRequest(BaseModel):
    """文档提取请求"""
    document_id: str
    extract_type: str = "full"  # full, article, penalty
    document_text: Optional[str] = None


class ExtractResponse(BaseModel):
    """文档提取响应"""
    task_id: str
    status: str
    message: str
    result: Optional[dict] = None


class AnalyzeRequest(BaseModel):
    """合规性分析请求"""
    content: str
    analysis_type: str = "compliance"  # compliance, risk, violation


class AnalyzeResponse(BaseModel):
    """合规性分析响应"""
    analysis_id: str
    compliance_score: float
    risk_level: str
    risk_points: List[dict]
    suggestions: List[str]


@app.get("/")
async def root():
    """健康检查"""
    current_model = config.get_model_config()
    return {
        "status": "ok",
        "service": "AI Service",
        "current_model": current_model.name if current_model else "未配置",
        "version": "1.0.0"
    }


@app.get("/api/v1/ai/models")
async def list_models():
    """
    获取所有可用的模型列表
    """
    enabled_models = config.get_all_enabled_models()
    current_model_name = config._config.get("default_model", "deepseek")
    
    models_list = []
    for model_name, model_config in enabled_models.items():
        models_list.append({
            "name": model_name,
            "display_name": model_config.name,
            "provider": model_config.provider,
            "default_model": model_config.default_model,
            "is_default": model_name == current_model_name,
            "enabled": model_config.enabled
        })
    
    return {
        "status": "success",
        "default_model": current_model_name,
        "models": models_list,
        "total": len(models_list)
    }


@app.get("/api/v1/ai/models/{model_name}")
async def get_model_info(model_name: str):
    """
    获取指定模型的详细信息
    """
    model_config = config.get_model_config(model_name)
    
    if model_config is None:
        raise HTTPException(status_code=404, detail=f"模型 {model_name} 不存在或未启用")
    
    return {
        "status": "success",
        "model": {
            "name": model_name,
            "display_name": model_config.name,
            "provider": model_config.provider,
            "api_url": model_config.api_url,
            "default_model": model_config.default_model,
            "temperature": model_config.temperature,
            "max_tokens": model_config.max_tokens,
            "timeout": model_config.timeout,
            "enabled": model_config.enabled,
            "api_key_configured": bool(model_config.api_key and model_config.api_key != f"your_{model_config.provider}_api_key_here")
        }
    }


@app.get("/api/v1/ai/models/{model_name}/validate")
async def validate_model(model_name: str):
    """
    验证模型配置是否有效
    """
    import httpx
    
    model_config = config.get_model_config(model_name)
    
    if model_config is None:
        return {
            "valid": False,
            "error": f"模型 {model_name} 不存在或未启用"
        }
    
    # 检查配置完整性
    if not model_config.api_key:
        return {
            "valid": False,
            "error": "API Key 未配置"
        }
    
    if model_config.api_key == f"your_{model_config.provider}_api_key_here":
        return {
            "valid": False,
            "error": "API Key 未更新（仍为默认值）"
        }
    
    # 尝试发送测试请求
    try:
        async with httpx.AsyncClient(timeout=10.0) as client:
            # 发送一个简单的测试请求
            test_prompt = "测试"
            response = await client.post(
                model_config.api_url,
                headers={
                    "Authorization": f"Bearer {model_config.api_key}",
                    "Content-Type": "application/json"
                },
                json={
                    "model": model_config.default_model,
                    "messages": [
                        {"role": "user", "content": test_prompt}
                    ],
                    "max_tokens": 10
                }
            )
            
            if response.status_code == 200:
                return {
                    "valid": True,
                    "message": "模型配置有效，API连接正常"
                }
            elif response.status_code == 401:
                return {
                    "valid": False,
                    "error": "API Key 无效或已过期"
                }
            else:
                return {
                    "valid": False,
                    "error": f"API请求失败: {response.status_code} - {response.text[:200]}"
                }
    except httpx.TimeoutException:
        return {
            "valid": False,
            "error": "API请求超时，请检查网络连接"
        }
    except Exception as e:
        return {
            "valid": False,
            "error": f"API请求异常: {str(e)}"
        }


@app.post("/api/v1/ai/models/{model_name}/test")
async def test_model(model_name: str):
    """
    测试模型连接（更详细的测试）
    """
    import httpx
    
    model_config = config.get_model_config(model_name)
    
    if model_config is None:
        return {
            "success": False,
            "error": f"模型 {model_name} 不存在或未启用"
        }
    
    try:
        async with httpx.AsyncClient(timeout=model_config.timeout) as client:
            # 发送一个简单的测试请求
            test_prompt = "请回复'OK'"
            response = await client.post(
                model_config.api_url,
                headers={
                    "Authorization": f"Bearer {model_config.api_key}",
                    "Content-Type": "application/json"
                },
                json={
                    "model": model_config.default_model,
                    "messages": [
                        {"role": "user", "content": test_prompt}
                    ],
                    "temperature": model_config.temperature,
                    "max_tokens": 50
                }
            )
            
            if response.status_code == 200:
                result = response.json()
                content = result.get("choices", [{}])[0].get("message", {}).get("content", "")
                return {
                    "success": True,
                    "message": "模型连接测试成功",
                    "response_preview": content[:100] if content else "无响应内容"
                }
            else:
                return {
                    "success": False,
                    "error": f"API返回错误: {response.status_code}",
                    "response": response.text[:500]
                }
    except Exception as e:
        return {
            "success": False,
            "error": f"连接测试失败: {str(e)}"
        }


@app.get("/api/v1/ai/config")
async def get_config():
    """
    获取当前配置信息（不包含敏感信息）
    """
    current_model = config.get_model_config()
    service_config = config.get_service_config()
    
    return {
        "status": "success",
        "default_model": config._config.get("default_model", "deepseek"),
        "current_model": {
            "name": current_model.name if current_model else None,
            "provider": current_model.provider if current_model else None,
            "enabled": current_model.enabled if current_model else False
        },
        "service": service_config,
        "available_models": list(config.get_all_enabled_models().keys())
    }


@app.post("/api/v1/ai/extract", response_model=ExtractResponse)
async def extract_document(request: ExtractRequest):
    """
    法规文档结构化提取
    """
    try:
        if document_extractor is None:
            raise HTTPException(status_code=503, detail="AI服务未初始化，请检查配置")
        
        if not request.document_text:
            return ExtractResponse(
                task_id=f"task_{request.document_id}",
                status="failed",
                message="文档内容为空"
            )
        
        # 提取法规基本信息
        regulation_info = await document_extractor.extract_regulation_info(request.document_text)
        
        # 提取条款信息
        articles = await document_extractor.extract_articles(request.document_text)
        
        result = {
            "regulation_info": regulation_info,
            "articles": articles
        }
        
        return ExtractResponse(
            task_id=f"task_{request.document_id}",
            status="success",
            message="文档提取完成",
            result=result
        )
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.post("/api/v1/ai/analyze", response_model=AnalyzeResponse)
async def analyze_compliance(request: AnalyzeRequest):
    """
    合规性分析
    """
    try:
        if compliance_analyzer is None:
            raise HTTPException(status_code=503, detail="AI服务未初始化，请检查配置")
        
        analysis_result = await compliance_analyzer.analyze_compliance(
            request.content,
            request.analysis_type
        )
        
        if "error" in analysis_result:
            raise HTTPException(status_code=500, detail=analysis_result["error"])
        
        return AnalyzeResponse(
            analysis_id=f"analysis_{hash(request.content)}",
            compliance_score=analysis_result.get("compliance_score", 85.0),
            risk_level=analysis_result.get("risk_level", "中风险"),
            risk_points=analysis_result.get("risk_points", []),
            suggestions=analysis_result.get("suggestions", [])
        )
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.post("/api/v1/ai/ocr")
async def ocr_recognize(file: UploadFile = File(...)):
    """
    OCR识别（使用DeepSeek OCR）
    注意：这里需要集成DeepSeek OCR API
    """
    try:
        # TODO: 集成DeepSeek OCR API
        # 目前返回模拟数据
        file_content = await file.read()
        
        return {
            "status": "success",
            "text": "OCR识别结果文本（需要集成DeepSeek OCR API）",
            "confidence": 0.95,
            "file_size": len(file_content)
        }
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


if __name__ == "__main__":
    service_config = config.get_service_config()
    uvicorn.run(
        app, 
        host=service_config.get("host", "0.0.0.0"), 
        port=service_config.get("port", 8000)
    )

