#!/bin/bash
# ============================================
# NexSphere 前端服务启动脚本 (Bash)
# ============================================

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_DIR="${SCRIPT_DIR}/../nexsphere-web"

echo "============================================"
echo "  NexSphere 前端服务启动"
echo "============================================"

cd "$PROJECT_DIR" || exit 1

# 检查 node_modules 是否存在
if [ ! -d "node_modules" ]; then
    echo "未找到 node_modules，正在安装依赖..."
    npm install
    if [ $? -ne 0 ]; then
        echo "依赖安装失败!"
        exit 1
    fi
fi

echo "正在启动 Vite 开发服务器 (端口: 3000)..."
npm run dev
