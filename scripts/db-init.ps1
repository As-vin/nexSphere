# ============================================
# NexSphere 数据库初始化脚本 (PowerShell)
# 适用环境: Windows PowerShell / PowerShell Core
# 数据库: MySQL 8.0 (兼容金仓/达梦)
# 账号: root / root
# ============================================

param(
    [string]$Host = "localhost",
    [int]$Port = 3306,
    [string]$User = "root",
    [string]$Password = "root",
    [string]$Database = "nexsphere",
    [string]$SqlFile = "$PSScriptRoot\..\database\database.sql"
)

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  NexSphere 数据库初始化工具" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "目标服务器: ${Host}:${Port}" -ForegroundColor Gray
Write-Host "数据库:     ${Database}" -ForegroundColor Gray
Write-Host "SQL文件:    ${SqlFile}" -ForegroundColor Gray
Write-Host ""

# 检查 mysql 命令是否可用
$mysqlCmd = Get-Command mysql -ErrorAction SilentlyContinue
if (-not $mysqlCmd) {
    Write-Error "错误: 未找到 mysql 客户端命令。请确保 MySQL bin 目录已添加到 PATH 环境变量。"
    exit 1
}

# 检查 SQL 文件是否存在
if (-not (Test-Path $SqlFile)) {
    Write-Error "错误: SQL 文件不存在: ${SqlFile}"
    exit 1
}

# 执行初始化
Write-Host "正在执行数据库初始化..." -ForegroundColor Yellow

$env:MYSQL_PWD = $Password
try {
    $output = mysql -h $Host -P $Port -u $User --default-character-set=utf8mb4 < $SqlFile 2>&1
    if ($LASTEXITCODE -eq 0) {
        Write-Host ""
        Write-Host "数据库初始化成功!" -ForegroundColor Green
        Write-Host "数据库 '${Database}' 已创建并导入表结构。" -ForegroundColor Green
    } else {
        Write-Error "数据库初始化失败，请检查错误信息。"
        Write-Host $output -ForegroundColor Red
        exit 1
    }
} finally {
    Remove-Item Env:\MYSQL_PWD -ErrorAction SilentlyContinue
}

Write-Host ""
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  初始化完成" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
