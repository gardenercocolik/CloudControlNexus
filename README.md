# Cloud Control Nexus - 智能终端云控制平台

## 📖 项目简介

Cloud Control Nexus 是一个智能终端云控制平台，基于分层架构设计，支持终端管理、节目管理、媒体文件管理、排程管理、命令下发等核心功能。

## 🏗️ 技术架构

### 后端技术栈
- **Spring Boot 3.x** - 主框架
- **Spring Security** - 安全认证
- **Spring Data JPA** - 数据访问
- **PostgreSQL** - 主数据库
- **Redis** - 缓存和会话存储
- **WebSocket** - 实时通信
- **Flyway** - 数据库迁移
- **JWT** - 无状态认证

### 前端技术栈
- **Vue 3** - 前端框架
- **TypeScript** - 类型安全
- **Pinia** - 状态管理
- **Vue Router** - 路由管理
- **Element Plus** - UI组件库
- **Vite** - 构建工具

## 🚀 快速开始

### 方式一：一键容器化部署（推荐）

#### Windows PowerShell

```powershell
# 运行环境配置脚本
.\setup.ps1

# 或者使用开发环境（包含 PgAdmin）
.\setup.ps1 -Profile dev
```

#### Linux/Mac

```bash
# 首次部署：构建镜像并启动服务
chmod +x build.sh
./build.sh
docker-compose up -d

# 或者使用一键部署脚本（重新部署/更新）
chmod +x deploy.sh
./deploy.sh              # 生产环境
./deploy.sh development  # 开发环境（包含 PgAdmin）
```

### 方式二：传统部署方式

#### 1. 数据库设置

**使用 Docker Compose（推荐）**
```bash
# 启动 PostgreSQL 和 Redis
docker-compose up postgres redis -d

# 查看服务状态
docker-compose ps
```

**手动安装数据库**
```bash
# 创建数据库和用户
createdb cloud_control_nexus
createuser nexus_user
# 设置密码: nexus_password
```

#### 2. 运行数据库迁移
```bash
# 运行 Flyway 数据库迁移
mvn flyway:migrate
```

#### 3. 运行项目

**后端**
```bash
# 安装依赖
mvn clean install

# 运行应用
mvn spring-boot:run
```

**前端**
```bash
cd frontend

# 安装依赖
npm install

# 开发模式运行
npm run dev

# 构建生产版本
npm run build
```

### 访问应用

- **前端**: http://localhost
- **后端API**: http://localhost:8080/api
- **API文档**: http://localhost:8080/api/actuator
- **数据库管理**: http://localhost:5050 (PgAdmin，开发环境)

## 📚 项目文档

项目文档已整理到 `docs/` 目录，包含以下内容：

### 🛠️ 部署和配置文档

- **[环境配置指南](docs/SETUP_GUIDE.md)** - 详细的环境配置步骤和脚本说明
- **[容器配置文档](docs/CONTAINER_CONFIG.md)** - 所有容器的完整配置信息
- **[Docker 部署指南](docs/DOCKER_DEPLOYMENT.md)** - Docker 容器化部署说明

### 🗄️ 数据库文档

- **[数据库配置指南](docs/DATABASE_README.md)** - PostgreSQL 数据库详细配置说明
- **[数据存储位置](docs/DATA_STORAGE_GUIDE.md)** - Redis 和 PostgreSQL 数据存储位置说明
- **[PgAdmin 使用指南](docs/PGADMIN_GUIDE.md)** - PgAdmin 数据库管理工具使用说明

### 📁 项目结构文档

- **[目录结构说明](docs/DIRECTORY_STRUCTURE.md)** - 项目目录结构详细说明
- **[Docker 目录分析](docs/DOCKER_DIRECTORY_ANALYSIS.md)** - Docker 配置文件用途分析

查看完整文档索引：[docs/README.md](docs/README.md)

## 📂 项目结构

### 后端项目结构

```
src/main/java/com/cloudcontrol/nexus/
├── CloudControlNexusApplication.java          # 应用启动类
├── config/                                     # 配置类
│   ├── SecurityConfig.java                    # Spring Security配置
│   ├── DatabaseConfig.java                    # 数据库配置
│   ├── RedisConfig.java                       # Redis配置
│   └── WebSocketConfig.java                   # WebSocket配置
├── common/                                     # 公共模块
│   ├── constant/                               # 常量定义
│   ├── exception/                              # 异常处理
│   └── util/                                   # 工具类
├── modules/                                    # 业务模块
│   ├── user/                                   # 用户模块
│   ├── terminal/                               # 终端模块
│   ├── program/                                # 节目模块
│   ├── media/                                  # 媒体模块
│   ├── schedule/                               # 排程模块
│   ├── command/                                # 命令模块
│   └── tus/                                    # 文件上传模块
├── security/                                   # 安全相关
└── websocket/                                  # WebSocket相关
```

### 前端项目结构

```
frontend/
├── src/
│   ├── api/                                    # API接口
│   ├── assets/                                 # 静态资源
│   ├── components/                             # 公共组件
│   ├── router/                                 # 路由配置
│   ├── stores/                                 # 状态管理
│   ├── types/                                  # 类型定义
│   ├── utils/                                  # 工具函数
│   └── views/                                  # 页面组件
├── package.json                                # 项目依赖配置
├── tsconfig.json                              # TypeScript配置
└── vite.config.ts                             # Vite构建配置
```

详细的项目结构说明请查看：[目录结构说明](docs/DIRECTORY_STRUCTURE.md)

## ✨ 核心特性

1. **用户认证授权**: JWT无状态认证，支持角色权限控制
2. **终端管理**: 终端注册、状态监控、远程控制
3. **节目管理**: 节目内容编排、媒体文件关联
4. **排程管理**: 定时任务、周期执行、终端分组
5. **实时通信**: WebSocket实时推送终端状态和命令结果
6. **文件上传**: 支持大文件分片上传(TUS协议)
7. **缓存优化**: Redis缓存提升系统性能
8. **数据库迁移**: Flyway自动化数据库版本管理

## 🔧 开发规范

- 遵循RESTful API设计规范
- 统一异常处理和响应格式
- 前后端分离，API文档完善
- 代码分层清晰，职责单一
- 支持热部署和快速开发

## 📝 常用命令

### Docker 相关

```bash
# 启动所有服务
docker-compose up -d

# 停止所有服务
docker-compose down

# 查看服务状态
docker-compose ps

# 查看服务日志
docker-compose logs -f [service_name]

# 重启服务
docker-compose restart [service_name]

# 启动开发环境（包含 PgAdmin）
docker-compose --profile dev up -d
```

### 数据库相关

```bash
# 备份数据库
docker exec cloud-control-nexus-postgres pg_dump -U nexus_user cloud_control_nexus > backup.sql

# 恢复数据库
docker exec -i cloud-control-nexus-postgres psql -U nexus_user cloud_control_nexus < backup.sql

# 进入数据库命令行
docker exec -it cloud-control-nexus-postgres psql -U nexus_user -d cloud_control_nexus
```

### Redis 相关

```bash
# 进入 Redis 命令行
docker exec -it cloud-control-nexus-redis redis-cli

# 查看 Redis 信息
docker exec cloud-control-nexus-redis redis-cli INFO
```

更多命令和使用说明请查看相关文档。

## 🐛 故障排查

### 常见问题

1. **容器无法启动**
   - 检查端口是否被占用：`netstat -ano | findstr :8080`
   - 查看容器日志：`docker-compose logs [service_name]`
   - 确认 Docker 服务是否运行

2. **数据库连接失败**
   - 检查数据库容器是否正常运行
   - 确认环境变量配置正确
   - 查看数据库日志：`docker-compose logs postgres`

3. **前端无法访问后端**
   - 检查 Nginx 配置是否正确
   - 确认网络连接：`docker network inspect cloud-control-network`
   - 查看 Nginx 日志：`docker-compose logs nginx`

详细故障排查步骤请查看：[环境配置指南](docs/SETUP_GUIDE.md)

## 📄 许可证

本项目采用 MIT 许可证。

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request！

## 📞 联系方式

如有问题或建议，请通过 Issue 联系我们。
