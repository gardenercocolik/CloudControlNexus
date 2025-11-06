# CloudControl Nexus Docker 容器化部署指南

## ✅ 三个错误的修正

### 错误1: 本地运行 → Docker容器运行 ✅
- ❌ 之前：使用 `mvn spring-boot:run` 和 `npm run dev` 本地运行
- ✅ 现在：使用 `docker-compose up -d` 容器化运行

### 错误2: old/frontend → frontend/ ✅
- ❌ 之前：在 `old/frontend/` 目录修改
- ✅ 现在：迁移到根目录 `frontend/` 目录

### 错误3: localhost:5173 → localhost ✅
- ❌ 之前：访问 `http://localhost:5173` (Vite开发服务器)
- ✅ 现在：访问 `http://localhost` (Nginx容器80端口)

---

## 🚀 正确的启动方式

### 一键启动所有服务

```powershell
# 在项目根目录执行
docker-compose up -d --build
```

**这一条命令会启动：**
1. ✅ PostgreSQL 数据库 (5432端口)
2. ✅ Redis 缓存 (6379端口)
3. ✅ Spring Boot 后端 (8080端口)
4. ✅ Vue 前端 + Nginx (80端口)
5. ✅ Nginx 反向代理 (443端口 HTTPS)
6. ✅ pgAdmin 数据库管理 (5050端口)

---

## 🌐 正确的访问地址

| 服务 | 地址 | 说明 |
|------|------|------|
| **前端应用** | http://localhost | ✅ 80端口（Nginx） |
| **后端API** | http://localhost:8080/api | Spring Boot |
| **HTTPS** | https://localhost | 443端口（Nginx SSL） |
| **pgAdmin** | http://localhost:5050 | 数据库管理 |
| **PostgreSQL** | localhost:5432 | 数据库（仅内部） |
| **Redis** | localhost:6379 | 缓存（仅内部） |

---

## 📋 容器列表

```bash
docker ps
```

应该看到以下容器：
- `cloud-control-nexus-nginx` - Nginx反向代理
- `cloud-control-nexus-frontend` - 前端应用
- `cloud-control-nexus-backend` - 后端应用
- `cloud-control-nexus-postgres` - PostgreSQL数据库
- `cloud-control-nexus-redis` - Redis缓存
- `cloud-control-nexus-pgadmin` - 数据库管理（开发环境）

---

## 🔧 容器化架构

```
┌─────────────────────────────────────────┐
│  Nginx (443端口 - HTTPS)                │
│  反向代理和SSL终止                       │
└──────────────┬──────────────────────────┘
               │
    ┌──────────┴──────────┐
    │                     │
┌───▼──────┐      ┌───────▼────────┐
│ Frontend │      │ Backend API    │
│ (Nginx)  │      │ (Spring Boot)  │
│ 80端口   │      │ 8080端口       │
└──────────┘      └───┬────────┬───┘
                      │        │
                ┌─────▼───┐  ┌─▼──────┐
                │PostgreSQL│ │ Redis  │
                │5432端口 │  │6379端口│
                └──────────┘  └────────┘
```

---

## 🛠️ 常用命令

### 启动服务
```powershell
# 启动所有容器
docker-compose up -d

# 启动并重新构建
docker-compose up -d --build

# 仅启动特定服务
docker-compose up -d postgres redis backend
```

### 停止服务
```powershell
# 停止所有容器
docker-compose down

# 停止但保留数据
docker-compose stop

# 停止并删除数据卷
docker-compose down -v
```

### 查看日志
```powershell
# 查看所有容器日志
docker-compose logs

# 查看特定容器日志
docker-compose logs backend
docker-compose logs frontend

# 实时跟踪日志
docker-compose logs -f backend
```

### 重启服务
```powershell
# 重启所有容器
docker-compose restart

# 重启特定容器
docker-compose restart backend
docker-compose restart frontend
```

### 进入容器
```powershell
# 进入后端容器
docker exec -it cloud-control-nexus-backend sh

# 进入数据库容器
docker exec -it cloud-control-nexus-postgres psql -U nexus_user -d cloud_control_nexus

# 进入前端容器
docker exec -it cloud-control-nexus-frontend sh
```

---

## 📊 数据持久化

### 数据卷
- `postgres_data` - PostgreSQL数据
- `redis_data` - Redis数据
- `pgadmin_data` - pgAdmin配置
- `nginx_logs` - Nginx日志

### 本地挂载
- `./logs` → 后端日志
- `./uploads` → 文件上传
- `./docker/postgres/init` → 数据库初始化脚本

---

## 🐛 故障排查

### 1. 容器无法启动

```powershell
# 查看容器日志
docker-compose logs backend

# 检查健康状态
docker ps
```

### 2. 端口被占用

```powershell
# 查找占用8080端口的进程
netstat -ano | findstr :8080

# 停止进程或修改docker-compose.yml中的端口映射
```

### 3. 数据库连接失败

```powershell
# 检查PostgreSQL健康状态
docker exec cloud-control-nexus-postgres pg_isready -U nexus_user

# 重启数据库容器
docker-compose restart postgres
```

### 4. 前端无法访问后端

- 检查 `frontend/.env` 文件
- 容器内API地址应为: `http://backend:8080/api`
- 浏览器访问API: `http://localhost:8080/api`

---

## 🔄 更新部署

### 更新后端代码
```powershell
# 1. 修改Java代码
# 2. 重新构建并启动后端容器
docker-compose up -d --build backend
```

### 更新前端代码
```powershell
# 1. 修改Vue代码
# 2. 重新构建并启动前端容器
docker-compose up -d --build frontend
```

### 数据库迁移
```powershell
# Flyway会在后端容器启动时自动执行迁移
# 查看迁移历史
docker exec cloud-control-nexus-postgres psql -U nexus_user -d cloud_control_nexus -c "SELECT version, description FROM flyway_schema_history ORDER BY installed_rank;"
```

---

## 📝 环境变量

### 后端环境变量 (docker-compose.yml)
```yaml
environment:
  - SPRING_PROFILES_ACTIVE=production
  - SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/cloud_control_nexus
  - SPRING_DATASOURCE_USERNAME=nexus_user
  - SPRING_DATASOURCE_PASSWORD=nexus_password
  - SPRING_DATA_REDIS_HOST=redis
  - SPRING_DATA_REDIS_PORT=6379
  - JAVA_OPTS=-Xms512m -Xmx1g -XX:+UseG1GC
```

### 前端环境变量
前端在构建时会将API地址编译进去，无需运行时配置。

---

## 🎯 生产环境部署

### 使用生产配置
```powershell
# 使用生产环境配置启动
docker-compose -f docker-compose.yml -f docker-compose.prod.yml up -d
```

### SSL证书配置
```powershell
# 生成SSL证书（开发环境）
cd docker/nginx
./generate-ssl.sh

# 生产环境：使用Let's Encrypt或购买证书
# 将证书放置在 docker/nginx/ssl/ 目录
```

---

## ✅ 验证清单

- [ ] 所有6个容器都在运行
- [ ] `http://localhost` 可以访问前端
- [ ] `http://localhost:8080/api/commands/types` 返回指令类型
- [ ] 可以使用admin/admin123456登录
- [ ] 数据库包含users, terminals, commands等表
- [ ] pgAdmin可以连接到PostgreSQL

---

## 📞 需要帮助？

查看相关文档：
- `docs/DEPLOYMENT_GUIDE.md` - 完整部署指南
- `docs/API_USER_GUIDE.md` - 用户API文档
- `docs/API_TERMINAL_GUIDE.md` - 终端API文档
- `docs/API_COMMAND_GUIDE.md` - 指令API文档

---

**版本**: v1.0.0  
**更新时间**: 2025-11-05  
**维护团队**: CloudControl Team

