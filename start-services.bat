@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

:: ============================================================
::  File Management System - 微服务集群按序启动脚本 (Windows)
::  启动顺序: common → auth → user → file → share → admin → gateway
::  每个服务启动完成前，阻塞等待，禁止启动下一服务
:: ============================================================

set "PROJECT_ROOT=%~dp0"
set "LOG_DIR=%PROJECT_ROOT%logs"
set "SUCCESS_FLAG=0"
set "FAILED_SERVICE="

:: 创建日志目录
if not exist "%LOG_DIR%" mkdir "%LOG_DIR%"

:: 定义服务列表 (模块名:主类名:端口:显示名称)
set "SERVICES[0]=common:file-management-common:未分配:公共模块"
set "SERVICES[1]=auth-service:file-management-auth:8081:认证服务"
set "SERVICES[2]=user-service:file-management-user:8082:用户服务"
set "SERVICES[3]=file-service:file-management-file:8083:文件服务"
set "SERVICES[4]=share-service:file-management-share:8084:分享服务"
set "SERVICES[5]=admin-service:file-management-admin:8085:管理服务"
set "SERVICES[6]=gateway:file-management-gateway:8080:网关服务"

set "TOTAL=7"
set "CURRENT=0"

echo.
echo ╔══════════════════════════════════════════════════════════╗
echo ║      File Management System - 微服务集群启动脚本        ║
echo ╚══════════════════════════════════════════════════════════╝
echo.
echo [INFO] 启动顺序: common → auth-service → user-service → file-service → share-service → admin-service → gateway
echo [INFO] 项目根目录: %PROJECT_ROOT%
echo [INFO] 日志目录: %LOG_DIR%
echo.

:: ============================================================
:: 阶段 1: 编译所有模块
:: ============================================================
echo ┌──────────────────────────────────────────────────────────┐
echo │  [阶段 1/8] 编译所有模块 (mvn clean install -DskipTests) │
echo └──────────────────────────────────────────────────────────┘
echo.

echo [INFO] 正在编译所有模块，请稍候...
call mvn clean install -DskipTests -q > "%LOG_DIR%\build.log" 2>&1
if %ERRORLEVEL% neq 0 (
    echo [ERROR] 项目编译失败! 请检查日志: %LOG_DIR%\build.log
    goto :ERROR_EXIT
)
echo [SUCCESS] 项目编译成功!
echo.

:: ============================================================
:: 阶段 2~8: 按序启动各服务
:: ============================================================
for /l %%i in (0,1,6) do (
    set /a STAGE=%%i+2
    set "SVC_INFO=!SERVICES[%%i]!"
    
    for /f "tokens=1-4 delims=:" %%a in ("!SVC_INFO!") do (
        set "MODULE=%%a"
        set "ARTIFACT=%%b"
        set "PORT=%%c"
        set "DISPLAY_NAME=%%d"
    )
    
    echo ┌──────────────────────────────────────────────────────────┐
    echo │  [阶段 !STAGE!/8] 启动 !DISPLAY_NAME! ^(!MODULE!^)          │
    echo └──────────────────────────────────────────────────────────┘
    echo.
    
    :: common 模块不是可执行服务，只需编译通过
    if "!MODULE!"=="common" (
        echo [INFO] common 为公共模块，无需独立启动，已编译通过.
        echo [SUCCESS] !DISPLAY_NAME! - 就绪 ^(编译阶段已完成^)
        echo.
    ) else (
        echo [INFO] 正在启动 !DISPLAY_NAME! ...
        
        :: 启动服务并记录日志
        set "LOG_FILE=%LOG_DIR%\!MODULE!.log"
        echo [INFO] 日志文件: !LOG_FILE!
        
        :: 后台启动 Spring Boot 服务
        start "!DISPLAY_NAME!" /B cmd /c "cd /d "%PROJECT_ROOT%!MODULE!" && mvn spring-boot:run > "!LOG_FILE!" 2>&1"
        
        :: 等待服务启动完成（检查端口）
        call :WAIT_FOR_SERVICE "!PORT!" "!DISPLAY_NAME!"
        if !ERRORLEVEL! neq 0 (
            set "FAILED_SERVICE=!DISPLAY_NAME!"
            goto :SERVICE_FAILED
        )
        
        echo [SUCCESS] !DISPLAY_NAME! 启动成功! ^(端口: !PORT!^)
        echo.
    )
)

:: ============================================================
:: 全部启动成功
:: ============================================================
echo ╔══════════════════════════════════════════════════════════╗
echo ║              🎉 所有微服务启动完成!                     ║
echo ╚══════════════════════════════════════════════════════════╝
echo.
echo   启动的服务列表:
echo     • Gateway      - http://localhost:8080
echo     • Auth Service - http://localhost:8081
echo     • User Service - http://localhost:8082
echo     • File Service - http://localhost:8083
echo     • Share Service- http://localhost:8084
echo     • Admin Service- http://localhost:8085
echo.
echo   日志目录: %LOG_DIR%
echo.
pause
exit /b 0

:: ============================================================
:: 服务启动失败处理
:: ============================================================
:SERVICE_FAILED
echo.
echo ╔══════════════════════════════════════════════════════════╗
echo ║              ❌ 服务启动失败!                           ║
echo ╚══════════════════════════════════════════════════════════╝
echo.
echo [ERROR] 服务 "%FAILED_SERVICE%" 启动超时或失败!
echo [INFO]  请检查日志文件: %LOG_DIR%\%MODULE%.log
echo.
pause
exit /b 1

:: ============================================================
:: 编译失败处理
:: ============================================================
:ERROR_EXIT
echo.
echo ╔══════════════════════════════════════════════════════════╗
echo ║              ❌ 项目编译失败!                           ║
echo ╚══════════════════════════════════════════════════════════╝
echo.
echo [INFO] 请检查编译日志: %LOG_DIR%\build.log
echo.
pause
exit /b 1

:: ============================================================
:: 等待端口就绪的函数
:: ============================================================
:WAIT_FOR_SERVICE
set "PORT=%~1"
set "NAME=%~2"
set "MAX_RETRIES=60"
set "RETRY_COUNT=0"

echo [WAIT] 等待 %NAME% 启动 ^(端口: %PORT%^) ...

:CHECK_PORT
:: 检查端口是否在监听
netstat -ano | findstr ":%PORT% " | findstr "LISTENING" >nul 2>&1
if %ERRORLEVEL% equ 0 (
    echo [READY] 端口 %PORT% 已就绪!
    timeout /t 3 /nobreak >nul
    exit /b 0
)

set /a RETRY_COUNT+=1
if !RETRY_COUNT! geq %MAX_RETRIES% (
    echo [TIMEOUT] %NAME% 启动超时 ^(已等待 !MAX_RETRIES! 次^)
    exit /b 1
)

:: 每秒检查一次
timeout /t 1 /nobreak >nul
goto :CHECK_PORT
