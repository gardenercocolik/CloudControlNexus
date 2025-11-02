# PgAdmin 使用指南

## 📋 为什么 `.\setup.ps1` 后 PgAdmin 没有启动？

**这是正常的！** PgAdmin 配置了 `profiles: - dev`，这意味着它只在开发环境启用。

### 原因说明

在 `docker-compose.yml` 中，PgAdmin 服务配置了：

```yaml
pgadmin:
  # ... 其他配置 ...
  profiles:
    - dev  # 仅在 dev profile 时启用
```

当您运行 `docker-compose up -d`（不带 `--profile dev`）时，只有默认服务会启动：
- ✅ postgres
- ✅ redis  
- ✅ backend
- ✅ frontend
- ✅ nginx
- ❌ pgadmin（需要 `--profile dev` 才会启动）

### 如何启动 PgAdmin

#### 方法 1: 使用开发环境配置（推荐）

```powershell
# 启动所有服务（包含 PgAdmin）
docker-compose --profile dev up -d

# 或只启动 PgAdmin
docker-compose --profile dev up -d pgadmin
```

#### 方法 2: 使用 setup.ps1 的开发模式

```powershell
# 使用开发环境配置启动
.\setup.ps1 -Profile development

# 或简写
.\setup.ps1 -Profile dev
```

---

## ✅ PgAdmin 能否管理 Docker 中的 PostgreSQL？

**完全可以！** 这正是 PgAdmin 的设计用途。

### 连接原理

1. **同一 Docker 网络**
   - PgAdmin 和 PostgreSQL 都在 `cloud-control-network` 网络中
   - 容器之间可以通过服务名互相访问

2. **网络连接**
   ```
   cloud-control-network (Docker Bridge Network)
   ├── postgres (postgres:5432)
   ├── redis (redis:6379)
   ├── backend (backend:8080)
   ├── frontend (frontend:80)
   ├── nginx (nginx:443)
   └── pgadmin (pgadmin:80)
   ```

3. **服务发现**
   - PgAdmin 可以通过服务名 `postgres` 直接访问 PostgreSQL 容器
   - 不需要使用 `localhost` 或 IP 地址

### 连接配置步骤

#### 1. 访问 PgAdmin

打开浏览器访问: http://localhost:5050

#### 2. 登录

- **邮箱**: `admin@cloudcontrol.com`
- **密码**: `admin`

#### 3. 添加服务器连接

登录后，添加 PostgreSQL 服务器：

1. **右键 "Servers"** → **"Register"** → **"Server"**

2. **General 标签页**:
   - **Name**: `CloudControl Nexus`（任意名称）

3. **Connection 标签页**（重要！）:
   ```
   Host name/address: postgres        ← Docker 服务名，不是 localhost！
   Port: 5432
   Maintenance database: cloud_control_nexus
   Username: nexus_user
   Password: nexus_password
   ```
   
   ⚠️ **关键**: 使用 `postgres` 作为主机名，因为这是 Docker Compose 中的服务名。

4. **点击 "Save"**

#### 4. 验证连接

连接成功后，您应该能看到：
- ✅ `cloud_control_nexus` 数据库
- ✅ `public` schema
- ✅ 所有表（users, roles, terminals, media_files 等）

---

## 🔍 验证连接

### 方法 1: 从 PgAdmin 中测试

在 PgAdmin 的 Query Tool 中执行：

```sql
-- 查看所有表
SELECT table_name 
FROM information_schema.tables 
WHERE table_schema = 'public';

-- 查看用户表数据
SELECT * FROM users;

-- 查看数据库版本
SELECT version();
```

### 方法 2: 检查网络连接

```powershell
# 检查 pgadmin 容器能否访问 postgres
docker exec cloud-control-nexus-pgadmin ping -c 2 postgres

# 检查网络中的容器
docker network inspect cloudcontrolnexus_cloud-control-network
```

### 方法 3: 查看容器日志

```powershell
# 查看 PgAdmin 日志
docker logs cloud-control-nexus-pgadmin

# 查看 PostgreSQL 日志
docker logs cloud-control-nexus-postgres
```

---

## 🎯 常见问题

### Q1: 为什么连接时提示 "Connection refused"？

**A**: 检查以下几点：
1. ✅ PostgreSQL 容器是否运行：`docker-compose ps postgres`
2. ✅ 是否使用了正确的服务名 `postgres`（不是 `localhost`）
3. ✅ 端口是否正确：`5432`
4. ✅ 用户名和密码是否正确

### Q2: 能否从宿主机连接 PostgreSQL？

**可以！** PostgreSQL 端口已映射到宿主机：

```powershell
# 使用 psql 连接（需要安装 PostgreSQL 客户端）
psql -h localhost -p 5432 -U nexus_user -d cloud_control_nexus

# 或使用其他数据库工具
# 主机: localhost
# 端口: 5432
# 数据库: cloud_control_nexus
# 用户名: nexus_user
# 密码: nexus_password
```

### Q3: PgAdmin 连接时使用 localhost 还是 postgres？

**在 PgAdmin 中应该使用 `postgres`**（Docker 服务名）

原因：
- PgAdmin 运行在 Docker 容器中
- 容器内访问其他容器应该使用 Docker 服务名
- `localhost` 在容器内指向容器自身，不是 PostgreSQL

### Q4: 如何从宿主机使用其他工具连接？

如果使用 DBeaver、DataGrip 等工具（运行在宿主机上），应该使用：
- **主机**: `localhost`
- **端口**: `5432`
- **数据库**: `cloud_control_nexus`
- **用户名**: `nexus_user`
- **密码**: `nexus_password`

---

## 📝 快速参考

### 启动 PgAdmin

```powershell
# 方法 1: 使用 profile
docker-compose --profile dev up -d pgadmin

# 方法 2: 使用开发模式脚本
.\setup.ps1 -Profile dev
```

### 访问信息

- **PgAdmin URL**: http://localhost:5050
- **登录邮箱**: `admin@cloudcontrol.com`
- **登录密码**: `admin`

### 数据库连接信息（在 PgAdmin 中使用）

- **主机**: `postgres` ⚠️ 使用 Docker 服务名
- **端口**: `5432`
- **数据库**: `cloud_control_nexus`
- **用户名**: `nexus_user`
- **密码**: `nexus_password`

### 停止 PgAdmin

```powershell
# 停止 PgAdmin 容器
docker-compose stop pgadmin

# 或删除容器
docker-compose --profile dev down pgadmin
```

---

## 🎉 总结

1. ✅ **PgAdmin 未启动是正常的** - 它只在开发环境启用
2. ✅ **完全可以管理 Docker 中的 PostgreSQL** - 它们在同一网络中
3. ✅ **使用 `postgres` 作为主机名** - 这是 Docker 服务名
4. ✅ **端口映射让宿主机也能访问** - 可使用其他数据库工具

现在您可以启动 PgAdmin 并开始管理您的 PostgreSQL 数据库了！

