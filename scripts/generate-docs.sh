#!/bin/bash
# ============================================
# NexSphere 文档一键生成脚本 (Shell)
# 生成 API文档.md 和 项目地图.md
# ============================================

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
SCRIPTS_DIR="$(cd "$(dirname "$0")" && pwd)"

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
RED='\033[0;31m'
GRAY='\033[0;37m'
NC='\033[0m'

echo -e "${CYAN}============================================${NC}"
echo -e "${CYAN}  NexSphere 文档一键生成${NC}"
echo -e "${CYAN}============================================${NC}"

# 检查 Node.js 环境
if ! command -v node &> /dev/null; then
    echo -e "${RED}Node.js 未安装，请先安装 Node.js${NC}"
    exit 1
fi
NODE_VERSION=$(node --version)
echo -e "${GRAY}Node.js 版本: $NODE_VERSION${NC}"

# 生成 API 文档
echo ""
echo -e "${YELLOW}[1/2] 正在生成 API 文档...${NC}"
cd "$ROOT_DIR" || exit 1
node "$SCRIPTS_DIR/generate-api-doc.js"
if [ $? -ne 0 ]; then
    echo -e "${RED}API 文档生成失败!${NC}"
    exit 1
fi
echo -e "${GREEN}API 文档生成成功!${NC}"

# 生成项目地图
echo ""
echo -e "${YELLOW}[2/2] 正在生成项目地图...${NC}"
node "$SCRIPTS_DIR/generate-project-map.js"
if [ $? -ne 0 ]; then
    echo -e "${RED}项目地图生成失败!${NC}"
    exit 1
fi
echo -e "${GREEN}项目地图生成成功!${NC}"

echo ""
echo -e "${CYAN}============================================${NC}"
echo -e "${CYAN}  全部文档生成完成${NC}"
echo -e "${CYAN}============================================${NC}"
echo -e "${GRAY}API文档.md   -> $ROOT_DIR/API文档.md${NC}"
echo -e "${GRAY}项目地图.md -> $ROOT_DIR/项目地图.md${NC}"
