# CloudControl Nexus 部署和使用指南

## 🎯 项目概述

CloudControl Nexus 是一个播控终端管理系统，提供用户管理、终端设备管理、指令下发等核心功能。

**技术栈**:
- **后端**: Spring Boot 3 + PostgreSQL + Redis + JWT
- **前端**: Vue 3 + TypeScript + Element Plus + Vite

---

## 📦 已完成的模块

### 后端模块

1. **User模块** - 用户认证与管理
   - 用户注册、登录（JWT）
   - 用户CRUD操作
   - 角色权限管理（MANAGER, EDITOR, OPERATOR）
   - 密码重置、状态切换

2. **Terminal模块** - 终端设备管理
   - 终端注册、登录
   - 心跳监控（5分钟在线判断）
   - GPS定位支持
   - 设备参数管理（亮度、音量、色温等）
   - 终端分组（支持层级结构）

3. **Command模块** - 指令管理
   - 19种指令类型
   - 指令创建、批量发送
   - 指令执行、取消
   - 执行结果记录

### 前端页面

1. **用户管理** - `UserManagement.vue`
2. **终端列表** - `TerminalList.vue`
3. **终端详情** - `TerminalDetail.vue`
4. **终端组管理** - `TerminalGroups.vue`
5. **发送指令** - `CommandSend.vue`
6. **指令历史** - `CommandHistory.vue`
7. **指令详情** - `CommandDetail.vue`

---

## 🚀 快速启动

### 前置要求

- Docker Desktop
- Java 17+
- Maven 3.6+
- Node.js 18+ (前端需要)

### 1. 启动Docker容器

```powershell
# 进入docker目录
cd docker

# 启动所有容器
docker-compose up -d

# 验证容器状态
docker ps
```

**预期输出**: PostgreSQL、Redis、pgAdmin 容器都在运行

### 2. 启动后端服务

```powershell
# 回到项目根目录
cd ..

# 清理并编译
mvn clean compile -DskipTests

# 启动Spring Boot应用
mvn spring-boot:run
```

**预期输出**: 
- 应用启动在 8080 端口
- Flyway自动执行数据库迁移（V1-V5）
- 日志显示 "Started CloudControlNexusApplication"

### 3. 启动前端服务

```powershell
# 进入前端目录
cd old/frontend

# 安装依赖（首次运行）
npm install

# 创建.env文件
echo "VITE_API_BASE_URL=http://localhost:8080/api" > .env

# 启动开发服务器
npm run dev
```

**预期输出**: 
- 前端运行在 5173 端口
- 控制台显示 "Local: http://localhost:5173"

---

## 🌐 访问地址

| 服务 | 地址 | 说明 |
|------|------|------|
| **前端应用** | http://localhost:5173 | Vue 3 + Element Plus |
| **后端API** | http://localhost:8080/api | Spring Boot REST API |
| **pgAdmin** | http://localhost:5050 | PostgreSQL管理工具 |
| **PostgreSQL** | localhost:5432 | 数据库（仅本地访问）|
| **Redis** | localhost:6379 | 缓存（仅本地访问）|

---

## 🔑 默认账号

### 系统管理员

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123456 | MANAGER |
| testadmin | testadmin123 | MANAGER |
| editor1 | editor123456 | EDITOR |

### pgAdmin数据库管理

- 邮箱: `admin@cloudcontrol.com`
- 密码: `admin123`

### 数据库连接

- 主机: `localhost`
- 端口: `5432`
- 数据库: `cloud_control_nexus`
- 用户: `nexus_user`
- 密码: `nexus_password`

---

## 📚 API文档

详细的API文档请参考：

1. **用户模块**: `docs/API_USER_GUIDE.md`
2. **终端模块**: `docs/API_TERMINAL_GUIDE.md`
3. **指令模块**: `docs/API_COMMAND_GUIDE.md`
4. **前端集成**: `old/frontend/FRONTEND_INTEGRATION_GUIDE.md`

---

## 🧪 功能测试

### 用户管理测试

1. **登录系统**
   ```
   访问: http://localhost:5173/login
   用户名: admin
   密码: admin123456
   ```

2. **用户管理**
   - 访问: `/system/users`
   - 功能: 查看、添加、编辑、删除用户
   - 权限: 需要MANAGER角色

### 终端管理测试

1. **终端列表**
   - 访问: `/terminal`
   - 查看5个测试终端
   - 实时在线/离线状态
   - 测试搜索和筛选功能

2. **终端组管理**
   - 访问: `/terminal/groups`
   - 查看4个终端组
   - 测试创建、编辑、删除

### 指令管理测试

1. **发送指令**
   - 访问: `/command/send`
   - 选择终端和指令类型
   - 测试单条/批量发送

2. **指令历史**
   - 访问: `/command/history`
   - 查看14条历史指令
   - 测试筛选和分页

---

## 🔧 开发调试

### 后端调试

```powershell
# 查看后端日志
# 日志会实时显示在运行mvn spring-boot:run的终端中

# 查看数据库数据
docker exec -it cloud-control-nexus-postgres psql -U nexus_user -d cloud_control_nexus

# 常用SQL
\dt                          # 查看所有表
SELECT * FROM users;         # 查看用户
SELECT * FROM terminals;     # 查看终端
SELECT * FROM commands;      # 查看指令
```

### 前端调试

```powershell
# 查看前端日志
# 日志会显示在运行npm run dev的终端中

# 浏览器开发者工具
# F12 -> Console: 查看控制台日志
# F12 -> Network: 查看API请求/响应
```

### API测试

```powershell
# 测试用户登录
$auth = Invoke-RestMethod -Uri "http://localhost:8080/api/users/auth/login" `
  -Method Post -ContentType "application/json" `
  -Body '{"log":"admin","pwd":"admin123456"}'

# 获取Token
$token = $auth.data.token

# 测试终端API
$headers = @{"Authorization" = "Bearer $token"}
Invoke-RestMethod -Uri "http://localhost:8080/api/terminals" -Headers $headers
```

---

## 🐛 常见问题

### 1. 端口被占用

**错误**: `Bind for 0.0.0.0:8080 failed: port is already allocated`

**解决方案**:
```powershell
# 查找占用端口的进程
netstat -ano | findstr :8080

# 停止占用的进程
Stop-Process -Id <PID> -Force

# 或重启相关服务
docker-compose down
docker-compose up -d
```

### 2. 数据库连接失败

**错误**: `Connection refused` 或 `Unknown database`

**解决方案**:
```powershell
# 检查容器状态
docker ps

# 重启PostgreSQL容器
docker restart cloud-control-nexus-postgres

# 等待5秒后验证
Start-Sleep -Seconds 5
docker exec cloud-control-nexus-postgres pg_isready -U nexus_user
```

### 3. 前端无法连接后端

**错误**: 网络错误或CORS错误

**解决方案**:
```powershell
# 1. 检查.env配置
cat old/frontend/.env

# 2. 确保后端在运行
curl http://localhost:8080/api/commands/types

# 3. 后端已配置CORS允许所有源（开发环境）
```

### 4. JWT Token过期

**错误**: 401 Unauthorized

**解决方案**:
- 浏览器清除localStorage重新登录
- 或调用刷新Token接口

---

## 📊 数据库管理

### 使用pgAdmin

1. 访问: http://localhost:5050
2. 登录: `admin@cloudcontrol.com` / `admin123`
3. 添加服务器:
   - 名称: CloudControl Nexus
   - 主机: `postgres` (Docker内部网络)
   - 端口: `5432`
   - 数据库: `cloud_control_nexus`
   - 用户: `nexus_user`
   - 密码: `nexus_password`

### 清空数据库

```powershell
# 使用清理脚本
cd docker/postgres
Get-Content clean-database.sql | docker exec -i cloud-control-nexus-postgres psql -U nexus_user -d cloud_control_nexus

# 重启后端以重新执行Flyway迁移
```

---

## 🔄 停止服务

### 停止所有服务

```powershell
# 停止前端（Ctrl+C或关闭终端）

# 停止后端（Ctrl+C或关闭终端）

# 停止Docker容器
cd docker
docker-compose down

# 或保留数据只停止容器
docker-compose stop
```

### 重启服务

```powershell
# 重启Docker容器
cd docker
docker-compose restart

# 后端和前端按启动步骤重新启动
```

---

## 📁 项目结构

```
CloudControlNexus/
├── src/main/                           # 后端代码
│   ├── java/com/cloudcontrol/nexus/
│   │   ├── modules/
│   │   │   ├── user/                   # 用户模块
│   │   │   ├── terminal/               # 终端模块
│   │   │   └── command/                # 指令模块
│   │   ├── config/                     # 配置类
│   │   ├── security/                   # 安全配置
│   │   └── common/                     # 公共组件
│   └── resources/
│       ├── application.yml             # 应用配置
│       └── db/migration/               # 数据库迁移
├── docker/                             # Docker配置
│   ├── docker-compose.yml
│   └── postgres/
├── old/frontend/                       # 前端代码
│   ├── src/
│   │   ├── api/                        # API接口
│   │   ├── pages/                      # 页面组件
│   │   ├── utils/                      # 工具类
│   │   └── types/                      # 类型定义
│   ├── .env                            # 环境变量
│   └── package.json
└── docs/                               # 文档
    ├── API_USER_GUIDE.md
    ├── API_TERMINAL_GUIDE.md
    ├── API_COMMAND_GUIDE.md
    └── USER_MODULE_DEVELOPMENT_ISSUES.md
```

---

## 🎯 下一步建议

1. **前端UI优化**
   - 添加登录页面样式
   - 优化响应式布局
   - 添加暗黑模式

2. **功能扩展**
   - WebSocket实时通信
   - 数据可视化（图表）
   - 操作日志记录

3. **安全增强**
   - Token自动刷新
   - 权限粒度细化
   - 操作审计日志

4. **性能优化**
   - API响应缓存
   - 数据库查询优化
   - 前端虚拟滚动

---

## 📞 技术支持

如遇到问题：
1. 查看控制台错误信息
2. 检查浏览器Network标签
3. 查看后端日志输出
4. 参考相关API文档

---

**版本**: v1.0.0  
**更新日期**: 2025-11-05  
**维护团队**: CloudControl Team

