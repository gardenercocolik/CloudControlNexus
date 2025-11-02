# Cloud Control Nexus 环境配置脚本 (Windows PowerShell)
# 用于快速配置和部署整个项目环境

param(
    [switch]$SkipBuild,
    [switch]$SkipSSL,
    [switch]$SkipDatabase,
    [string]$Profile = "production"
)

# 设置错误处理
$ErrorActionPreference = "Stop"

# 颜色输出函数
function Write-ColorOutput {
    param(
        [string]$Message,
        [string]$Color = "White"
    )
    $colorMap = @{
        "Red" = "Red"
        "Green" = "Green"
        "Yellow" = "Yellow"
        "Blue" = "Cyan"
    }
    Write-Host $Message -ForegroundColor $colorMap[$Color]
}

Write-ColorOutput "🚀 Cloud Control Nexus 环境配置脚本" "Blue"
Write-ColorOutput "==========================================" "Blue"
Write-Host ""

# 1. 检查必要工具
Write-ColorOutput "📋 步骤 1: 检查必要工具..." "Blue"

$tools = @{
    "Docker" = "docker"
    "Docker Compose" = "docker-compose"
}

$missingTools = @()
foreach ($tool in $tools.GetEnumerator()) {
    try {
        $version = & $tool.Value --version 2>&1
        if ($LASTEXITCODE -eq 0) {
            Write-ColorOutput "  ✅ $($tool.Key) 已安装: $($version[0])" "Green"
        } else {
            $missingTools += $tool.Key
        }
    } catch {
        $missingTools += $tool.Key
    }
}

if ($missingTools.Count -gt 0) {
    Write-ColorOutput "  ❌ 缺少以下工具: $($missingTools -join ', ')" "Red"
    Write-ColorOutput "  请先安装这些工具后再继续。" "Red"
    exit 1
}

Write-Host ""

# 2. 检查 Docker 服务状态
Write-ColorOutput "📋 步骤 2: 检查 Docker 服务状态..." "Blue"
try {
    $dockerInfo = docker info 2>&1
    if ($LASTEXITCODE -eq 0) {
        Write-ColorOutput "  ✅ Docker 服务运行正常" "Green"
    } else {
        Write-ColorOutput "  ❌ Docker 服务未运行，请启动 Docker Desktop" "Red"
        exit 1
    }
} catch {
    Write-ColorOutput "  ❌ 无法连接到 Docker 服务" "Red"
    exit 1
}

Write-Host ""

# 3. 创建必要的目录
Write-ColorOutput "📋 步骤 3: 创建必要的目录..." "Blue"
$directories = @(
    "logs",
    "uploads",
    "docker/nginx/ssl"
)

foreach ($dir in $directories) {
    if (-not (Test-Path $dir)) {
        New-Item -ItemType Directory -Path $dir -Force | Out-Null
        Write-ColorOutput "  ✅ 创建目录: $dir" "Green"
    } else {
        Write-ColorOutput "  ℹ️  目录已存在: $dir" "Yellow"
    }
}

Write-Host ""

# 4. 构建 Docker 镜像
if (-not $SkipBuild) {
    Write-ColorOutput "📋 步骤 4: 构建 Docker 镜像..." "Blue"
    Write-ColorOutput "  这可能需要几分钟时间，请耐心等待..." "Yellow"
    
    Write-ColorOutput "  🔨 构建后端镜像（包含编译）..." "Yellow"
    docker build -f Dockerfile.backend -t cloud-control-nexus/backend:latest .
    if ($LASTEXITCODE -ne 0) {
        Write-ColorOutput "  ❌ 后端镜像构建失败" "Red"
        Write-ColorOutput "  提示: 请检查 Maven 依赖是否正确下载" "Yellow"
        exit 1
    }
    Write-ColorOutput "  ✅ 后端镜像构建成功" "Green"
    
    Write-ColorOutput "  🔨 构建前端镜像（包含编译）..." "Yellow"
    docker build -f Dockerfile.frontend -t cloud-control-nexus/frontend:latest .
    if ($LASTEXITCODE -ne 0) {
        Write-ColorOutput "  ❌ 前端镜像构建失败" "Red"
        Write-ColorOutput "  提示: 请检查 npm 依赖是否正确安装" "Yellow"
        exit 1
    }
    Write-ColorOutput "  ✅ 前端镜像构建成功" "Green"
    
    Write-Host ""
} else {
    Write-ColorOutput "⏭️  跳过镜像构建步骤" "Yellow"
    Write-Host ""
}

# 5. 生成 SSL 证书
if (-not $SkipSSL) {
    Write-ColorOutput "📋 步骤 5: 生成 SSL 证书..." "Blue"
    
    $sslDir = "docker/nginx/ssl"
    $certFile = "$sslDir/cert.pem"
    $keyFile = "$sslDir/key.pem"
    
    # 检查证书是否已存在
    if ((Test-Path $certFile) -and (Test-Path $keyFile)) {
        Write-ColorOutput "  ℹ️  SSL 证书已存在，跳过生成" "Yellow"
    } else {
        Write-ColorOutput "  使用 Docker 生成 SSL 证书..." "Yellow"
        
        # 使用 Docker 容器生成 SSL 证书（跨平台兼容）
        docker run --rm -v "${PWD}/docker/nginx/ssl:/ssl" alpine sh -c "apk add --no-cache openssl && openssl genrsa -out /ssl/key.pem 2048 && openssl req -new -key /ssl/key.pem -out /ssl/cert.csr -subj '/C=CN/ST=Shanghai/L=Shanghai/O=CloudControl/CN=localhost' && openssl x509 -req -days 365 -in /ssl/cert.csr -signkey /ssl/key.pem -out /ssl/cert.pem && rm /ssl/cert.csr && echo 'SSL证书生成成功'"
        
        if ($LASTEXITCODE -eq 0) {
            Write-ColorOutput "  ✅ SSL 证书生成成功" "Green"
        } else {
            Write-ColorOutput "  ⚠️  SSL 证书生成失败，nginx 容器可能无法启动 HTTPS" "Yellow"
            Write-ColorOutput "  可以稍后手动生成证书或跳过 nginx 容器" "Yellow"
        }
    }
    
    Write-Host ""
} else {
    Write-ColorOutput "⏭️  跳过 SSL 证书生成步骤" "Yellow"
    Write-Host ""
}

# 6. 停止并清理旧容器
Write-ColorOutput "📋 步骤 6: 清理旧容器..." "Blue"
Write-ColorOutput "  停止现有容器..." "Yellow"
docker-compose down 2>&1 | Out-Null
Write-ColorOutput "  ✅ 容器清理完成" "Green"
Write-Host ""

# 7. 启动数据库服务
if (-not $SkipDatabase) {
    Write-ColorOutput "📋 步骤 7: 启动数据库服务..." "Blue"
    
    Write-ColorOutput "  启动 PostgreSQL 和 Redis..." "Yellow"
    docker-compose up -d postgres redis
    
    if ($LASTEXITCODE -ne 0) {
        Write-ColorOutput "  ❌ 数据库服务启动失败" "Red"
        exit 1
    }
    
    Write-ColorOutput "  等待数据库就绪..." "Yellow"
    $maxWait = 60
    $waited = 0
    $postgresReady = $false
    $redisReady = $false
    
    while ($waited -lt $maxWait -and (-not $postgresReady -or -not $redisReady)) {
        Start-Sleep -Seconds 2
        $waited += 2
        
        if (-not $postgresReady) {
            $pgStatus = docker exec cloud-control-nexus-postgres pg_isready -U nexus_user -d cloud_control_nexus 2>&1
            if ($LASTEXITCODE -eq 0) {
                $postgresReady = $true
                Write-ColorOutput "  ✅ PostgreSQL 就绪" "Green"
            }
        }
        
        if (-not $redisReady) {
            $redisStatus = docker exec cloud-control-nexus-redis redis-cli ping 2>&1
            if ($LASTEXITCODE -eq 0 -and $redisStatus -eq "PONG") {
                $redisReady = $true
                Write-ColorOutput "  ✅ Redis 就绪" "Green"
            }
        }
    }
    
    if (-not $postgresReady -or -not $redisReady) {
        Write-ColorOutput "  ⚠️  数据库可能未完全就绪，但将继续..." "Yellow"
    }
    
    Write-Host ""
} else {
    Write-ColorOutput "⏭️  跳过数据库启动步骤" "Yellow"
    Write-Host ""
}

# 8. 启动所有服务
Write-ColorOutput "📋 步骤 8: 启动所有服务..." "Blue"
Write-ColorOutput "  这可能需要几分钟时间..." "Yellow"

# 根据 Profile 决定是否启动开发工具
if ($Profile -eq "development" -or $Profile -eq "dev") {
    Write-ColorOutput "  使用开发环境配置（包含 PgAdmin）..." "Yellow"
    docker-compose --profile dev up -d
} else {
    docker-compose up -d
}

if ($LASTEXITCODE -ne 0) {
    Write-ColorOutput "  ❌ 服务启动失败" "Red"
    Write-ColorOutput "  查看日志: docker-compose logs" "Yellow"
    exit 1
}

Write-Host ""
Write-ColorOutput "  ✅ 所有服务启动完成" "Green"
Write-Host ""

# 9. 等待服务就绪
Write-ColorOutput "📋 步骤 9: 等待服务就绪..." "Blue"
$maxWait = 180
$waited = 0
$backendReady = $false

Write-ColorOutput "  等待后端服务启动（最多 3 分钟）..." "Yellow"

while ($waited -lt $maxWait -and -not $backendReady) {
    Start-Sleep -Seconds 5
    $waited += 5
    
    try {
        $healthCheck = Invoke-WebRequest -Uri "http://localhost:8080/api/actuator/health" -TimeoutSec 2 -UseBasicParsing -ErrorAction SilentlyContinue
        if ($healthCheck.StatusCode -eq 200) {
            $backendReady = $true
            Write-ColorOutput "  ✅ 后端服务就绪" "Green"
            break
        }
    } catch {
        # 继续等待
    }
    
    if ($waited % 30 -eq 0) {
        Write-ColorOutput "  ⏳ 已等待 $($waited) 秒..." "Yellow"
    }
}

if (-not $backendReady) {
    Write-ColorOutput "  ⚠️  后端服务可能未完全就绪" "Yellow"
    Write-ColorOutput "  请检查日志: docker logs cloud-control-nexus-backend" "Yellow"
}

Write-Host ""

# 10. 显示服务状态
Write-ColorOutput "📋 步骤 10: 服务状态检查..." "Blue"
Write-Host ""
docker-compose ps
Write-Host ""

# 11. 显示访问信息
Write-ColorOutput "==========================================" "Blue"
Write-ColorOutput "🎉 环境配置完成！" "Green"
Write-ColorOutput "==========================================" "Blue"
Write-Host ""
Write-ColorOutput "📝 服务访问地址:" "Blue"
Write-Host "  - 前端应用:     http://localhost" "White"
Write-Host "  - 后端 API:     http://localhost:8080/api" "White"
Write-Host "  - 健康检查:     http://localhost:8080/api/actuator/health" "White"
Write-Host "  - Nginx (HTTPS): https://localhost (如已配置 SSL)" "White"
if ($Profile -eq "development" -or $Profile -eq "dev") {
    Write-Host "  - PgAdmin:       http://localhost:5050 (开发环境)" "White"
    Write-Host "     登录邮箱: admin@cloudcontrol.com" "White"
    Write-Host "     登录密码: admin" "White"
    Write-Host "     连接主机: postgres (Docker 网络中的服务名)" "White"
}
Write-Host ""
Write-ColorOutput "📋 常用命令:" "Blue"
Write-Host "  - 查看日志:     docker-compose logs -f" "White"
Write-Host "  - 停止服务:     docker-compose down" "White"
Write-Host "  - 重启服务:     docker-compose restart" "White"
Write-Host "  - 查看状态:     docker-compose ps" "White"
Write-Host "  - 清理数据:     docker-compose down -v" "White"
if ($Profile -ne "development" -and $Profile -ne "dev") {
    Write-Host "  - 启动 PgAdmin: docker-compose --profile dev up -d pgadmin" "White"
}
Write-Host ""
Write-ColorOutput "⚠️  注意事项:" "Yellow"
Write-Host "  - 首次启动可能需要几分钟时间" "White"
Write-Host "  - 如果服务未启动，请检查日志: docker logs <容器名>" "White"
Write-Host "  - 数据库数据持久化在 Docker volumes 中" "White"
Write-Host ""

