# Redis 和 PostgreSQL 数据存储位置说明

## 📍 数据存储位置

### 当前配置（Docker Volumes）

您的项目中，Redis 和 PostgreSQL 的数据文件存储在 **Docker Volumes** 中，而不是直接映射到主机目录。

#### PostgreSQL 数据存储

**Volume 名称**: `cloudcontrolnexus_postgres_data`

**容器内路径**: `/var/lib/postgresql/data`

**Docker 主机路径**:
- **Linux**: `/var/lib/docker/volumes/cloudcontrolnexus_postgres_data/_data`
- **Windows (Docker Desktop)**: 
  - WSL2 后端: `\\wsl$\docker-desktop-data\data\docker\volumes\cloudcontrolnexus_postgres_data\_data`
  - Hyper-V 后端: `C:\ProgramData\docker\volumes\cloudcontrolnexus_postgres_data\_data`

**配置位置** (`docker-compose.yml`):
```yaml
postgres:
  volumes:
    - postgres_data:/var/lib/postgresql/data
```

#### Redis 数据存储

**Volume 名称**: `cloudcontrolnexus_redis_data`

**容器内路径**: `/data`

**Docker 主机路径**:
- **Linux**: `/var/lib/docker/volumes/cloudcontrolnexus_redis_data/_data`
- **Windows (Docker Desktop)**:
  - WSL2 后端: `\\wsl$\docker-desktop-data\data\docker\volumes\cloudcontrolnexus_redis_data\_data`
  - Hyper-V 后端: `C:\ProgramData\docker\volumes\cloudcontrolnexus_redis_data\_data`

**配置位置** (`docker-compose.yml`):
```yaml
redis:
  volumes:
    - redis_data:/data
```

## 🔍 如何查看数据存储位置

### 方法 1: 使用 Docker 命令

```powershell
# 查看 PostgreSQL Volume 信息
docker volume inspect cloudcontrolnexus_postgres_data

# 查看 Redis Volume 信息
docker volume inspect cloudcontrolnexus_redis_data

# 列出所有 volumes
docker volume ls | Select-String "cloudcontrol"
```

### 方法 2: 在容器内查看

```powershell
# PostgreSQL 数据目录
docker exec cloud-control-nexus-postgres ls -la /var/lib/postgresql/data

# Redis 数据目录
docker exec cloud-control-nexus-redis ls -la /data

# 查看数据大小
docker exec cloud-control-nexus-postgres du -sh /var/lib/postgresql/data
docker exec cloud-control-nexus-redis du -sh /data
```

### 方法 3: Windows 上访问 WSL2 路径

如果使用 WSL2 后端，可以通过以下方式访问：

1. 在文件资源管理器中输入：`\\wsl$\docker-desktop-data`
2. 导航到：`data\docker\volumes\cloudcontrolnexus_postgres_data\_data`
3. 或导航到：`data\docker\volumes\cloudcontrolnexus_redis_data\_data`

**注意**: 直接修改这些文件可能导致数据损坏，建议使用 Docker 命令或数据库工具访问。

## 📊 数据文件说明

### PostgreSQL 数据文件

PostgreSQL 在 `/var/lib/postgresql/data` 中存储：

```
/var/lib/postgresql/data/
├── base/              # 数据库文件
├── global/            # 全局系统表
├── pg_wal/            # WAL 日志（Write-Ahead Logging）
├── pg_tblspc/         # 表空间
├── pg_stat/           # 统计信息
├── postgresql.conf    # PostgreSQL 配置
├── pg_hba.conf        # 客户端认证配置
└── ...
```

### Redis 数据文件

Redis 在 `/data` 中存储：

```
/data/
├── appendonly.aof     # AOF 持久化文件（如果启用）
└── dump.rdb           # RDB 快照文件（如果启用）
```

**当前配置**: Redis 启用了 `appendonly yes`，所以主要使用 AOF 文件。

## 🔄 数据持久化方案对比

### 当前方案：Docker Volumes（推荐用于生产）

**优点**:
- ✅ 数据独立于容器生命周期
- ✅ Docker 自动管理存储位置
- ✅ 跨平台兼容性好
- ✅ 便于备份和迁移（使用 `docker volume` 命令）
- ✅ 性能较好（Docker 优化）

**缺点**:
- ⚠️ 访问路径不够直观
- ⚠️ 需要 Docker 命令才能访问

### 替代方案：Bind Mount（直接映射到主机目录）

如果您希望数据直接存储在项目目录中，可以修改 `docker-compose.yml`:

```yaml
# PostgreSQL - 改为 bind mount
postgres:
  volumes:
    - ./data/postgres:/var/lib/postgresql/data  # 改为 bind mount
    - ./docker/postgres/init:/docker-entrypoint-initdb.d

# Redis - 改为 bind mount
redis:
  volumes:
    - ./data/redis:/data  # 改为 bind mount
```

**优点**:
- ✅ 数据位置直观（在项目目录中）
- ✅ 可以直接访问文件
- ✅ 备份更方便（直接复制目录）

**缺点**:
- ⚠️ 需要手动创建目录
- ⚠️ 权限问题（需要确保目录权限正确）
- ⚠️ 跨平台兼容性较差（Windows/Linux 路径差异）

## 💾 数据备份和恢复

### PostgreSQL 备份

```powershell
# 备份数据库
docker exec cloud-control-nexus-postgres pg_dump -U nexus_user cloud_control_nexus > backup_$(Get-Date -Format "yyyyMMdd_HHmmss").sql

# 恢复数据库
docker exec -i cloud-control-nexus-postgres psql -U nexus_user cloud_control_nexus < backup.sql

# 备份整个数据目录（停止容器后）
docker stop cloud-control-nexus-postgres
docker run --rm -v cloudcontrolnexus_postgres_data:/data -v ${PWD}:/backup alpine tar czf /backup/postgres_backup.tar.gz /data
docker start cloud-control-nexus-postgres
```

### Redis 备份

```powershell
# 创建 Redis 快照
docker exec cloud-control-nexus-redis redis-cli BGSAVE

# 复制 AOF 文件
docker cp cloud-control-nexus-redis:/data/appendonly.aof ./redis_backup.aof

# 复制 RDB 文件（如果存在）
docker cp cloud-control-nexus-redis:/data/dump.rdb ./redis_backup.rdb

# 备份整个数据目录（停止容器后）
docker stop cloud-control-nexus-redis
docker run --rm -v cloudcontrolnexus_redis_data:/data -v ${PWD}:/backup alpine tar czf /backup/redis_backup.tar.gz /data
docker start cloud-control-nexus-redis
```

## 🔧 迁移到 Bind Mount（可选）

如果您想将数据迁移到项目目录，可以按以下步骤操作：

### 步骤 1: 创建数据目录

```powershell
# 创建目录
mkdir -p data/postgres
mkdir -p data/redis

# 设置权限（Linux/Mac）
chmod -R 755 data/
```

### 步骤 2: 停止容器并备份数据

```powershell
# 停止容器
docker-compose stop postgres redis

# 备份数据
docker run --rm -v cloudcontrolnexus_postgres_data:/source -v ${PWD}/data/postgres:/target alpine sh -c "cp -r /source/* /target/"
docker run --rm -v cloudcontrolnexus_redis_data:/source -v ${PWD}/data/redis:/target alpine sh -c "cp -r /source/* /target/"
```

### 步骤 3: 修改 docker-compose.yml

```yaml
postgres:
  volumes:
    - ./data/postgres:/var/lib/postgresql/data  # 改为 bind mount
    - ./docker/postgres/init:/docker-entrypoint-initdb.d

redis:
  volumes:
    - ./data/redis:/data  # 改为 bind mount
```

### 步骤 4: 更新 .gitignore

确保 `data/` 目录被忽略：

```gitignore
# 数据目录（不提交数据库文件）
data/postgres/
data/redis/
```

### 步骤 5: 删除旧 Volume（可选）

```powershell
# 启动新容器验证数据正常后，删除旧 volume
docker volume rm cloudcontrolnexus_postgres_data cloudcontrolnexus_redis_data
```

## 📝 当前项目数据位置总结

| 服务 | Volume 名称 | 容器内路径 | Docker 主机路径（Windows） |
|------|------------|-----------|---------------------------|
| PostgreSQL | `cloudcontrolnexus_postgres_data` | `/var/lib/postgresql/data` | `\\wsl$\docker-desktop-data\data\docker\volumes\cloudcontrolnexus_postgres_data\_data` |
| Redis | `cloudcontrolnexus_redis_data` | `/data` | `\\wsl$\docker-desktop-data\data\docker\volumes\cloudcontrolnexus_redis_data\_data` |
| PgAdmin | `cloudcontrolnexus_pgadmin_data` | `/var/lib/pgadmin` | `\\wsl$\docker-desktop-data\data\docker\volumes\cloudcontrolnexus_pgadmin_data\_data` |
| Nginx 日志 | `cloudcontrolnexus_nginx_logs` | `/var/log/nginx` | `\\wsl$\docker-desktop-data\data\docker\volumes\cloudcontrolnexus_nginx_logs\_data` |

## ✅ 建议

### 当前方案（Docker Volumes）适合：

- ✅ 生产环境部署
- ✅ 数据安全性要求高
- ✅ 需要 Docker 自动管理存储

### Bind Mount 方案适合：

- ✅ 开发环境（需要直接访问数据文件）
- ✅ 频繁备份和恢复
- ✅ 需要版本控制数据（不推荐用于生产）

**推荐**: 保持当前的 Docker Volumes 方案，使用 Docker 命令进行备份和恢复操作。

