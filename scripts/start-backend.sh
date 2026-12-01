#!/bin/bash
# ============================================
# NexSphere 后端服务启动脚本 (Bash)
# ============================================

PROFILE="${1:-dev}"
BUILD="${2:-false}"
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_DIR="${SCRIPT_DIR}/../nexsphere-server"

echo "============================================"
echo "  NexSphere 后端服务启动"
echo "============================================"

cd "$PROJECT_DIR" || exit 1

if [ "$BUILD" = "true" ] || [ "$BUILD" = "1" ]; then
    echo "正在编译项目..."
    mvn clean install -DskipTests
    if [ $? -ne 0 ]; then
        echo "编译失败!"
        exit 1
    fi
fi

echo "正在启动 AdminApplication (端口: 8080)..."
mvn -pl nexsphere-admin spring-boot:run -Dspring-boot.run.profiles="$PROFILE"
