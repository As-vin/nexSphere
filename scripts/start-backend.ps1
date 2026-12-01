# ============================================
# NexSphere 后端服务启动脚本 (PowerShell)
# ============================================

param(
    [string]$Profile = "dev",
    [switch]$Build,
    [string]$RedisPath = $env:REDIS_SERVER_PATH
)

$PROJECT_DIR = "$PSScriptRoot\..\nexsphere-server"

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  NexSphere 后端服务启动" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan

# ---------- Redis 检测与自动启动 ----------
function Test-RedisRunning {
    try {
        $result = redis-cli -h localhost -p 6379 ping 2>$null
        return $result -eq "PONG"
    } catch {
        return $false
    }
}

function Start-RedisServer {
    param([string]$ServerPath)

    # 1. 尝试从传入参数启动
    if ($ServerPath -and (Test-Path $ServerPath)) {
        $configFile = Join-Path (Split-Path $ServerPath) "redis.windows.conf"
        if (-not (Test-Path $configFile)) { $configFile = "redis.conf" }
        Start-Process -FilePath $ServerPath -ArgumentList $configFile -WindowStyle Hidden
        return $true
    }

    # 2. 尝试从 PATH / 常见路径查找
    $commonPaths = @(
        "redis-server.exe",
        "C:\Program Files\Redis\redis-server.exe",
        "C:\Redis\redis-server.exe",
        "$env:LOCALAPPDATA\Redis\redis-server.exe"
    )
    foreach ($path in $commonPaths) {
        $resolved = Get-Command $path -ErrorAction SilentlyContinue
        if ($resolved) {
            $exe = $resolved.Source
            $configFile = Join-Path (Split-Path $exe) "redis.windows.conf"
            if (-not (Test-Path $configFile)) { $configFile = "redis.conf" }
            Start-Process -FilePath $exe -ArgumentList $configFile -WindowStyle Hidden
            return $true
        }
    }
    return $false
}

if (-not (Test-RedisRunning)) {
    Write-Host "[Redis] 未检测到运行，尝试自动启动..." -ForegroundColor Yellow

    $started = Start-RedisServer -ServerPath $RedisPath
    if (-not $started) {
        Write-Host "[Redis] 自动启动失败。请确认以下之一：" -ForegroundColor Red
        Write-Host "  1. Redis 已安装并在 PATH 中" -ForegroundColor Red
        Write-Host "  2. 通过 -RedisPath 参数指定 redis-server.exe 路径" -ForegroundColor Red
        Write-Host "  3. 手动启动 Redis 后重试" -ForegroundColor Red
        Write-Host ""
        Write-Host "示例: .\start-backend.ps1 -RedisPath 'C:\Redis\redis-server.exe'" -ForegroundColor Cyan
        exit 1
    }

    # 等待 Redis 就绪（最多 5 秒）
    $retries = 0
    while (-not (Test-RedisRunning) -and $retries -lt 10) {
        Start-Sleep -Milliseconds 500
        $retries++
    }

    if (Test-RedisRunning) {
        Write-Host "[Redis] 启动成功 (localhost:6379)" -ForegroundColor Green
    } else {
        Write-Host "[Redis] 启动超时，请检查配置" -ForegroundColor Red
        exit 1
    }
} else {
    Write-Host "[Redis] 已运行 (localhost:6379)" -ForegroundColor Green
}

# ---------- 启动 Spring Boot ----------
Set-Location $PROJECT_DIR

if ($Build) {
    Write-Host "正在编译项目..." -ForegroundColor Yellow
    mvn clean install -DskipTests
    if ($LASTEXITCODE -ne 0) {
        Write-Error "编译失败!"
        exit 1
    }
}

Write-Host "正在启动 AdminApplication (端口: 8080)..." -ForegroundColor Green
mvn -pl nexsphere-admin spring-boot:run -Dspring-boot.run.profiles=$Profile
