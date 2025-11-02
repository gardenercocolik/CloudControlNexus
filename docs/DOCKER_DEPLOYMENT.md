# Docker 容器化部署指南

## 📋 目录

1. [概述](#概述)
2. [架构设计](#架构设计)
3. [快速开始](#快速开始)
4. [开发环境](#开发环境)
5. [生产环境](#生产环境)
6. [服务配置](#服务配置)
7. [故障排除](#故障排除)
8. [性能优化](#性能优化)

## 🎯 概述

Cloud Control Nexus 采用完整的容器化部署方案，包括：

- **PostgreSQL 15**: 主要数据库，支持 ACID 事务
- **Redis 7**: 缓存和会话存储
- **Spring Boot 后端**: RESTful API 服务
- **Vue 3 前端**: 单页面应用
- **Nginx**: 反向代理和负载均衡
- **PgAdmin**: 数据库管理界面（开发环境）

## 🏗️ 架构设计

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Nginx (443)   │────│   Frontend (80) │────│   Backend (8080)│
│   反向代理/SSL   │    │   Vue 3 + TS    │    │   Spring Boot   │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                        │                        │
         │                        │                        │
         └────────────────────────┼────────────────────────┘
                                  │
                    ┌─────────────┼─────────────┐
                    │             │             │
          ┌─────────▼─────────┐ ┌───▼─────────┐ │
          │  PostgreSQL (5432) │ │ Redis (6379)│ │
          │   数据库服务      │ │ 缓存服务   │ │
          └───────────────────┘ └─────────────┘ │
                    │             │             │
                    └─────────────┼─────────────┘
                                  │
                    ┌─────────────▼─────────────┐
                    │    PgAdmin (5050)        │
                    │    数据库管理界面       │
                    └───────────────────────────┘
```

## 🚀 快速开始

### 1. 环境准备

```bash
# 确保Docker和Docker Compose已安装
docker --version
docker-compose --version

# 克隆项目
git clone <repository-url>
cd cloud-control-nexus
```

### 2. 构建镜像

```bash
# 运行构建脚本
chmod +x build.sh
./build.sh
```

### 3. 启动服务

```bash
# 开发环境启动
docker-compose --profile dev up -d

# 或使用部署脚本
chmod +x deploy.sh
./deploy.sh development
```

### 4. 访问应用

```bash
# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f

# 访问应用
open http://localhost          # 前端应用
open http://localhost:8080/api # 后端API
open http://localhost:5050     # PgAdmin (开发环境)
```

## 🛠️ 开发环境

### 开发环境特性

- 🔄 **热重载**: 代码变更自动重新构建
- 📊 **实时日志**: 容器日志实时输出
- 🗄️ **数据库管理**: PgAdmin 界面管理数据库
- 🔧 **调试友好**: 完整的开发工具链

### 启动开发环境

```bash
# 启动所有开发服务
docker-compose --profile dev up -d

# 或者只启动核心服务
docker-compose up postgres redis backend frontend -d
```

### 开发环境服务

| 服务 | 端口 | 说明 |
|------|------|------|
| 前端应用 | 80 | Vue 3 开发服务器 |
| 后端API | 8080 | Spring Boot 开发服务器 |
| 数据库 | 5432 | PostgreSQL 开发数据库 |
| 缓存 | 6379 | Redis 开发缓存 |
| 数据库管理 | 5050 | PgAdmin 管理界面 |

## 🏭 生产环境

### 生产环境特性

- 🔒 **HTTPS加密**: SSL/TLS 安全传输
- ⚡ **性能优化**: 连接池、缓存、压缩
- 🏥 **健康检查**: 自动故障检测和恢复
- 📈 **监控指标**: 应用和系统监控
- 🐳 **容器编排**: 完整的容器化部署

### 启动生产环境

```bash
# 构建生产镜像
./build.sh

# 部署生产环境
./deploy.sh production

# 或者直接启动
docker-compose up -d
```

### 生产环境配置

#### 环境变量配置

```bash
# 数据库配置
export DB_USERNAME=nexus_user
export DB_PASSWORD=your_secure_password
export REDIS_PASSWORD=your_redis_password
export JWT_SECRET=your_jwt_secret_key

# 应用配置
export SPRING_PROFILES_ACTIVE=production
export LOG_LEVEL=WARN
```

#### SSL证书配置

```bash
# 生成自签名证书（开发/测试环境）
./docker/nginx/generate-ssl.sh

# 生产环境请使用Let's Encrypt或商业证书
# 并将证书文件放置在 docker/nginx/ssl/ 目录
```

## ⚙️ 服务配置

### 后端服务配置

#### Dockerfile.backend

```dockerfile
# 多阶段构建优化
FROM maven:3.9.4-openjdk-17-slim AS build    # 构建阶段
FROM openjdk:17-jre-slim                      # 运行阶段

# JVM优化参数
ENV JAVA_OPTS="-Xms512m -Xmx1g -XX:+UseG1GC"

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s \
    CMD curl -f http://localhost:8080/api/actuator/health
```

#### 环境变量

| 变量名 | 默认值 | 说明 |
|--------|--------|------|
| SPRING_PROFILES_ACTIVE | production | Spring 配置文件 |
| SPRING_DATASOURCE_URL | - | 数据库连接URL |
| SPRING_DATASOURCE_USERNAME | nexus_user | 数据库用户名 |
| SPRING_DATASOURCE_PASSWORD | - | 数据库密码 |
| SPRING_REDIS_HOST | redis | Redis主机地址 |
| SPRING_REDIS_PORT | 6379 | Redis端口 |
| SPRING_REDIS_PASSWORD | - | Redis密码 |

### 前端服务配置

#### Dockerfile.frontend

```dockerfile
# 多阶段构建
FROM node:18-alpine AS build    # 构建阶段
FROM nginx:alpine              # 部署阶段

# Nginx配置和静态文件服务
COPY docker/nginx/ /etc/nginx/
COPY --from=build /app/dist /usr/share/nginx/html
```

#### 环境变量

| 变量名 | 默认值 | 说明 |
|--------|--------|------|
| NODE_ENV | production | Node环境 |
| VITE_API_BASE_URL | /api | API基础路径 |
| VITE_WS_BASE_URL | /ws | WebSocket基础路径 |

### Nginx配置

#### 主要特性

- 🔄 **反向代理**: API请求代理到后端
- ⚡ **静态文件**: 高效的静态资源服务
- 🔌 **WebSocket**: 支持实时通信
- 🗜️ **压缩**: Gzip压缩优化
- 🔒 **安全**: 安全头和访问控制

#### 代理配置

```nginx
# API代理
location /api/ {
    proxy_pass http://backend:8080/api/;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
}

# WebSocket代理
location /ws {
    proxy_pass http://backend:8080;
    proxy_http_version 1.1;
    proxy_set_header Upgrade $http_upgrade;
    proxy_set_header Connection "upgrade";
}
```

## 📊 监控和日志

### 健康检查

```bash
# 应用健康检查
curl http://localhost:8080/api/actuator/health

# 前端健康检查
curl http://localhost/health

# 数据库健康检查
docker-compose exec postgres pg_isready

# Redis健康检查
docker-compose exec redis redis-cli ping
```

### 日志查看

```bash
# 所有服务日志
docker-compose logs -f

# 特定服务日志
docker-compose logs -f backend
docker-compose logs -f frontend
docker-compose logs -f postgres

# 日志轮转配置
# 后端日志: /app/logs/
# Nginx日志: /var/log/nginx/
# 容器日志: docker-compose logs
```

### 性能监控

```bash
# 应用指标
curl http://localhost:8080/api/actuator/metrics

# JVM信息
curl http://localhost:8080/api/actuator/metrics/jvm.info

# 连接池状态
curl http://localhost:8080/api/actuator/metrics/hikaricp.connections
```

## 🔧 故障排除

### 常见问题

#### 1. 容器启动失败

```bash
# 检查容器状态
docker-compose ps

# 查看详细日志
docker-compose logs <service-name>

# 重新构建镜像
docker-compose build --no-cache <service-name>

# 重启服务
docker-compose restart <service-name>
```

#### 2. 数据库连接失败

```bash
# 检查数据库状态
docker-compose exec postgres pg_isready

# 查看数据库日志
docker-compose logs postgres

# 进入数据库容器调试
docker-compose exec postgres psql -U nexus_user -d cloud_control_nexus
```

#### 3. 应用无法访问

```bash
# 检查端口占用
netstat -tlnp | grep :80
netstat -tlnp | grep :8080

# 检查防火墙
sudo ufw status

# 测试本地连接
curl http://localhost:8080/api/actuator/health
```

### 调试命令

```bash
# 进入容器调试
docker-compose exec backend bash
docker-compose exec frontend sh
docker-compose exec postgres bash

# 查看容器资源使用
docker stats

# 查看网络连接
docker-compose exec backend netstat -tlnp

# 检查环境变量
docker-compose exec backend env
```

## 🚀 扩展和优化

### 水平扩展

```yaml
# docker-compose.scale.yml
version: '3.8'

services:
  backend:
    # 部署多个后端实例
    deploy:
      replicas: 3
    # 负载均衡配置
    command: java -jar app.jar --server.port=8080

  frontend:
    # 前端静态文件，支持多实例
    deploy:
      replicas: 2
```

### 性能优化

#### 1. 连接池优化

```yaml
# 生产环境连接池配置
hikari:
  maximum-pool-size: 50      # 最大连接数
  minimum-idle: 10          # 最小空闲连接
  connection-timeout: 60000  # 连接超时
  idle-timeout: 300000      # 空闲超时
  max-lifetime: 3600000     # 最大生命周期
```

#### 2. 缓存优化

```yaml
# Redis缓存配置
redis:
  timeout: 5000ms
  lettuce:
    pool:
      max-active: 20
      max-idle: 10
      min-idle: 2
```

#### 3. JVM优化

```bash
# 生产环境JVM参数
JAVA_OPTS="-Xms2g -Xmx4g \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -XX:+PrintGCDetails \
  -XX:+PrintGCTimeStamps"
```

## 📝 更新和维护

### 应用更新

```bash
# 停止服务
docker-compose down

# 拉取最新代码
git pull origin main

# 重新构建
./build.sh

# 部署更新
./deploy.sh production

# 验证更新
docker-compose ps
curl http://localhost/health
```

### 数据备份

```bash
# 数据库备份
docker-compose exec postgres pg_dump -U nexus_user cloud_control_nexus > backup_$(date +%Y%m%d_%H%M%S).sql

# 上传文件备份
docker cp cloud-control-nexus_backend:/app/uploads ./uploads_backup

# 配置文件备份
docker-compose config > docker-compose.backup.yml
```

### 日志轮转

```yaml
# Logback配置（后端）
logging:
  file:
    name: /app/logs/cloud-control-nexus.log
    max-size: 100MB
    max-history: 30

# Nginx日志轮转
location ~ /var/log/nginx/*.log {
    # 日志轮转配置
}
```

## 🔐 安全建议

### 生产环境安全

1. **网络安全**
   ```bash
   # 只允许内网访问数据库
   # PostgreSQL: 127.0.0.1/5432
   # Redis: 127.0.0.1/6379
   ```

2. **HTTPS配置**
   ```bash
   # 使用Let's Encrypt免费证书
   certbot certonly --standalone -d your-domain.com
   ```

3. **密码安全**
   ```bash
   # 使用强密码
   openssl rand -hex 32
   ```

4. **访问控制**
   ```nginx
   # Nginx访问限制
   location /api/actuator/ {
       allow 10.0.0.0/8;
       deny all;
   }
   ```

## 📚 参考资源

- [Docker官方文档](https://docs.docker.com/)
- [Docker Compose文档](https://docs.docker.com/compose/)
- [Spring Boot Docker指南](https://spring.io/guides/gs/spring-boot-docker/)
- [Nginx配置指南](https://nginx.org/en/docs/)
- [PostgreSQL Docker](https://hub.docker.com/_/postgres)

---

## 🎉 总结

通过这个完整的容器化方案，您可以：

✅ **快速部署**: 一键启动完整应用栈
✅ **环境一致**: 开发/测试/生产环境完全一致
✅ **易于扩展**: 支持水平扩展和负载均衡
✅ **便于维护**: 自动化构建和部署流程
✅ **高度可用**: 健康检查和自动重启

现在您可以开始使用容器化的Cloud Control Nexus了！


