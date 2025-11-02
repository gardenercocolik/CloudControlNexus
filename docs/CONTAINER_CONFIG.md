# Cloud Control Nexus 容器配置文档

本文档详细说明了 Cloud Control Nexus 项目中五个容器的完整配置信息。

## 📋 目录

- [1. PostgreSQL 数据库容器](#1-postgresql-数据库容器)
- [2. Redis 缓存容器](#2-redis-缓存容器)
- [3. 后端 Spring Boot 应用容器](#3-后端-spring-boot-应用容器)
- [4. 前端 Vue 应用容器](#4-前端-vue-应用容器)
- [5. Nginx 反向代理容器](#5-nginx-反向代理容器)

---

## 1. PostgreSQL 数据库容器

### 基本信息

- **容器名称**: `cloud-control-nexus-postgres`
- **镜像**: `postgres:15-alpine`
- **端口映射**: `5432:5432`
- **重启策略**: `unless-stopped`

### 环境变量

| 变量名 | 值 | 说明 |
|--------|-----|------|
| `POSTGRES_DB` | `cloud_control_nexus` | 数据库名称 |
| `POSTGRES_USER` | `nexus_user` | 数据库用户名 |
| `POSTGRES_PASSWORD` | `nexus_password` | 数据库密码 |
| `POSTGRES_INITDB_ARGS` | `--encoding=UTF8 --lc-collate=C --lc-ctype=C` | 数据库初始化参数 |

### 数据卷

- **持久化数据**: `postgres_data:/var/lib/postgresql/data`
- **初始化脚本**: `./docker/postgres/init:/docker-entrypoint-initdb.d`

### 健康检查

```yaml
healthcheck:
  test: ["CMD-SHELL", "pg_isready -U nexus_user -d cloud_control_nexus"]
  interval: 30s
  timeout: 10s
  retries: 5
  start_period: 30s
```

### 网络

- **网络**: `cloud-control-network`

### 连接信息

- **主机**: `postgres` (容器内) / `localhost` (宿主机)
- **端口**: `5432`
- **数据库**: `cloud_control_nexus`
- **用户名**: `nexus_user`
- **密码**: `nexus_password`

### 管理工具

- **PgAdmin** (开发环境): http://localhost:5050
  - 邮箱: `admin@cloudcontrol.com`
  - 密码: `admin`

---

## 2. Redis 缓存容器

### 基本信息

- **容器名称**: `cloud-control-nexus-redis`
- **镜像**: `redis:7-alpine`
- **端口映射**: `6379:6379`
- **重启策略**: `unless-stopped`

### 环境变量

无特殊环境变量（密码为空）

### 数据卷

- **持久化数据**: `redis_data:/data`

### 启动命令

```bash
redis-server --appendonly yes --requirepass ""
```

- `--appendonly yes`: 启用 AOF 持久化
- `--requirepass ""`: 无密码（空字符串）

### 健康检查

```yaml
healthcheck:
  test: ["CMD", "redis-cli", "ping"]
  interval: 30s
  timeout: 10s
  retries: 5
  start_period: 30s
```

### 网络

- **网络**: `cloud-control-network`

### 连接信息

- **主机**: `redis` (容器内) / `localhost` (宿主机)
- **端口**: `6379`
- **密码**: 无（空密码）
- **数据库**: `0`

### Spring Boot 配置

```yaml
spring:
  data:
    redis:
      host: ${SPRING_DATA_REDIS_HOST:redis}
      port: ${SPRING_DATA_REDIS_PORT:6379}
      password: ${SPRING_DATA_REDIS_PASSWORD:}
      database: 0
      timeout: 2000ms
      lettuce:
        pool:
          max-active: 8
          max-idle: 8
          min-idle: 0
          max-wait: -1ms
```

---

## 3. 后端 Spring Boot 应用容器

### 基本信息

- **容器名称**: `cloud-control-nexus-backend`
- **构建文件**: `Dockerfile.backend`
- **镜像**: `cloud-control-nexus/backend:latest`
- **端口映射**: `8080:8080`
- **重启策略**: `unless-stopped`

### Dockerfile 配置

#### 构建阶段

```dockerfile
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B
```

#### 运行阶段

```dockerfile
FROM eclipse-temurin:17-jre
RUN apt-get update && apt-get install -y tzdata curl
ENV TZ=Asia/Shanghai
USER appuser
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=10s --start-period=90s --retries=5 \
    CMD curl -f http://localhost:8080/api/actuator/health || exit 1
ENV JAVA_OPTS="-Xms512m -Xmx1g -XX:+UseG1GC"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

### 环境变量

| 变量名 | 值 | 说明 |
|--------|-----|------|
| `SPRING_PROFILES_ACTIVE` | `production` | Spring 配置文件 |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://postgres:5432/cloud_control_nexus` | 数据库连接 URL |
| `SPRING_DATASOURCE_USERNAME` | `nexus_user` | 数据库用户名 |
| `SPRING_DATASOURCE_PASSWORD` | `nexus_password` | 数据库密码 |
| `SPRING_DATA_REDIS_HOST` | `redis` | Redis 主机地址 |
| `SPRING_DATA_REDIS_PORT` | `6379` | Redis 端口 |
| `SPRING_DATA_REDIS_PASSWORD` | (空) | Redis 密码 |
| `JAVA_OPTS` | `-Xms512m -Xmx1g -XX:+UseG1GC` | JVM 参数 |

### 数据卷

- **日志目录**: `./logs:/app/logs`
- **上传目录**: `./uploads:/app/uploads`

### 健康检查

```yaml
healthcheck:
  test: ["CMD-SHELL", "curl -f http://localhost:8080/api/actuator/health || exit 1"]
  interval: 30s
  timeout: 10s
  retries: 5
  start_period: 90s
```

### 依赖服务

- `postgres`: 等待健康检查通过
- `redis`: 等待健康检查通过

### 网络

- **网络**: `cloud-control-network`

### API 端点

- **基础路径**: `http://localhost:8080/api`
- **健康检查**: `http://localhost:8080/api/actuator/health`
- **API 文档**: `http://localhost:8080/api/actuator`

### JVM 配置

- **初始堆内存**: `512MB`
- **最大堆内存**: `1GB`
- **GC 算法**: `G1GC`

---

## 4. 前端 Vue 应用容器

### 基本信息

- **容器名称**: `cloud-control-nexus-frontend`
- **构建文件**: `Dockerfile.frontend`
- **镜像**: `cloud-control-nexus/frontend:latest`
- **端口映射**: `80:80`
- **重启策略**: `unless-stopped`

### Dockerfile 配置

#### 构建阶段

```dockerfile
FROM node:18-slim AS build
WORKDIR /app
COPY frontend/package*.json ./
RUN npm cache clean --force && \
    rm -rf node_modules package-lock.json && \
    npm install
COPY frontend/ .
RUN npm run build
```

#### 运行阶段

```dockerfile
FROM nginx:1.25-alpine
RUN apk add --no-cache wget
COPY docker/nginx/conf.d/frontend.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
HEALTHCHECK --interval=30s --timeout=10s --start-period=30s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost/ || exit 1
CMD ["nginx", "-g", "daemon off;"]
```

### 环境变量

无特殊环境变量（生产环境）

### 数据卷

无（静态文件已构建到镜像中）

### Nginx 配置

**配置文件**: `docker/nginx/conf.d/frontend.conf`

主要功能：
- 静态文件服务 (`/usr/share/nginx/html`)
- SPA 路由支持 (`try_files $uri $uri/ /index.html`)
- API 代理到后端 (`/api/` → `http://backend:8080/api/`)
- WebSocket 代理 (`/ws` → `http://backend:8080/ws`)
- 健康检查端点 (`/health`)

### 健康检查

```yaml
healthcheck:
  test: ["CMD", "wget", "--no-verbose", "--tries=1", "--spider", "http://localhost/"]
  interval: 30s
  timeout: 10s
  retries: 3
  start_period: 30s
```

### 依赖服务

- `backend`: 等待健康检查通过

### 网络

- **网络**: `cloud-control-network`

### 访问地址

- **前端应用**: http://localhost
- **健康检查**: http://localhost/health

---

## 5. Nginx 反向代理容器

### 基本信息

- **容器名称**: `cloud-control-nexus-nginx`
- **镜像**: `nginx:alpine`
- **端口映射**: `443:443`
- **重启策略**: `unless-stopped`

### 启动命令

```yaml
command: >
  sh -c "
    apk add --no-cache wget &&
    nginx -g 'daemon off;'
  "
```

### 数据卷

- **主配置**: `./docker/nginx/nginx.conf:/etc/nginx/nginx.conf:ro`
- **站点配置**: `./docker/nginx/conf.d/nginx.conf:/etc/nginx/conf.d/nginx.conf:ro`
- **SSL 证书**: `./docker/nginx/ssl:/etc/nginx/ssl:ro`
- **日志目录**: `nginx_logs:/var/log/nginx`

### SSL 配置

- **证书文件**: `docker/nginx/ssl/cert.pem`
- **私钥文件**: `docker/nginx/ssl/key.pem`
- **协议**: TLSv1.2, TLSv1.3
- **端口**: 443

### Nginx 配置

**主配置文件**: `docker/nginx/nginx.conf`

**站点配置**: `docker/nginx/conf.d/nginx.conf`

主要功能：
- HTTP 重定向到 HTTPS (`80` → `443`)
- HTTPS 前端代理 (`/` → `http://frontend:80`)
- HTTPS API 代理 (`/api/` → `http://backend:8080/api/`)
- WebSocket 支持
- 静态文件缓存
- 安全头配置

### 健康检查

```yaml
healthcheck:
  test: ["CMD", "wget", "--no-verbose", "--tries=1", "--spider", "https://localhost/health"]
  interval: 30s
  timeout: 10s
  retries: 3
  start_period: 30s
```

### 依赖服务

- `frontend`: 等待健康检查通过

### 网络

- **网络**: `cloud-control-network`

### 访问地址

- **HTTPS 前端**: https://localhost
- **HTTPS API**: https://localhost/api
- **健康检查**: https://localhost/health

---

## 🔗 服务依赖关系

```
postgres ──┐
           ├──> backend ──> frontend ──> nginx
redis ─────┘
```

### 启动顺序

1. **PostgreSQL** 和 **Redis** (基础服务)
2. **Backend** (依赖 PostgreSQL 和 Redis)
3. **Frontend** (依赖 Backend)
4. **Nginx** (依赖 Frontend)

### 健康检查等待

- Backend 等待 PostgreSQL 和 Redis 健康
- Frontend 等待 Backend 健康
- Nginx 等待 Frontend 健康

---

## 📦 Docker 网络和卷

### 网络

- **名称**: `cloud-control-network`
- **类型**: `bridge`
- **用途**: 所有容器共享此网络，可以使用容器名称相互访问

### 数据卷

| 卷名 | 类型 | 用途 |
|------|------|------|
| `postgres_data` | local | PostgreSQL 数据持久化 |
| `redis_data` | local | Redis 数据持久化 |
| `pgadmin_data` | local | PgAdmin 配置和数据 |
| `nginx_logs` | local | Nginx 访问和错误日志 |

---

## 🔧 环境变量优先级

Spring Boot 应用的环境变量优先级：

1. `docker-compose.yml` 中定义的环境变量
2. `application-production.yml` 中的配置
3. `application.yml` 中的默认配置

### Redis 配置示例

```yaml
# application.yml
spring:
  data:
    redis:
      host: ${SPRING_DATA_REDIS_HOST:${REDIS_HOST:redis}}
      port: ${SPRING_DATA_REDIS_PORT:${REDIS_PORT:6379}}
```

支持的环境变量：
- `SPRING_DATA_REDIS_HOST` (优先)
- `REDIS_HOST` (备选)
- 默认值: `redis`

---

## 📝 端口映射总结

| 服务 | 容器端口 | 主机端口 | 访问地址 |
|------|---------|---------|---------|
| PostgreSQL | 5432 | 5432 | localhost:5432 |
| Redis | 6379 | 6379 | localhost:6379 |
| Backend | 8080 | 8080 | http://localhost:8080/api |
| Frontend | 80 | 80 | http://localhost |
| Nginx | 443 | 443 | https://localhost |
| PgAdmin | 80 | 5050 | http://localhost:5050 (dev) |

---

## 🚀 快速启动命令

```bash
# 启动所有服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f

# 停止所有服务
docker-compose down

# 停止并删除数据卷
docker-compose down -v
```

---

## 🔍 故障排查

### 后端无法连接 Redis

**问题**: Backend 容器尝试连接 `localhost:6379` 而不是 `redis:6379`

**解决**: 确保环境变量 `SPRING_DATA_REDIS_HOST=redis` 已设置

### 前端容器重启循环

**问题**: Nginx 配置错误或缺少配置文件

**解决**: 检查 `docker/nginx/conf.d/frontend.conf` 是否存在且配置正确

### Nginx 无法启动

**问题**: SSL 证书不存在

**解决**: 运行 SSL 证书生成脚本或使用 Docker 生成：
```bash
docker run --rm -v "${PWD}/docker/nginx/ssl:/ssl" alpine sh -c "apk add --no-cache openssl && openssl genrsa -out /ssl/key.pem 2048 && openssl req -new -key /ssl/key.pem -out /ssl/cert.csr -subj '/C=CN/ST=Shanghai/L=Shanghai/O=CloudControl/CN=localhost' && openssl x509 -req -days 365 -in /ssl/cert.csr -signkey /ssl/key.pem -out /ssl/cert.pem && rm /ssl/cert.csr"
```

### 健康检查失败

**问题**: 服务启动时间过长

**解决**: 增加 `start_period` 时间，或检查服务日志：
```bash
docker logs <容器名> -f
```

---

## 📚 相关文档

- [环境配置指南](SETUP_GUIDE.md)
- [数据库配置文档](DATABASE_README.md)
- [部署文档](DOCKER_DEPLOYMENT.md)
- [项目 README](README.md)

