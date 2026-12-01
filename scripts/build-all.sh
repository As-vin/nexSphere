#!/bin/bash
# ============================================
# NexSphere 全项目构建脚本 (Bash)
# ============================================

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
ROOT_DIR="${SCRIPT_DIR}/.."

echo "============================================"
echo "  NexSphere 全项目构建"
echo "============================================"

# 后端构建
echo ""
echo "[1/2] 正在构建后端项目..."
cd "${ROOT_DIR}/nexsphere-server" || exit 1
mvn clean package -DskipTests
if [ $? -ne 0 ]; then
    echo "后端构建失败!"
    exit 1
fi
echo "后端构建成功!"

# 前端构建
echo ""
echo "[2/2] 正在构建前端项目..."
cd "${ROOT_DIR}/nexsphere-web" || exit 1
npm install
if [ $? -ne 0 ]; then
    echo "前端依赖安装失败!"
    exit 1
fi
npm run build
if [ $? -ne 0 ]; then
    echo "前端构建失败!"
    exit 1
fi
echo "前端构建成功!"

echo ""
echo "============================================"
echo "  全部构建完成"
echo "============================================"
echo "后端产物: nexsphere-server/nexsphere-admin/target/"
echo "前端产物: nexsphere-web/dist/"
