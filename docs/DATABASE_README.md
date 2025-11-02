# 数据库配置指南

## PostgreSQL 配置详解

### 连接配置

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/cloud_control_nexus
    username: nexus_user
    password: nexus_password
    driver-class-name: org.postgresql.Driver
```

### HikariCP 连接池配置

#### 连接池大小
- `maximum-pool-size`: 最大连接数 (默认: 20)
- `minimum-idle`: 最小空闲连接数 (默认: 5)

#### 超时配置
- `connection-timeout`: 连接超时时间 (默认: 30000ms)
- `idle-timeout`: 空闲连接回收时间 (默认: 600000ms)
- `max-lifetime`: 连接最大生命周期 (默认: 1800000ms)
- `validation-timeout`: 连接验证超时 (默认: 5000ms)
- `leak-detection-threshold`: 连接泄漏检测阈值 (默认: 60000ms)

#### 连接测试
- `connection-test-query`: 连接测试查询 (默认: SELECT 1)
- `connection-init-sql`: 连接初始化SQL

#### 性能优化参数
- `cachePrepStmts`: 缓存预编译语句
- `useServerPrepStmts`: 使用服务端预编译语句
- `rewriteBatchedStatements`: 重写批量语句
- `cacheResultSetMetadata`: 缓存结果集元数据
- `maintainTimeStats`: 维护时间统计

### JPA/Hibernate 配置

#### 数据库策略
- `ddl-auto: validate`: 验证数据库结构与实体映射是否一致
- `database: postgresql`: 指定PostgreSQL数据库
- `database-platform: org.hibernate.dialect.PostgreSQLDialect`: PostgreSQL方言

#### 性能优化
- `show-sql: false`: 生产环境关闭SQL日志输出
- `format-sql: true`: 格式化SQL输出(开发环境)
- `order_inserts: true`: 优化插入顺序
- `order_updates: true`: 优化更新顺序
- `batch_size: 20`: 批量处理大小

#### 缓存配置
- `use_second_level_cache: false`: 禁用二级缓存
- `use_query_cache: false`: 禁用查询缓存
- `default_batch_fetch_size: 16`: 批量获取大小

### Flyway 数据库迁移

#### 基本配置
```yaml
flyway:
  enabled: true
  baseline-on-migrate: true
  locations: classpath:db/migration
  validate-on-migrate: true
  encoding: UTF-8
```

#### 迁移脚本命名规范
- `V{版本}__{描述}.sql`
- 例如: `V1__Create_Users_and_Roles_Tables.sql`

#### 脚本位置
- `src/main/resources/db/migration/`: 迁移脚本目录

### 数据库表结构

#### 用户和角色表 (V1)
- `users`: 用户表
- `roles`: 角色表
- `user_roles`: 用户角色关联表

#### 终端管理表 (V2)
- `terminals`: 终端信息表
- `terminal_logs`: 终端日志表
- `terminal_configs`: 终端配置表

#### 媒体和节目表 (V3)
- `media_files`: 媒体文件表
- `programs`: 节目表
- `program_media`: 节目媒体关联表
- `schedules`: 排程表
- `commands`: 命令表

### Docker 环境部署

#### 使用 Docker Compose 启动

```bash
# 启动所有服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs postgres
docker-compose logs redis

# 停止服务
docker-compose down
```

#### 数据库连接信息
- **主机**: localhost
- **端口**: 5432
- **数据库**: cloud_control_nexus
- **用户名**: nexus_user
- **密码**: nexus_password

#### PgAdmin 管理界面
- **URL**: http://localhost:5050
- **邮箱**: admin@cloudcontrol.com
- **密码**: admin

### 数据库监控

#### 健康检查端点
```bash
# 应用健康检查
curl http://localhost:8080/api/actuator/health

# 数据库健康检查
curl http://localhost:8080/api/actuator/health/db

# 应用指标
curl http://localhost:8080/api/actuator/metrics
```

#### 连接池监控
访问 `http://localhost:8080/api/actuator/metrics/hikaricp.connections` 查看连接池状态

### 开发环境配置

#### 1. 安装 PostgreSQL
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install postgresql postgresql-contrib

# CentOS/RHEL
sudo yum install postgresql-server postgresql-contrib
sudo postgresql-setup initdb
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

#### 2. 创建数据库和用户
```sql
-- 连接到PostgreSQL
sudo -u postgres psql

-- 创建数据库
CREATE DATABASE cloud_control_nexus;

-- 创建用户
CREATE USER nexus_user WITH PASSWORD 'nexus_password';

-- 授予权限
GRANT ALL PRIVILEGES ON DATABASE cloud_control_nexus TO nexus_user;

-- 退出
\q
```

#### 3. 运行应用
```bash
# 运行数据库迁移
mvn flyway:migrate

# 启动应用
mvn spring-boot:run
```

### 生产环境配置建议

#### 1. 数据库连接优化
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 50
      minimum-idle: 10
      connection-timeout: 60000
      idle-timeout: 300000
      max-lifetime: 3600000
      leak-detection-threshold: 300000
```

#### 2. 数据库参数调优
```sql
-- 增加最大连接数
ALTER SYSTEM SET max_connections = 100;

-- 调整共享缓冲区
ALTER SYSTEM SET shared_buffers = 256MB;

-- 调整工作内存
ALTER SYSTEM SET work_mem = 4MB;

-- 调整维护工作内存
ALTER SYSTEM SET maintenance_work_mem = 64MB;

-- 调整检查点
ALTER SYSTEM SET checkpoint_completion_target = 0.9;

-- 调整WAL缓冲区
ALTER SYSTEM SET wal_buffers = 16MB;

-- 重新加载配置
SELECT pg_reload_conf();
```

#### 3. 索引优化
```sql
-- 用户表索引
CREATE INDEX CONCURRENTLY idx_users_email ON users(email);
CREATE INDEX CONCURRENTLY idx_users_username ON users(username);

-- 终端表索引
CREATE INDEX CONCURRENTLY idx_terminals_status_last_heartbeat ON terminals(status, last_heartbeat);

-- 命令表索引
CREATE INDEX CONCURRENTLY idx_commands_status_created_at ON commands(status, created_at);
```

### 故障排除

#### 连接问题
1. 检查数据库服务是否启动
2. 验证连接参数是否正确
3. 检查防火墙设置
4. 查看数据库日志

#### 迁移问题
1. 检查迁移脚本语法
2. 验证数据库版本兼容性
3. 查看Flyway迁移日志
4. 手动执行迁移脚本测试

#### 性能问题
1. 检查连接池配置
2. 分析慢查询日志
3. 优化数据库索引
4. 调整应用配置参数

### 备份和恢复

#### 数据库备份
```bash
# 使用pg_dump备份
pg_dump -h localhost -U nexus_user -d cloud_control_nexus -F c -f backup_$(date +%Y%m%d_%H%M%S).sql

# 压缩备份
pg_dump -h localhost -U nexus_user -d cloud_control_nexus -F c | gzip > backup_$(date +%Y%m%d_%H%M%S).sql.gz
```

#### 数据库恢复
```bash
# 恢复数据库
pg_restore -h localhost -U nexus_user -d cloud_control_nexus backup_20240101_120000.sql

# 从压缩文件恢复
gunzip -c backup_20240101_120000.sql.gz | psql -h localhost -U nexus_user -d cloud_control_nexus
```

### 安全建议

1. **生产环境密码**: 修改默认密码，使用强密码
2. **网络安全**: 配置数据库只允许内网访问
3. **用户权限**: 使用最小权限原则
4. **数据加密**: 敏感数据字段加密存储
5. **审计日志**: 启用数据库审计功能
6. **定期备份**: 建立自动化备份机制

### 监控指标

#### 连接池指标
- 活跃连接数
- 空闲连接数
- 连接创建次数
- 连接销毁次数
- 连接获取时间

#### 数据库性能指标
- 查询执行时间
- 连接使用率
- 缓存命中率
- 死锁发生次数
- 慢查询统计

#### 应用层指标
- 数据库操作耗时
- 事务提交/回滚次数
- 连接获取等待时间
- 数据库异常统计
