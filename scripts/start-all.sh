#!/bin/bash

# 保险公司风控合规系统 - 一键启动脚本

echo "=========================================="
echo "保险公司风控合规系统 - 启动脚本"
echo "=========================================="

# 检查Java环境
if ! command -v java &> /dev/null; then
    echo "❌ 未找到Java，请先安装JDK 17+"
    exit 1
fi

# 检查Node.js环境
if ! command -v node &> /dev/null; then
    echo "❌ 未找到Node.js，请先安装Node.js 18+"
    exit 1
fi

# 检查Python环境
if ! command -v python3 &> /dev/null; then
    echo "❌ 未找到Python，请先安装Python 3.10+"
    exit 1
fi

# 检查数据库连接
echo "检查数据库连接..."
mysql -u root -p -e "USE insurance_compliance;" 2>/dev/null
if [ $? -ne 0 ]; then
    echo "⚠️  数据库未初始化，请先执行：mysql -u root -p < scripts/init-database.sql"
fi

# 启动后端服务
echo ""
echo "启动后端服务..."
echo "----------------------------------------"

# 法规知识库服务
echo "启动法规知识库服务（端口8081）..."
cd backend/regulation-service
mvn spring-boot:run > ../../logs/regulation-service.log 2>&1 &
REGULATION_PID=$!
echo "法规知识库服务已启动，PID: $REGULATION_PID"
cd ../..

sleep 5

# 文档解析服务
echo "启动文档解析服务（端口8082）..."
cd backend/parsing-service
mvn spring-boot:run > ../../logs/parsing-service.log 2>&1 &
PARSING_PID=$!
echo "文档解析服务已启动，PID: $PARSING_PID"
cd ../..

sleep 5

# 规则引擎服务
echo "启动规则引擎服务（端口8083）..."
cd backend/rule-engine-service
mvn spring-boot:run > ../../logs/rule-engine-service.log 2>&1 &
RULE_PID=$!
echo "规则引擎服务已启动，PID: $RULE_PID"
cd ../..

sleep 5

# 合规检查服务
echo "启动合规检查服务（端口8084）..."
cd backend/compliance-service
mvn spring-boot:run > ../../logs/compliance-service.log 2>&1 &
COMPLIANCE_PID=$!
echo "合规检查服务已启动，PID: $COMPLIANCE_PID"
cd ../..

sleep 5

# 启动AI服务
echo ""
echo "启动AI服务（端口8000）..."
echo "----------------------------------------"
cd ai-service
if [ ! -d "venv" ]; then
    python3 -m venv venv
fi
source venv/bin/activate
pip install -r requirements.txt > ../logs/ai-service-install.log 2>&1
python main.py > ../logs/ai-service.log 2>&1 &
AI_PID=$!
echo "AI服务已启动，PID: $AI_PID"
deactivate
cd ..

sleep 5

# 启动前端
echo ""
echo "启动前端服务（端口3000）..."
echo "----------------------------------------"
cd frontend
if [ ! -d "node_modules" ]; then
    npm install > ../logs/frontend-install.log 2>&1
fi
npm run dev > ../logs/frontend.log 2>&1 &
FRONTEND_PID=$!
echo "前端服务已启动，PID: $FRONTEND_PID"
cd ..

# 保存PID到文件
echo "$REGULATION_PID" > logs/regulation-service.pid
echo "$PARSING_PID" > logs/parsing-service.pid
echo "$RULE_PID" > logs/rule-engine-service.pid
echo "$COMPLIANCE_PID" > logs/compliance-service.pid
echo "$AI_PID" > logs/ai-service.pid
echo "$FRONTEND_PID" > logs/frontend.pid

echo ""
echo "=========================================="
echo "✅ 所有服务已启动！"
echo "=========================================="
echo ""
echo "服务地址："
echo "  前端：http://localhost:3000"
echo "  法规知识库服务：http://localhost:8081"
echo "  文档解析服务：http://localhost:8082"
echo "  规则引擎服务：http://localhost:8083"
echo "  合规检查服务：http://localhost:8084"
echo "  AI服务：http://localhost:8000"
echo ""
echo "日志文件位置：logs/ 目录"
echo ""
echo "停止所有服务：./scripts/stop-all.sh"
echo "=========================================="


