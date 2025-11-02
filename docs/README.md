# 文档索引

本文档目录包含 Cloud Control Nexus 项目的所有技术文档。

## 📚 文档分类

### 🛠️ 部署和配置

- **[环境配置指南](SETUP_GUIDE.md)** - 详细的环境配置步骤和脚本说明
  - 快速开始指南
  - 脚本参数说明
  - 手动配置步骤
  - 常见问题排查

- **[容器配置文档](CONTAINER_CONFIG.md)** - 所有容器的完整配置信息
  - PostgreSQL 容器配置
  - Redis 容器配置
  - 后端应用容器配置
  - 前端应用容器配置
  - Nginx 反向代理容器配置

- **[Docker 部署指南](DOCKER_DEPLOYMENT.md)** - Docker 容器化部署说明
  - Docker Compose 配置
  - 镜像构建说明
  - 环境变量配置

### 🗄️ 数据库文档

- **[数据库配置指南](DATABASE_README.md)** - PostgreSQL 数据库详细配置说明
  - 连接池配置
  - JPA/Hibernate 配置
  - 性能优化建议
  - 数据库迁移

- **[数据存储位置](DATA_STORAGE_GUIDE.md)** - Redis 和 PostgreSQL 数据存储位置说明
  - Volume 位置说明
  - 数据备份和恢复
  - 迁移到 Bind Mount

- **[PgAdmin 使用指南](PGADMIN_GUIDE.md)** - PgAdmin 数据库管理工具使用说明
  - PgAdmin 简介
  - 如何启动
  - 连接 PostgreSQL
  - 基本操作

### 📁 项目结构文档

- **[目录结构说明](DIRECTORY_STRUCTURE.md)** - 项目目录结构详细说明
  - 根目录结构
  - 后端目录说明
  - 前端目录说明
  - 目录维护指南

- **[Docker 目录分析](DOCKER_DIRECTORY_ANALYSIS.md)** - Docker 配置文件用途分析
  - Nginx 配置文件
  - PostgreSQL 配置文件
  - SSL 证书管理

## 🔍 快速查找

### 按使用场景查找

**我想快速开始**
→ [环境配置指南](SETUP_GUIDE.md)

**我想了解容器配置**
→ [容器配置文档](CONTAINER_CONFIG.md)

**我想配置数据库**
→ [数据库配置指南](DATABASE_README.md)

**我想管理数据库**
→ [PgAdmin 使用指南](PGADMIN_GUIDE.md)

**我想了解数据存储**
→ [数据存储位置](DATA_STORAGE_GUIDE.md)

**我想了解项目结构**
→ [目录结构说明](DIRECTORY_STRUCTURE.md)

**我想了解 Docker 配置**
→ [Docker 目录分析](DOCKER_DIRECTORY_ANALYSIS.md)

### 按组件查找

**PostgreSQL**
- [数据库配置指南](DATABASE_README.md)
- [数据存储位置](DATA_STORAGE_GUIDE.md)
- [PgAdmin 使用指南](PGADMIN_GUIDE.md)
- [容器配置文档 - PostgreSQL](CONTAINER_CONFIG.md#1-postgresql-数据库容器)

**Redis**
- [数据存储位置](DATA_STORAGE_GUIDE.md)
- [容器配置文档 - Redis](CONTAINER_CONFIG.md#2-redis-缓存容器)

**Docker**
- [环境配置指南](SETUP_GUIDE.md)
- [容器配置文档](CONTAINER_CONFIG.md)
- [Docker 部署指南](DOCKER_DEPLOYMENT.md)
- [Docker 目录分析](DOCKER_DIRECTORY_ANALYSIS.md)

**Nginx**
- [容器配置文档 - Nginx](CONTAINER_CONFIG.md#5-nginx-反向代理容器)
- [Docker 目录分析](DOCKER_DIRECTORY_ANALYSIS.md)

## 📝 文档更新日志

- 2024-11-02: 整理文档到 docs 目录，创建文档索引

