# Ubuntu 快速部署指南

## 三步快速部署

### 第一步：上传项目到服务器

在**本地电脑**上执行：

```bash
# Windows PowerShell
scp -r Q:\workspace\CloudControlNexus root@your-server-ip:/tmp/

# Linux/Mac
scp -r /path/to/CloudControlNexus root@your-server-ip:/tmp/
```

### 第二步：SSH连接到服务器

```bash
ssh root@your-server-ip
```

### 第三步：执行自动部署脚本

```bash
# 移动项目到目标位置
mv /tmp/CloudControlNexus /opt/cloudcontrol

# 进入项目目录
cd /opt/cloudcontrol

# 给部署脚本执行权限
chmod +x deploy.sh

# 执行部署
./deploy.sh
```

## 等待完成

脚本会自动完成以下操作：

1. ✅ 检测操作系统
2. ✅ 安装Docker和Docker Compose
3. ✅ 配置防火墙（开放80、443端口）
4. ✅ 创建必要的目录
5. ✅ 配置环境变量（自动生成强密码）
6. ✅ 构建Docker镜像
7. ✅ 启动所有服务
8. ✅ 配置自动启动
9. ✅ 配置自动备份（每天凌晨3点）

## 部署完成后

### 1. 访问应用

浏览器打开：`http://你的服务器IP`

### 2. 注册管理员账号

首次访问需要注册账号：

```bash
# 通过API注册
curl -X POST http://your-server-ip/api/users/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "YourSecurePassword123!",
    "email": "admin@yourdomain.com",
    "role": "MANAGER"
  }'
```

### 3. 登录系统

使用注册的账号登录系统。

## 配置HTTPS（可选但推荐）

如果你有域名，强烈建议配置HTTPS：

```bash
# 安装Certbot
sudo apt install -y certbot

# 停止Nginx
cd /opt/cloudcontrol
docker compose stop nginx

# 获取证书
sudo certbot certonly --standalone -d your-domain.com

# 证书路径：
# /etc/letsencrypt/live/your-domain.com/fullchain.pem
# /etc/letsencrypt/live/your-domain.com/privkey.pem

# 修改docker-compose.yml添加证书挂载
vim docker-compose.yml

# 在nginx服务下添加：
#   volumes:
#     - /etc/letsencrypt:/etc/letsencrypt:ro

# 修改Nginx配置支持HTTPS
vim docker/nginx/conf.d/nginx.conf

# 添加HTTPS配置（参考UBUNTU_DEPLOYMENT.md）

# 重启服务
docker compose up -d
```

## 常用命令

```bash
# 查看服务状态
cd /opt/cloudcontrol
docker compose ps

# 查看日志
docker compose logs -f

# 重启服务
docker compose restart

# 停止服务
docker compose stop

# 启动服务
docker compose start

# 查看数据库密码
cat /opt/cloudcontrol/.env
```

## 故障排查

### 服务无法访问

```bash
# 1. 检查服务是否运行
docker compose ps

# 2. 查看日志
docker compose logs backend
docker compose logs frontend

# 3. 检查防火墙
sudo ufw status

# 4. 检查端口占用
sudo netstat -tulpn | grep :80
sudo netstat -tulpn | grep :8080
```

### 数据库连接失败

```bash
# 查看数据库日志
docker compose logs postgres

# 进入数据库容器
docker compose exec postgres bash

# 测试连接
psql -U cloudcontrol -d cloudcontrol_db
```

## 更新应用

```bash
cd /opt/cloudcontrol

# 拉取新代码（如果使用Git）
git pull origin main

# 重新构建和启动
docker compose up -d --build
```

## 数据备份

```bash
# 手动备份
/opt/cloudcontrol/backup.sh

# 查看备份文件
ls -lh /opt/cloudcontrol/backups/

# 自动备份已配置（每天凌晨3点）
crontab -l
```

## 完整文档

详细部署文档请参考：[UBUNTU_DEPLOYMENT.md](./UBUNTU_DEPLOYMENT.md)

## 支持

如遇问题，请查看：
- 日志文件：`/opt/cloudcontrol/logs/`
- 完整文档：`/opt/cloudcontrol/docs/`
- API文档：`/opt/cloudcontrol/docs/API_*.md`


