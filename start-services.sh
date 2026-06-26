#!/bin/bash
# ============================================================
#  File Management System - 微服务集群按序启动脚本 (Linux/Mac)
#  启动顺序: common → auth → user → file → share → admin → gateway
#  每个服务启动完成前，阻塞等待，禁止启动下一服务
# ============================================================

set -e

PROJECT_ROOT="$(cd "$(dirname "$0")" && pwd)"
LOG_DIR="$PROJECT_ROOT/logs"
FAILED_SERVICE=""
MAX_RETRIES=60  # 最大等待次数 (60秒超时)

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 创建日志目录
mkdir -p "$LOG_DIR"

# 定义服务列表 (模块目录:端口:显示名称)
SERVICES=(
    "auth-service:8081:认证服务 (Auth Service)"
    "user-service:8082:用户服务 (User Service)"
    "file-service:8083:文件服务 (File Service)"
    "share-service:8084:分享服务 (Share Service)"
    "admin-service:8085:管理服务 (Admin Service)"
    "gateway:8080:网关服务 (Gateway)"
)

echo ""
echo -e "${BLUE}╔══════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║      File Management System - 微服务集群启动脚本        ║${NC}"
echo -e "${BLUE}╚══════════════════════════════════════════════════════════╝${NC}"
echo ""
echo -e "${GREEN}[INFO]${NC} 启动顺序: common → auth-service → user-service → file-service → share-service → admin-service → gateway"
echo -e "${GREEN}[INFO]${NC} 项目根目录: $PROJECT_ROOT"
echo -e "${GREEN}[INFO]${NC} 日志目录: $LOG_DIR"
echo ""

# ============================================================
# 函数: 等待端口就绪
# ============================================================
wait_for_port() {
    local port=$1
    local name=$2
    local retry=0

    echo -e "${YELLOW}[WAIT]${NC} 等待 $name 启动 (端口: $port) ..."

    while [ $retry -lt $MAX_RETRIES ]; do
        # Linux 使用 /dev/tcp，Mac 使用 nc 或 lsof
        if command -v nc &> /dev/null; then
            if nc -z localhost "$port" 2>/dev/null; then
                echo -e "${GREEN}[READY]${NC} 端口 $port 已就绪!"
                sleep 3
                return 0
            fi
        elif [ "$(uname)" == "Linux" ]; then
            if timeout 1 bash -c "echo > /dev/tcp/localhost/$port" 2>/dev/null; then
                echo -e "${GREEN}[READY]${NC} 端口 $port 已就绪!"
                sleep 3
                return 0
            fi
        else
            if lsof -i :"$port" | grep LISTEN > /dev/null 2>&1; then
                echo -e "${GREEN}[READY]${NC} 端口 $port 已就绪!"
                sleep 3
                return 0
            fi
        fi

        retry=$((retry + 1))
        sleep 1
    done

    echo -e "${RED}[TIMEOUT]${NC} $name 启动超时 (已等待 ${MAX_RETRIES} 秒)"
    return 1
}

# ============================================================
# 阶段 1: 编译所有模块
# ============================================================
echo -e "${BLUE}┌──────────────────────────────────────────────────────────┐${NC}"
echo -e "${BLUE}│  [阶段 1/8] 编译所有模块 (mvn clean install -DskipTests) │${NC}"
echo -e "${BLUE}└──────────────────────────────────────────────────────────┘${NC}"
echo ""

echo -e "${GREEN}[INFO]${NC} 正在编译所有模块，请稍候..."
if mvn clean install -DskipTests -q > "$LOG_DIR/build.log" 2>&1; then
    echo -e "${GREEN}[SUCCESS]${NC} 项目编译成功!"
else
    echo -e "${RED}[ERROR]${NC} 项目编译失败! 请检查日志: $LOG_DIR/build.log"
    exit 1
fi
echo ""

# ============================================================
# 阶段 2: common 模块已通过编译就绪
# ============================================================
echo -e "${BLUE}┌──────────────────────────────────────────────────────────┐${NC}"
echo -e "${BLUE}│  [阶段 2/8] 公共模块 (common)                              │${NC}"
echo -e "${BLUE}└──────────────────────────────────────────────────────────┘${NC}"
echo ""
echo -e "${GREEN}[INFO]${NC} common 为公共模块，无需独立启动，已编译通过."
echo -e "${GREEN}[SUCCESS]${NC} 公共模块 (common) - 就绪 (编译阶段已完成)"
echo ""

# ============================================================
# 阶段 3~8: 按序启动各服务
# ============================================================
STAGE=2
for svc in "${SERVICES[@]}"; do
    STAGE=$((STAGE + 1))
    IFS=':' read -r MODULE PORT DISPLAY_NAME <<< "$svc"

    echo -e "${BLUE}┌──────────────────────────────────────────────────────────┐${NC}"
    echo -e "${BLUE}│  [阶段 $STAGE/8] 启动 $DISPLAY_NAME ($MODULE)            │${NC}"
    echo -e "${BLUE}└──────────────────────────────────────────────────────────┘${NC}"
    echo ""

    LOG_FILE="$LOG_DIR/$MODULE.log"
    echo -e "${GREEN}[INFO]${NC} 正在启动 $DISPLAY_NAME ..."
    echo -e "${GREEN}[INFO]${NC} 日志文件: $LOG_FILE"

    # 后台启动 Spring Boot 服务
    cd "$PROJECT_ROOT/$MODULE"
    nohup mvn spring-boot:run > "$LOG_FILE" 2>&1 &
    SERVICE_PID=$!
    cd "$PROJECT_ROOT"

    echo -e "${GREEN}[INFO]${NC} 进程 PID: $SERVICE_PID"

    # 等待端口就绪
    if ! wait_for_port "$PORT" "$DISPLAY_NAME"; then
        FAILED_SERVICE="$DISPLAY_NAME"
        echo ""
        echo -e "${RED}╔══════════════════════════════════════════════════════════╗${NC}"
        echo -e "${RED}║              ❌ 服务启动失败!                           ║${NC}"
        echo -e "${RED}╚══════════════════════════════════════════════════════════╝${NC}"
        echo ""
        echo -e "${RED}[ERROR]${NC} 服务 \"$FAILED_SERVICE\" 启动超时或失败!"
        echo -e "${RED}[INFO]${NC}  请检查日志文件: $LOG_FILE"
        exit 1
    fi

    echo -e "${GREEN}[SUCCESS]${NC} $DISPLAY_NAME 启动成功! (端口: $PORT, PID: $SERVICE_PID)"
    echo ""
done

# ============================================================
# 全部启动成功
# ============================================================
echo -e "${GREEN}╔══════════════════════════════════════════════════════════╗${NC}"
echo -e "${GREEN}║              🎉 所有微服务启动完成!                     ║${NC}"
echo -e "${GREEN}╚══════════════════════════════════════════════════════════╝${NC}"
echo ""
echo "  启动的服务列表:"
echo "    • Gateway      - http://localhost:8080"
echo "    • Auth Service - http://localhost:8081"
echo "    • User Service - http://localhost:8082"
echo "    • File Service - http://localhost:8083"
echo "    • Share Service- http://localhost:8084"
echo "    • Admin Service- http://localhost:8085"
echo ""
echo "  日志目录: $LOG_DIR"
echo "  各服务日志:"
for svc in "${SERVICES[@]}"; do
    IFS=':' read -r MODULE PORT DISPLAY_NAME <<< "$svc"
    echo "    • $DISPLAY_NAME: $LOG_DIR/$MODULE.log"
done
echo ""
