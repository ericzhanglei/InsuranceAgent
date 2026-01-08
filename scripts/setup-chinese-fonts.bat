@echo off
chcp 65001 >nul 2>&1
echo ==========================================
echo 设置PDF报告中文字体
echo ==========================================
echo.

set FONTS_DIR=backend\compliance-service\src\main\resources\fonts

echo [1] 创建字体目录...
if not exist "%FONTS_DIR%" (
    mkdir "%FONTS_DIR%"
    echo [OK] 字体目录已创建: %FONTS_DIR%
) else (
    echo [OK] 字体目录已存在: %FONTS_DIR%
)

echo.
echo [2] 复制字体文件...

echo    - 复制黑体 (simhei.ttf)...
if exist "C:\Windows\Fonts\simhei.ttf" (
    copy /Y "C:\Windows\Fonts\simhei.ttf" "%FONTS_DIR%\" >nul 2>&1
    if %errorlevel% equ 0 (
        echo      [OK] 黑体复制成功
    ) else (
        echo      [ERROR] 黑体复制失败
    )
) else (
    echo      [WARN] 未找到黑体字体文件
)

echo    - 复制宋体 (simsun.ttc)...
if exist "C:\Windows\Fonts\simsun.ttc" (
    copy /Y "C:\Windows\Fonts\simsun.ttc" "%FONTS_DIR%\" >nul 2>&1
    if %errorlevel% equ 0 (
        echo      [OK] 宋体复制成功
    ) else (
        echo      [ERROR] 宋体复制失败
    )
) else (
    echo      [WARN] 未找到宋体字体文件
)

echo    - 复制微软雅黑 (msyh.ttc)...
if exist "C:\Windows\Fonts\msyh.ttc" (
    copy /Y "C:\Windows\Fonts\msyh.ttc" "%FONTS_DIR%\" >nul 2>&1
    if %errorlevel% equ 0 (
        echo      [OK] 微软雅黑复制成功
    ) else (
        echo      [ERROR] 微软雅黑复制失败
    )
) else (
    echo      [WARN] 未找到微软雅黑字体文件
)

echo.
echo [3] 检查复制的字体文件...
if exist "%FONTS_DIR%\simhei.ttf" (
    echo    [OK] simhei.ttf 存在
) else (
    echo    [WARN] simhei.ttf 不存在
)

if exist "%FONTS_DIR%\simsun.ttc" (
    echo    [OK] simsun.ttc 存在
) else (
    echo    [WARN] simsun.ttc 不存在
)

if exist "%FONTS_DIR%\msyh.ttc" (
    echo    [OK] msyh.ttc 存在
) else (
    echo    [WARN] msyh.ttc 不存在
)

echo.
echo ==========================================
echo 字体设置完成！
echo.
echo 注意：
echo 1. Windows系统字体通常有使用限制，生产环境建议使用开源字体
echo 2. 字体文件较大（5-20MB），会增加JAR包大小
echo 3. 如果字体文件不存在，PDF报告将使用英文显示
echo ==========================================
pause


