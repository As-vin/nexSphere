# ============================================
# NexSphere 文档一键生成脚本 (PowerShell)
# 生成 API文档.md 和 项目地图.md
# ============================================

$ROOT_DIR = "$PSScriptRoot\.."
$SCRIPTS_DIR = "$PSScriptRoot"

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  NexSphere 文档一键生成" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan

# 检查 Node.js 环境
$nodeVersion = node --version 2>$null
if ($LASTEXITCODE -ne 0) {
    Write-Error "Node.js 未安装，请先安装 Node.js"
    exit 1
}
Write-Host "Node.js 版本: $nodeVersion" -ForegroundColor Gray

# 生成 API 文档
Write-Host ""
Write-Host "[1/2] 正在生成 API 文档..." -ForegroundColor Yellow
Set-Location $ROOT_DIR
node "$SCRIPTS_DIR\generate-api-doc.js"
if ($LASTEXITCODE -ne 0) {
    Write-Error "API 文档生成失败!"
    exit 1
}
Write-Host "API 文档生成成功!" -ForegroundColor Green

# 生成项目地图
Write-Host ""
Write-Host "[2/2] 正在生成项目地图..." -ForegroundColor Yellow
node "$SCRIPTS_DIR\generate-project-map.js"
if ($LASTEXITCODE -ne 0) {
    Write-Error "项目地图生成失败!"
    exit 1
}
Write-Host "项目地图生成成功!" -ForegroundColor Green

Write-Host ""
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  全部文档生成完成" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "API文档.md   -> $ROOT_DIR\API文档.md" -ForegroundColor Gray
Write-Host "项目地图.md -> $ROOT_DIR\项目地图.md" -ForegroundColor Gray
