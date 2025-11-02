# Cloud Control Nexus 环境配置指南

## 🚀 快速开始

### Windows PowerShell 环境配置（推荐）

最简单的方式是使用我们提供的自动化配置脚本：

```powershell
# 运行环境配置脚本
.\setup.ps1
```

脚本会自动完成以下操作：
- ✅ 检查 Docker 和 Docker Compose 是否安装
- ✅ 创建必要的目录结构
- ✅ 构建后端和前端 Docker 镜像
- ✅ 生成 SSL 证书（可选）
- ✅ 启动所有服务
- ✅ 等待服务就绪并验证

### 脚本参数

```powershell
# 跳过镜像构建（使用已有镜像）
.\setup.ps1 -SkipBuild

# 跳过 SSL 证书生成
.\setup.ps1 -SkipSSL

# 跳过数据库启动（使用外部数据库）
.\setup.ps1 -SkipDatabase

# 组合使用
.\setup.ps1 -SkipBuild -SkipSSL
```

## 🔧 手动配置步骤

如果自动脚本遇到问题，可以按以下步骤手动配置：

### 1. 检查环境

```powershell
# 检查 Docker
docker --version
docker-compose --version

# 检查 Docker 服务状态
docker info
```

### 2. 创建必要目录

```powershell
mkdir -Force logs, uploads, docker\nginx\ssl
```

### 3. 构建镜像

```powershell
# 构建后端镜像（包含编译）
docker build -f Dockerfile.backend -t cloud-control-nexus/backend:latest .

# 构建前端镜像（包含编译）
docker build -f Dockerfile.frontend -t cloud-control-nexus/frontend:latest .
```

### 4. 启动服务

```powershell
# 启动所有服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f
```

## 📋 常见问题

### 1. Redis 连接失败

**问题**: 后端无法连接到 Redis

**解决**: 确保环境变量正确设置
- `REDIS_HOST=redis` (Docker 网络中的服务名)
- `REDIS_PORT=6379`
- `REDIS_PASSWORD=` (如果 Redis 设置了密码)

### 2. 端口被占用

**问题**: `Ports are not available` 错误

**解决**: 
```powershell
# 查找占用端口的进程
netstat -ano | findstr :8080
netstat -ano | findstr :5432
netstat -ano | findstr :6379

# 终止进程（替换 PID）
taskkill /PID <进程ID> /F
```

### 3. 镜像构建失败

**问题**: Maven 或 npm 依赖下载失败

**解决**:
- 检查网络连接
- 使用国内镜像源（Maven、npm）
- 清理 Docker 构建缓存：`docker builder prune`

### 4. 健康检查失败

**问题**: 容器启动但健康检查失败

**解决**:
```powershell
# 查看容器日志
docker logs cloud-control-nexus-backend
docker logs cloud-control-nexus-frontend

# 手动测试健康检查端点
curl http://localhost:8080/api/actuator/health
```

## 🔍 验证安装

### 检查服务状态

```powershell
# 查看所有容器状态
docker-compose ps

# 应该看到所有服务都是 "healthy" 或 "Up"
```

### 测试 API

```powershell
# 测试后端健康检查
Invoke-WebRequest -Uri "http://localhost:8080/api/actuator/health"

# 测试前端
Invoke-WebRequest -Uri "http://localhost"
```

### 查看日志

```powershell
# 查看所有服务日志
docker-compose logs -f

# 查看特定服务日志
docker logs cloud-control-nexus-backend -f
docker logs cloud-control-nexus-postgres -f
docker logs cloud-control-nexus-redis -f
```

## 📝 服务访问地址

- **前端应用**: http://localhost
- **后端 API**: http://localhost:8080/api
- **健康检查**: http://localhost:8080/api/actuator/health
- **Nginx (HTTPS)**: https://localhost (需配置 SSL)
- **PgAdmin**: http://localhost:5050 (仅开发环境)

## 🛠️ 常用命令

```powershell
# 启动所有服务
docker-compose up -d

# 停止所有服务
docker-compose down

# 重启服务
docker-compose restart

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f [服务名]

# 进入容器
docker exec -it cloud-control-nexus-backend sh
docker exec -it cloud-control-nexus-postgres psql -U nexus_user -d cloud_control_nexus

# 清理数据（⚠️ 会删除所有数据）
docker-compose down -v

# 重新构建并启动
docker-compose up -d --build
```

## 🔐 环境变量配置

主要环境变量（在 `docker-compose.yml` 中配置）：

| 变量名 | 默认值 | 说明 |
|--------|--------|------|
| `SPRING_PROFILES_ACTIVE` | production | Spring 配置文件 |
| `SPRING_DATASOURCE_URL` | jdbc:postgresql://postgres:5432/cloud_control_nexus | 数据库连接 |
| `REDIS_HOST` | redis | Redis 主机地址 |
| `REDIS_PORT` | 6379 | Redis 端口 |
| `JAVA_OPTS` | -Xms512m -Xmx1g -XX:+UseG1GC | JVM 参数 |

## 📚 更多信息

- 详细部署文档: `DOCKER_DEPLOYMENT.md`
- 数据库配置: `DATABASE_README.md`
- 项目说明: `README.md`

