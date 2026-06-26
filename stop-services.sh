#!/bin/bash
# ============================================================
#  File Management System - 微服务集群停止脚本 (Linux/Mac)
# ============================================================

RED='\033[0;31m'
GREEN='\033[0;32m'
NC='\033[0m'

echo ""
echo -e "${RED}╔══════════════════════════════════════════════════════════╗${NC}"
echo -e "${RED}║      File Management System - 微服务集群停止脚本        ║${NC}"
echo -e "${RED}╚══════════════════════════════════════════════════════════╝${NC}"
echo ""

PORTS=(8080 8081 8082 8083 8084 8085)
STOPPED=0

for port in "${PORTS[@]}"; do
    echo -e "${GREEN}[INFO]${NC} 正在检查端口 $port ..."
    # 查找占用端口的进程并终止
    if command -v lsof &> /dev/null; then
        PIDS=$(lsof -ti :"$port" 2>/dev/null)
        if [ -n "$PIDS" ]; then
            for pid in $PIDS; do
                echo -e "${RED}[KILL]${NC} 终止进程 PID: $pid (端口: $port)"
                kill -9 "$pid" 2>/dev/null
                STOPPED=$((STOPPED + 1))
            done
        fi
    elif command -v fuser &> /dev/null; then
        fuser -k "${port}/tcp" 2>/dev/null && STOPPED=$((STOPPED + 1))
    fi
done

echo ""
if [ $STOPPED -gt 0 ]; then
    echo -e "${GREEN}[SUCCESS]${NC} 已停止 $STOPPED 个微服务进程."
else
    echo -e "${GREEN}[INFO]${NC} 没有发现运行中的微服务进程."
fi
echo ""
