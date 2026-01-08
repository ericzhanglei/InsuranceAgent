@echo off
echo 测试合规检查服务API接口...
echo.

echo 1. 测试分页接口: GET /api/v1/compliance/tasks?page=0&size=10
curl -X GET "http://localhost:8084/api/v1/compliance/tasks?page=0&size=10" -H "Accept: application/json"
echo.
echo.

echo 2. 测试/all接口: GET /api/v1/compliance/tasks/all
curl -X GET "http://localhost:8084/api/v1/compliance/tasks/all" -H "Accept: application/json"
echo.
echo.

echo 测试完成！
pause


