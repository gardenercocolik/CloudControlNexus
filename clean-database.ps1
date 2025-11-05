# 清空数据库和所有迁移记录脚本
# 确保V1、V2等迁移记录无痕迹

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

Write-ColorOutput "🗑️  数据库清理脚本" "Blue"
Write-ColorOutput "==========================================" "Blue"
Write-Host ""

# 检查PostgreSQL容器是否运行
Write-ColorOutput "📋 步骤 1: 检查PostgreSQL容器状态..." "Blue"
$containerName = "cloud-control-nexus-postgres"

try {
    $containerStatus = docker ps -a --filter "name=$containerName" --format "{{.Status}}"
    if ([string]::IsNullOrWhiteSpace($containerStatus)) {
        Write-ColorOutput "  ❌ PostgreSQL容器不存在: $containerName" "Red"
        Write-ColorOutput "  请先启动PostgreSQL容器: docker-compose up -d postgres" "Yellow"
        exit 1
    }
    
    $containerRunning = docker ps --filter "name=$containerName" --format "{{.Names}}"
    if ([string]::IsNullOrWhiteSpace($containerRunning)) {
        Write-ColorOutput "  ⚠️  PostgreSQL容器未运行，正在启动..." "Yellow"
        docker-compose up -d postgres
        
        # 等待容器启动
        Write-ColorOutput "  等待PostgreSQL就绪..." "Yellow"
        $maxWait = 60
        $waited = 0
        $postgresReady = $false
        
        while ($waited -lt $maxWait -and -not $postgresReady) {
            Start-Sleep -Seconds 2
            $waited += 2
            
            $pgStatus = docker exec $containerName pg_isready -U nexus_user -d cloud_control_nexus 2>&1
            if ($LASTEXITCODE -eq 0) {
                $postgresReady = $true
                Write-ColorOutput "  ✅ PostgreSQL就绪" "Green"
            }
        }
        
        if (-not $postgresReady) {
            Write-ColorOutput "  ❌ PostgreSQL启动超时" "Red"
            exit 1
        }
    } else {
        Write-ColorOutput "  ✅ PostgreSQL容器运行中" "Green"
    }
} catch {
    Write-ColorOutput "  ❌ 检查容器状态失败: $_" "Red"
    exit 1
}

Write-Host ""

# 确认操作
Write-ColorOutput "⚠️  警告: 此操作将删除数据库中的所有数据！" "Red"
Write-ColorOutput "   包括所有表和Flyway迁移记录（V1、V2等）" "Yellow"
Write-Host ""
$confirmation = Read-Host "确认执行清理操作？(输入 'yes' 继续)"

if ($confirmation -ne "yes") {
    Write-ColorOutput "  ❌ 操作已取消" "Yellow"
    exit 0
}

Write-Host ""

# 执行清理SQL脚本
Write-ColorOutput "📋 步骤 2: 执行数据库清理..." "Blue"

$sqlScript = "docker/postgres/clean-database.sql"

if (-not (Test-Path $sqlScript)) {
    Write-ColorOutput "  ❌ SQL脚本不存在: $sqlScript" "Red"
    exit 1
}

Write-ColorOutput "  正在执行清理脚本..." "Yellow"

try {
    # 读取SQL脚本内容并通过管道传递给psql
    $output = Get-Content $sqlScript -Raw -Encoding UTF8 | docker exec -i $containerName psql -U nexus_user -d cloud_control_nexus 2>&1
    
    if ($LASTEXITCODE -eq 0) {
        Write-ColorOutput "  ✅ 数据库清理成功" "Green"
        Write-Host ""
        if ($output) {
            Write-Host $output
        }
    } else {
        Write-ColorOutput "  ⚠️  清理过程中可能出现警告，但继续执行..." "Yellow"
        if ($output) {
            Write-Host $output
        }
    }
} catch {
    Write-ColorOutput "  ❌ 执行清理脚本失败: $_" "Red"
    exit 1
}

Write-Host ""

# 验证清理结果
Write-ColorOutput "📋 步骤 3: 验证清理结果..." "Blue"

try {
    # 检查Flyway历史表是否存在
    $checkFlyway = docker exec $containerName psql -U nexus_user -d cloud_control_nexus -t -c "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_name = 'flyway_schema_history';" 2>&1
    $flywayExists = $checkFlyway.Trim()
    
    # 检查所有表的数量
    $tableCount = docker exec $containerName psql -U nexus_user -d cloud_control_nexus -t -c "SELECT COUNT(*) FROM pg_tables WHERE schemaname = 'public';" 2>&1
    $tableCount = $tableCount.Trim()
    
    Write-Host ""
    Write-ColorOutput "  清理结果:" "Blue"
    Write-Host "  - Flyway历史表存在: $flywayExists" -ForegroundColor $(if ($flywayExists -eq "0") { "Green" } else { "Red" })
    Write-Host "  - 剩余表数量: $tableCount" -ForegroundColor $(if ($tableCount -eq "0") { "Green" } else { "Yellow" })
    
    if ($flywayExists -eq "0" -and $tableCount -eq "0") {
        Write-ColorOutput "  ✅ 数据库已完全清空，所有迁移记录已删除" "Green"
    } elseif ($flywayExists -eq "0") {
        Write-ColorOutput "  ⚠️  Flyway历史表已删除，但仍有其他表存在" "Yellow"
        Write-ColorOutput "  如需完全清空，请手动检查并删除剩余表" "Yellow"
    } else {
        Write-ColorOutput "  ❌ Flyway历史表仍存在，清理可能失败" "Red"
    }
} catch {
    Write-ColorOutput "  ⚠️  验证清理结果时出错: $_" "Yellow"
}

Write-Host ""
Write-ColorOutput "==========================================" "Blue"
Write-ColorOutput "🎉 清理操作完成！" "Green"
Write-ColorOutput "==========================================" "Blue"
Write-Host ""
Write-ColorOutput "📝 提示:" "Blue"
Write-Host "  - 数据库已清空，可以重新运行迁移" "White"
Write-Host "  - 重启应用后，Flyway会自动执行迁移脚本" "White"
Write-Host "  - 如需重新创建数据库，请运行: docker-compose up -d postgres" "White"
Write-Host ""

