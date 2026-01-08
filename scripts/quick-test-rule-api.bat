@echo off
chcp 65001 >nul 2>&1
echo 快速测试规则引擎API
echo ==========================================
echo.

echo 测试URL: http://localhost:8083/api/v1/rules?page=0&size=1
echo.

powershell -Command "$ProgressPreference='SilentlyContinue'; try { $response = Invoke-RestMethod -Uri 'http://localhost:8083/api/v1/rules?page=0&size=1' -Method GET -TimeoutSec 5; Write-Host '[成功] 服务响应正常！' -ForegroundColor Green; Write-Host '响应内容:'; $response | ConvertTo-Json -Depth 3 } catch { Write-Host '[失败]' $_.Exception.Message -ForegroundColor Red; if ($_.Exception.Response) { Write-Host 'HTTP状态:' $_.Exception.Response.StatusCode } }"

echo.
pause


