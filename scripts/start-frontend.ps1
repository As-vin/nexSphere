# ============================================
# NexSphere 前端服务启动脚本 (PowerShell)
# ============================================

$PROJECT_DIR = "$PSScriptRoot\..\nexsphere-web"

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  NexSphere 前端服务启动" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan

Set-Location $PROJECT_DIR

# 检查 node_modules 是否存在
if (-not (Test-Path "node_modules")) {
    Write-Host "未找到 node_modules，正在安装依赖..." -ForegroundColor Yellow
    npm install
    if ($LASTEXITCODE -ne 0) {
        Write-Error "依赖安装失败!"
        exit 1
    }
}

Write-Host "正在启动 Vite 开发服务器 (端口: 3000)..." -ForegroundColor Green
npm run dev
