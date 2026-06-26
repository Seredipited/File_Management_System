@echo off
chcp 65001 >nul

:: ============================================================
::  File Management System - 微服务集群停止脚本 (Windows)
:: ============================================================

echo.
echo ╔══════════════════════════════════════════════════════════╗
echo ║      File Management System - 微服务集群停止脚本        ║
echo ╚══════════════════════════════════════════════════════════╝
echo.

set "PORTS=8080 8081 8082 8083 8084 8085"
set "STOPPED=0"

for %%p in (%PORTS%) do (
    echo [INFO] 正在检查端口 %%p ...
    for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":%%p " ^| findstr "LISTENING"') do (
        echo [KILL] 终止进程 PID: %%a ^(端口: %%p^)
        taskkill /PID %%a /F >nul 2>&1
        set /a STOPPED+=1
    )
)

echo.
if %STOPPED% gtr 0 (
    echo [SUCCESS] 已停止 %STOPPED% 个微服务进程.
) else (
    echo [INFO] 没有发现运行中的微服务进程.
)
echo.
pause
