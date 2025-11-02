# Cloud Control Nexus 项目目录结构说明

本文档详细说明了项目的目录结构，帮助新成员快速了解项目组织。

## 📁 根目录结构

```
CloudControlNexus/
├── docker/                    # Docker 配置和脚本
├── frontend/                  # 前端 Vue 项目
├── src/                       # 后端 Spring Boot 源码
├── logs/                      # 应用日志（运行时生成，不提交版本控制）
├── target/                    # Maven 构建产物（不提交版本控制）
├── uploads/                  # 用户上传文件（运行时生成，不提交版本控制）
├── docker-compose.yml         # Docker Compose 配置文件
├── docker-compose.override.yml # Docker Compose 开发环境覆盖配置
├── Dockerfile.backend         # 后端 Docker 镜像构建文件
├── Dockerfile.frontend        # 前端 Docker 镜像构建文件
├── pom.xml                    # Maven 项目配置文件
├── setup.ps1                  # Windows PowerShell 环境配置脚本
├── build.sh                   # Linux/Mac 构建脚本
├── deploy.sh                  # 部署脚本
└── README.md                  # 项目说明文档
```

## 📂 详细目录说明

### 1. `/docker/` - Docker 配置目录

**用途**: 存放所有 Docker 相关的配置文件和脚本

```
docker/
├── nginx/                     # Nginx 配置
│   ├── nginx.conf            # Nginx 主配置文件
│   ├── generate-ssl.sh      # SSL 证书生成脚本
│   ├── conf.d/               # Nginx 站点配置目录
│   │   ├── nginx.conf       # 反向代理配置
│   │   └── frontend.conf    # 前端服务配置
│   └── ssl/                  # SSL 证书目录（不提交版本控制）
│       ├── cert.pem
│       └── key.pem
└── postgres/                 # PostgreSQL 配置
    └── init/                 # 初始化脚本目录
        └── 01-init.sql      # 数据库初始化脚本
```

**说明**:
- 所有 Docker 服务的配置都集中在这里
- SSL 证书文件不应该提交到版本控制（已在 .gitignore 中）

### 2. `/frontend/` - 前端项目

**用途**: Vue 3 + TypeScript 前端应用

```
frontend/
├── src/                       # 前端源码
│   ├── main.ts               # 应用入口文件
│   ├── App.vue               # 根组件
│   ├── assets/               # 静态资源
│   ├── components/           # 通用组件
│   ├── views/                # 页面组件
│   ├── router/               # 路由配置
│   ├── stores/               # Pinia 状态管理
│   ├── types/                # TypeScript 类型定义
│   └── utils/                # 工具函数
├── public/                    # 公共静态资源
├── dist/                      # 构建产物（不提交版本控制）
├── node_modules/              # npm 依赖（不提交版本控制）
├── index.html                 # HTML 入口文件
├── package.json               # npm 项目配置
├── package-lock.json          # npm 依赖锁定文件
├── tsconfig.json              # TypeScript 配置
└── vite.config.ts             # Vite 构建配置
```

**说明**:
- `dist/` 和 `node_modules/` 不应该提交到版本控制
- 源码在 `src/` 目录中
- 配置文件和依赖声明文件需要提交

### 3. `/src/` - 后端源码

**用途**: Spring Boot 后端应用源码

```
src/
├── main/
│   ├── java/                  # Java 源码
│   │   └── com/cloudcontrol/nexus/
│   │       ├── CloudControlNexusApplication.java  # 主类
│   │       ├── config/       # 配置类
│   │       ├── common/       # 通用工具和常量
│   │       ├── modules/      # 业务模块
│   │       │   └── user/     # 用户模块
│   │       ├── security/     # 安全配置
│   │       └── websocket/    # WebSocket 配置
│   └── resources/             # 资源文件
│       ├── application.yml           # 主配置文件
│       ├── application-production.yml # 生产环境配置
│       ├── db/
│       │   └── migration/   # Flyway 数据库迁移脚本
│       ├── static/            # 静态资源
│       └── templates/        # 模板文件
└── test/                      # 测试代码
    └── java/                  # Java 测试源码
```

**说明**:
- 符合 Spring Boot 标准目录结构
- `db/migration/` 存放数据库迁移脚本
- 配置文件按环境分离

### 4. `/logs/` - 日志目录

**用途**: 存放应用运行时日志文件

**说明**:
- 运行时生成，不应该提交到版本控制
- 日志文件通过 Docker volume 映射到宿主机
- 可以配置日志轮转和清理策略

### 5. `/target/` - Maven 构建产物

**用途**: Maven 编译和打包生成的产物

**说明**:
- 构建时生成，不应该提交到版本控制
- 包含编译后的 `.class` 文件和打包的 `.jar` 文件
- 每次构建都会重新生成

### 6. `/uploads/` - 上传文件目录

**用途**: 存放用户上传的文件

**说明**:
- 运行时生成，不应该提交到版本控制
- 通过 Docker volume 映射到宿主机
- 应该配置定期备份策略

## 📄 配置文件说明

### 根目录配置文件

| 文件 | 用途 | 说明 |
|------|------|------|
| `docker-compose.yml` | Docker Compose 主配置 | 定义所有服务的配置 |
| `docker-compose.override.yml` | 开发环境覆盖配置 | 开发环境的特殊配置 |
| `Dockerfile.backend` | 后端镜像构建文件 | 多阶段构建后端应用 |
| `Dockerfile.frontend` | 前端镜像构建文件 | 多阶段构建前端应用 |
| `pom.xml` | Maven 项目配置 | 依赖管理和构建配置 |
| `setup.ps1` | Windows 环境配置脚本 | 一键配置和启动环境 |
| `build.sh` | Linux/Mac 构建脚本 | 构建镜像和生成 SSL |

## 🎯 目录组织原则

### 1. 分离关注点

- ✅ **前后端分离**: `frontend/` 和 `src/` 清晰分离
- ✅ **Docker 配置集中**: 所有 Docker 相关配置在 `docker/` 目录
- ✅ **源码和构建产物分离**: 源码在 `src/`，构建产物在 `target/`

### 2. 符合标准

- ✅ **Spring Boot 标准**: `src/main/java/` 和 `src/main/resources/`
- ✅ **Vue 标准**: `src/`、`public/`、`package.json` 在 `frontend/` 根目录
- ✅ **Docker 最佳实践**: Dockerfile 在项目根目录

### 3. 版本控制

- ✅ **提交源码和配置**: 所有源码和配置文件都应该提交
- ❌ **不提交构建产物**: `target/`、`dist/`、`node_modules/` 不提交
- ❌ **不提交运行时数据**: `logs/`、`uploads/` 不提交
- ❌ **不提交敏感信息**: SSL 证书、密钥文件不提交

## 📋 目录维护指南

### 新增文件时的注意事项

1. **配置文件**: 放在对应的配置目录中
   - Docker 配置 → `docker/`
   - Spring Boot 配置 → `src/main/resources/`
   - Vue 配置 → `frontend/`

2. **源码文件**: 放在对应的源码目录中
   - Java 源码 → `src/main/java/`
   - Vue 组件 → `frontend/src/`

3. **脚本文件**: 放在项目根目录或 `scripts/` 目录
   - 构建脚本 → 根目录
   - 工具脚本 → 可创建 `scripts/` 目录

4. **文档文件**: 放在项目根目录或 `docs/` 目录
   - 主要文档 → 根目录（README.md）
   - 详细文档 → 可以创建 `docs/` 目录

### 清理建议

定期清理以下目录（如果文件过大）:

```bash
# 清理 Maven 构建缓存
mvn clean

# 清理前端构建产物
cd frontend && rm -rf dist node_modules

# 清理日志文件（保留最近7天）
find logs/ -name "*.log" -mtime +7 -delete

# 清理上传文件（根据业务需求）
# 注意：清理前请备份重要文件
```

## 🔍 目录大小检查

可以使用以下命令检查各目录大小：

```powershell
# Windows PowerShell
Get-ChildItem -Directory | ForEach-Object {
    $size = (Get-ChildItem $_.FullName -Recurse -ErrorAction SilentlyContinue | 
             Measure-Object -Property Length -Sum).Sum / 1MB
    [PSCustomObject]@{
        Directory = $_.Name
        SizeMB = [math]::Round($size, 2)
    }
} | Sort-Object SizeMB -Descending

# Linux/Mac
du -sh */ | sort -h
```

## ✅ 总结

当前目录结构：

- ✅ **清晰**: 职责分明，易于理解
- ✅ **标准**: 符合行业最佳实践
- ✅ **可维护**: 结构合理，便于扩展
- ⚠️ **需完善**: 添加 `.gitignore` 文件

**建议**: 保持当前结构，只需添加 `.gitignore` 文件即可！

