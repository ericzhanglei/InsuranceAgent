#!/bin/bash

# 保险公司风控合规系统 - 停止脚本

echo "=========================================="
echo "停止所有服务..."
echo "=========================================="

# 读取PID文件并停止服务
if [ -f "logs/regulation-service.pid" ]; then
    PID=$(cat logs/regulation-service.pid)
    kill $PID 2>/dev/null && echo "✅ 法规知识库服务已停止（PID: $PID）" || echo "⚠️  法规知识库服务未运行"
    rm logs/regulation-service.pid
fi

if [ -f "logs/parsing-service.pid" ]; then
    PID=$(cat logs/parsing-service.pid)
    kill $PID 2>/dev/null && echo "✅ 文档解析服务已停止（PID: $PID）" || echo "⚠️  文档解析服务未运行"
    rm logs/parsing-service.pid
fi

if [ -f "logs/rule-engine-service.pid" ]; then
    PID=$(cat logs/rule-engine-service.pid)
    kill $PID 2>/dev/null && echo "✅ 规则引擎服务已停止（PID: $PID）" || echo "⚠️  规则引擎服务未运行"
    rm logs/rule-engine-service.pid
fi

if [ -f "logs/compliance-service.pid" ]; then
    PID=$(cat logs/compliance-service.pid)
    kill $PID 2>/dev/null && echo "✅ 合规检查服务已停止（PID: $PID）" || echo "⚠️  合规检查服务未运行"
    rm logs/compliance-service.pid
fi

if [ -f "logs/ai-service.pid" ]; then
    PID=$(cat logs/ai-service.pid)
    kill $PID 2>/dev/null && echo "✅ AI服务已停止（PID: $PID）" || echo "⚠️  AI服务未运行"
    rm logs/ai-service.pid
fi

if [ -f "logs/frontend.pid" ]; then
    PID=$(cat logs/frontend.pid)
    kill $PID 2>/dev/null && echo "✅ 前端服务已停止（PID: $PID）" || echo "⚠️  前端服务未运行"
    rm logs/frontend.pid
fi

echo ""
echo "=========================================="
echo "✅ 所有服务已停止"
echo "=========================================="


