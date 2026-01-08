@echo off
chcp 65001 >nul 2>&1
echo ==========================================
echo 测试规则引擎API响应
echo ==========================================
echo.

echo [测试1] 简单GET请求（带超时）...
powershell -Command "$ErrorActionPreference='Stop'; try { $response = Invoke-WebRequest -Uri 'http://localhost:8083/api/v1/rules?page=0&size=1' -Method GET -TimeoutSec 5 -UseBasicParsing; Write-Host '[OK] 状态码:' $response.StatusCode; Write-Host '[OK] 响应长度:' $response.Content.Length 'bytes' } catch { Write-Host '[ERROR]' $_.Exception.Message }"

echo.
echo [测试2] 检查服务健康（根路径）...
powershell -Command "$ErrorActionPreference='Stop'; try { $response = Invoke-WebRequest -Uri 'http://localhost:8083/api/v1/rules' -Method GET -TimeoutSec 3 -UseBasicParsing; Write-Host '[OK] 服务响应正常' } catch { Write-Host '[WARN] 根路径可能不存在，这是正常的' }"

echo.
echo [测试3] 检查服务是否接受连接...
powershell -Command "$ErrorActionPreference='Stop'; try { $tcpClient = New-Object System.Net.Sockets.TcpClient; $tcpClient.Connect('localhost', 8083); $tcpClient.Close(); Write-Host '[OK] 端口8083可以连接' } catch { Write-Host '[ERROR] 无法连接到端口8083:' $_.Exception.Message }"

echo.
echo ==========================================
echo 如果所有测试都失败，请检查：
echo 1. 规则引擎服务是否正在运行
echo 2. 服务日志中是否有错误
echo 3. 防火墙是否阻止了连接
echo ==========================================
pause


