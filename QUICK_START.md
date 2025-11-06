# CloudControl Nexus 快速启动指南

## 🚀 一键启动

```powershell
# 在项目根目录执行
docker-compose up -d
```

等待30秒，所有服务启动完成。

---

## 🌐 立即访问

打开浏览器访问：
```
http://localhost
```

---

## 🔐 登录系统

**推荐使用新注册的用户**:
- 用户名: `dockeradmin`
- 密码: `docker123456`

**或者在登录页面注册新用户！**

---

## ✅ 验证部署

运行以下命令检查所有容器：

```powershell
docker ps
```

应该看到6个容器都在运行：
- ✅ `cloud-control-nexus-frontend` - 前端 (80端口)
- ✅ `cloud-control-nexus-backend` - 后端 (8080端口)
- ✅ `cloud-control-nexus-postgres` - 数据库 (5432端口)
- ✅ `cloud-control-nexus-redis` - 缓存 (6379端口)
- ✅ `cloud-control-nexus-nginx` - 反向代理 (443端口)
- ✅ `cloud-control-nexus-pgadmin` - 数据库管理 (5050端口)

---

## 📱 功能模块

登录后可访问：

| 模块 | 路径 | 功能 |
|------|------|------|
| 用户管理 | `/system/users` | 用户CRUD、权限管理 |
| 终端列表 | `/terminal` | 终端监控、设备管理 |
| 终端组 | `/terminal/groups` | 终端分组管理 |
| 发送指令 | `/command/send` | 指令下发、批量操作 |
| 指令历史 | `/command/history` | 指令记录、执行状态 |

---

## 🛑 停止服务

```powershell
docker-compose down
```

---

## 🔄 重启服务

```powershell
docker-compose restart
```

---

## 📖 详细文档

- `DOCKER_START_GUIDE.md` - Docker详细指南
- `docs/DEPLOYMENT_GUIDE.md` - 完整部署文档
- `docs/API_*_GUIDE.md` - API接口文档

---

## ⚠️ 常见问题

### 问题1: 登录失败

如果使用旧密码登录失败，请注册新用户或使用：
- 用户名: `dockeradmin`
- 密码: `docker123456`

### 问题2: 前端无法访问

```powershell
# 检查前端容器状态
docker logs cloud-control-nexus-frontend

# 重启前端容器
docker-compose restart frontend
```

### 问题3: API调用失败

```powershell
# 检查后端容器日志
docker logs cloud-control-nexus-backend

# 重启后端容器
docker-compose restart backend
```

---

**版本**: v1.0.0  
**更新时间**: 2025-11-05

