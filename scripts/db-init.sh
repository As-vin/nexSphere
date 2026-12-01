#!/bin/bash
# ============================================
# NexSphere 数据库初始化脚本 (Bash)
# 适用环境: Linux / macOS / Git Bash (Windows)
# 数据库: MySQL 8.0 (兼容金仓/达梦)
# 账号: root / root
# ============================================

HOST="${DB_HOST:-localhost}"
PORT="${DB_PORT:-3306}"
USER="${DB_USER:-root}"
PASSWORD="${DB_PASSWORD:-root}"
DATABASE="${DB_NAME:-nexsphere}"
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
SQL_FILE="${SCRIPT_DIR}/../database/database.sql"

echo "============================================"
echo "  NexSphere 数据库初始化工具"
echo "============================================"
echo "目标服务器: ${HOST}:${PORT}"
echo "数据库:     ${DATABASE}"
echo "SQL文件:    ${SQL_FILE}"
echo ""

# 检查 mysql 命令
if ! command -v mysql &> /dev/null; then
    echo "错误: 未找到 mysql 客户端命令。请确保 MySQL 已安装且 bin 目录在 PATH 中。"
    exit 1
fi

# 检查 SQL 文件
if [ ! -f "$SQL_FILE" ]; then
    echo "错误: SQL 文件不存在: ${SQL_FILE}"
    exit 1
fi

# 执行初始化
echo "正在执行数据库初始化..."
mysql -h "$HOST" -P "$PORT" -u "$USER" -p"$PASSWORD" --default-character-set=utf8mb4 < "$SQL_FILE"

if [ $? -eq 0 ]; then
    echo ""
    echo "数据库初始化成功!"
    echo "数据库 '${DATABASE}' 已创建并导入表结构。"
else
    echo ""
    echo "错误: 数据库初始化失败，请检查连接信息和权限。"
    exit 1
fi

echo ""
echo "============================================"
echo "  初始化完成"
echo "============================================"
