# ============================================
# NexSphere 全项目构建脚本 (PowerShell)
# ============================================

$ROOT_DIR = "$PSScriptRoot\.."

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  NexSphere 全项目构建" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan

# 后端构建
Write-Host ""
Write-Host "[1/2] 正在构建后端项目..." -ForegroundColor Yellow
Set-Location "$ROOT_DIR\nexsphere-server"
mvn clean package -DskipTests
if ($LASTEXITCODE -ne 0) {
    Write-Error "后端构建失败!"
    exit 1
}
Write-Host "后端构建成功!" -ForegroundColor Green

# 前端构建
Write-Host ""
Write-Host "[2/2] 正在构建前端项目..." -ForegroundColor Yellow
Set-Location "$ROOT_DIR\nexsphere-web"
npm install
if ($LASTEXITCODE -ne 0) {
    Write-Error "前端依赖安装失败!"
    exit 1
}
npm run build
if ($LASTEXITCODE -ne 0) {
    Write-Error "前端构建失败!"
    exit 1
}
Write-Host "前端构建成功!" -ForegroundColor Green

Write-Host ""
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  全部构建完成" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "后端产物: nexsphere-server/nexsphere-admin/target/" -ForegroundColor Gray
Write-Host "前端产物: nexsphere-web/dist/" -ForegroundColor Gray
