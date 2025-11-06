# Ubuntu 云服务器部署指南

## 目标

将CloudControl Nexus项目完整部署到Ubuntu云服务器，实现生产环境运行。

## 服务器要求

### 最低配置
- **CPU**: 2核
- **内存**: 4GB
- **硬盘**: 40GB SSD
- **带宽**: 5Mbps
- **系统**: Ubuntu 20.04 LTS 或 Ubuntu 22.04 LTS

### 推荐配置
- **CPU**: 4核
- **内存**: 8GB
- **硬盘**: 80GB SSD
- **带宽**: 10Mbps
- **系统**: Ubuntu 22.04 LTS

## 部署步骤

### 第一步：连接服务器

```bash
# 使用SSH连接到服务器
ssh root@your-server-ip

# 或使用密钥
ssh -i /path/to/your-key.pem ubuntu@your-server-ip
```

### 第二步：更新系统

```bash
# 更新软件包列表
sudo apt update

# 升级所有软件包
sudo apt upgrade -y

# 安装基础工具
sudo apt install -y curl wget git vim net-tools
```

### 第三步：安装Docker

```bash
# 卸载旧版本（如果有）
sudo apt remove -y docker docker-engine docker.io containerd runc

# 安装依赖
sudo apt install -y \
    ca-certificates \
    curl \
    gnupg \
    lsb-release

# 添加Docker官方GPG密钥
sudo mkdir -p /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg

# 添加Docker仓库
echo \
  "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu \
  $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

# 安装Docker Engine
sudo apt update
sudo apt install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

# 启动Docker服务
sudo systemctl start docker
sudo systemctl enable docker

# 验证安装
sudo docker --version
sudo docker compose version

# 添加当前用户到docker组（可选，避免每次都用sudo）
sudo usermod -aG docker $USER
newgrp docker

# 测试Docker
docker run hello-world
```

### 第四步：创建项目目录

```bash
# 创建项目根目录
sudo mkdir -p /opt/cloudcontrol
sudo chown -R $USER:$USER /opt/cloudcontrol
cd /opt/cloudcontrol
```

### 第五步：传输项目文件

有三种方式传输项目文件到服务器：

#### 方式1：使用Git（推荐）

```bash
# 如果项目托管在Git仓库
cd /opt/cloudcontrol
git clone https://github.com/your-username/CloudControlNexus.git .

# 如果是私有仓库，需要配置SSH密钥或使用token
```

#### 方式2：使用SCP从本地传输

在**本地机器**上执行：

```bash
# Windows PowerShell
scp -r Q:\workspace\CloudControlNexus\* root@your-server-ip:/opt/cloudcontrol/

# Linux/Mac
scp -r /path/to/CloudControlNexus/* root@your-server-ip:/opt/cloudcontrol/
```

#### 方式3：使用rsync（更高效）

在**本地机器**上执行：

```bash
# Linux/Mac
rsync -avz --exclude 'target' --exclude 'node_modules' --exclude '.git' \
  /path/to/CloudControlNexus/ root@your-server-ip:/opt/cloudcontrol/

# Windows可以使用WSL或Git Bash执行
```

### 第六步：配置生产环境

#### 1. 修改数据库密码

编辑 `docker-compose.yml`:

```bash
cd /opt/cloudcontrol
vim docker-compose.yml
```

修改以下内容：

```yaml
services:
  postgres:
    environment:
      POSTGRES_PASSWORD: your-strong-password-here  # ⚠️ 改成强密码
      
  backend:
    environment:
      SPRING_DATASOURCE_PASSWORD: your-strong-password-here  # ⚠️ 与上面一致
```

#### 2. 修改Redis密码（可选）

```yaml
services:
  redis:
    command: redis-server --requirepass your-redis-password
    
  backend:
    environment:
      SPRING_REDIS_PASSWORD: your-redis-password
```

#### 3. 配置域名（如果有）

编辑 `docker/nginx/conf.d/nginx.conf`:

```bash
vim docker/nginx/conf.d/nginx.conf
```

修改：

```nginx
server {
    listen 80;
    server_name your-domain.com www.your-domain.com;  # ⚠️ 改成你的域名
    
    # ... 其他配置
}
```

#### 4. 创建数据持久化目录

```bash
sudo mkdir -p /opt/cloudcontrol/data/postgres
sudo mkdir -p /opt/cloudcontrol/data/redis
sudo mkdir -p /opt/cloudcontrol/logs
sudo chown -R $USER:$USER /opt/cloudcontrol/data
sudo chown -R $USER:$USER /opt/cloudcontrol/logs
```

#### 5. 修改docker-compose.yml添加数据卷

```yaml
services:
  postgres:
    volumes:
      - /opt/cloudcontrol/data/postgres:/var/lib/postgresql/data
      
  redis:
    volumes:
      - /opt/cloudcontrol/data/redis:/data
      
  backend:
    volumes:
      - /opt/cloudcontrol/logs:/app/logs
```

### 第七步：构建和启动服务

```bash
cd /opt/cloudcontrol

# 构建镜像（首次部署或代码更新后）
docker compose build

# 启动所有服务
docker compose up -d

# 查看服务状态
docker compose ps

# 查看日志
docker compose logs -f

# 查看特定服务的日志
docker compose logs -f backend
docker compose logs -f frontend
```

### 第八步：配置防火墙

```bash
# 安装UFW防火墙
sudo apt install -y ufw

# 允许SSH（重要！）
sudo ufw allow 22/tcp

# 允许HTTP
sudo ufw allow 80/tcp

# 允许HTTPS
sudo ufw allow 443/tcp

# 启用防火墙
sudo ufw enable

# 查看防火墙状态
sudo ufw status
```

### 第九步：配置SSL证书（HTTPS）

#### 使用Let's Encrypt免费证书（推荐）

```bash
# 安装Certbot
sudo apt install -y certbot python3-certbot-nginx

# 停止Nginx容器（如果正在运行）
docker compose stop nginx

# 获取证书
sudo certbot certonly --standalone -d your-domain.com -d www.your-domain.com

# 证书会保存在：
# /etc/letsencrypt/live/your-domain.com/fullchain.pem
# /etc/letsencrypt/live/your-domain.com/privkey.pem
```

#### 修改Nginx配置支持HTTPS

编辑 `docker/nginx/conf.d/nginx.conf`:

```nginx
# HTTP重定向到HTTPS
server {
    listen 80;
    server_name your-domain.com www.your-domain.com;
    return 301 https://$server_name$request_uri;
}

# HTTPS配置
server {
    listen 443 ssl http2;
    server_name your-domain.com www.your-domain.com;

    # SSL证书
    ssl_certificate /etc/letsencrypt/live/your-domain.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/your-domain.com/privkey.pem;
    
    # SSL优化
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers HIGH:!aNULL:!MD5;
    ssl_prefer_server_ciphers on;
    ssl_session_cache shared:SSL:10m;
    ssl_session_timeout 10m;

    # 前端
    location / {
        proxy_pass http://frontend:80;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # 后端API
    location /api/ {
        proxy_pass http://backend:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # WebSocket支持
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
    }
}
```

#### 修改docker-compose.yml挂载证书

```yaml
services:
  nginx:
    volumes:
      - ./docker/nginx/conf.d:/etc/nginx/conf.d:ro
      - /etc/letsencrypt:/etc/letsencrypt:ro  # 挂载证书目录
    ports:
      - "80:80"
      - "443:443"  # 添加HTTPS端口
```

#### 重启Nginx

```bash
docker compose up -d nginx
```

#### 设置证书自动续期

```bash
# 测试续期
sudo certbot renew --dry-run

# 添加自动续期定时任务
sudo crontab -e

# 添加以下行（每天凌晨2点检查并续期）
0 2 * * * certbot renew --quiet && docker compose -f /opt/cloudcontrol/docker-compose.yml restart nginx
```

### 第十步：初始化数据库

```bash
# 进入backend容器
docker compose exec backend bash

# 查看Flyway迁移状态
# 如果需要手动执行，可以重启backend容器
exit

# 或者查看backend日志确认迁移成功
docker compose logs backend | grep -i flyway
```

### 第十一步：创建初始管理员用户

```bash
# 方式1：通过API注册
curl -X POST https://your-domain.com/api/users/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "Admin@123456",
    "email": "admin@yourdomain.com",
    "role": "MANAGER"
  }'

# 方式2：进入数据库手动创建
docker compose exec postgres psql -U cloudcontrol -d cloudcontrol_db

# 插入管理员用户（密码需要加密，建议使用API注册）
```

### 第十二步：配置自动启动

```bash
# 创建systemd服务文件
sudo vim /etc/systemd/system/cloudcontrol.service
```

内容：

```ini
[Unit]
Description=CloudControl Nexus
Requires=docker.service
After=docker.service

[Service]
Type=oneshot
RemainAfterExit=yes
WorkingDirectory=/opt/cloudcontrol
ExecStart=/usr/bin/docker compose up -d
ExecStop=/usr/bin/docker compose down
TimeoutStartSec=0

[Install]
WantedBy=multi-user.target
```

启用服务：

```bash
# 重载systemd
sudo systemctl daemon-reload

# 启用服务
sudo systemctl enable cloudcontrol

# 测试服务
sudo systemctl start cloudcontrol
sudo systemctl status cloudcontrol
```

### 第十三步：配置日志轮转

```bash
# 创建日志轮转配置
sudo vim /etc/logrotate.d/cloudcontrol
```

内容：

```
/opt/cloudcontrol/logs/*.log {
    daily
    rotate 30
    compress
    delaycompress
    notifempty
    create 0640 www-data www-data
    sharedscripts
    postrotate
        docker compose -f /opt/cloudcontrol/docker-compose.yml restart backend
    endscript
}
```

### 第十四步：监控和健康检查

#### 1. 安装监控工具

```bash
# 安装htop（系统监控）
sudo apt install -y htop

# 安装ctop（Docker容器监控）
sudo wget https://github.com/bcicen/ctop/releases/download/v0.7.7/ctop-0.7.7-linux-amd64 -O /usr/local/bin/ctop
sudo chmod +x /usr/local/bin/ctop

# 使用
htop        # 查看系统资源
ctop        # 查看容器资源
docker stats  # Docker自带的统计
```

#### 2. 创建健康检查脚本

```bash
vim /opt/cloudcontrol/health-check.sh
```

内容：

```bash
#!/bin/bash

# 健康检查脚本
DOMAIN="your-domain.com"
ALERT_EMAIL="admin@example.com"

# 检查HTTP状态
HTTP_STATUS=$(curl -s -o /dev/null -w "%{http_code}" https://$DOMAIN)

if [ $HTTP_STATUS -ne 200 ]; then
    echo "网站无法访问！状态码: $HTTP_STATUS" | mail -s "CloudControl告警" $ALERT_EMAIL
    # 尝试重启服务
    cd /opt/cloudcontrol && docker compose restart
fi

# 检查数据库连接
DB_STATUS=$(docker compose exec -T postgres pg_isready -U cloudcontrol)
if [[ $DB_STATUS != *"accepting connections"* ]]; then
    echo "数据库连接失败！" | mail -s "CloudControl数据库告警" $ALERT_EMAIL
fi

# 检查磁盘空间
DISK_USAGE=$(df -h / | awk 'NR==2 {print $5}' | sed 's/%//')
if [ $DISK_USAGE -gt 80 ]; then
    echo "磁盘使用率超过80%: ${DISK_USAGE}%" | mail -s "CloudControl磁盘告警" $ALERT_EMAIL
fi
```

设置定时任务：

```bash
chmod +x /opt/cloudcontrol/health-check.sh

# 添加到crontab（每5分钟检查一次）
crontab -e

# 添加
*/5 * * * * /opt/cloudcontrol/health-check.sh
```

## 常用运维命令

### 查看服务状态

```bash
cd /opt/cloudcontrol

# 查看所有容器状态
docker compose ps

# 查看容器详细信息
docker compose ps -a

# 查看资源使用情况
docker stats
```

### 查看日志

```bash
# 查看所有日志
docker compose logs

# 实时跟踪日志
docker compose logs -f

# 查看特定服务日志
docker compose logs backend
docker compose logs frontend
docker compose logs postgres

# 查看最近100行日志
docker compose logs --tail=100 backend
```

### 重启服务

```bash
# 重启所有服务
docker compose restart

# 重启特定服务
docker compose restart backend
docker compose restart nginx

# 停止所有服务
docker compose stop

# 启动所有服务
docker compose start

# 停止并删除容器（保留数据）
docker compose down

# 停止并删除容器和卷（清空数据）
docker compose down -v
```

### 更新应用

```bash
cd /opt/cloudcontrol

# 1. 拉取最新代码（如果使用Git）
git pull origin main

# 2. 重新构建镜像
docker compose build

# 3. 停止旧容器
docker compose down

# 4. 启动新容器
docker compose up -d

# 或者一条命令
docker compose up -d --build
```

### 备份数据库

```bash
# 创建备份目录
mkdir -p /opt/cloudcontrol/backups

# 备份数据库
docker compose exec postgres pg_dump -U cloudcontrol cloudcontrol_db > /opt/cloudcontrol/backups/backup_$(date +%Y%m%d_%H%M%S).sql

# 创建自动备份脚本
vim /opt/cloudcontrol/backup.sh
```

备份脚本内容：

```bash
#!/bin/bash
BACKUP_DIR="/opt/cloudcontrol/backups"
DATE=$(date +%Y%m%d_%H%M%S)
FILENAME="backup_$DATE.sql"

# 创建备份
docker compose -f /opt/cloudcontrol/docker-compose.yml exec -T postgres \
  pg_dump -U cloudcontrol cloudcontrol_db > "$BACKUP_DIR/$FILENAME"

# 压缩备份
gzip "$BACKUP_DIR/$FILENAME"

# 删除30天前的备份
find $BACKUP_DIR -name "backup_*.sql.gz" -mtime +30 -delete

echo "备份完成: $FILENAME.gz"
```

设置自动备份：

```bash
chmod +x /opt/cloudcontrol/backup.sh

# 每天凌晨3点自动备份
crontab -e
# 添加
0 3 * * * /opt/cloudcontrol/backup.sh >> /opt/cloudcontrol/logs/backup.log 2>&1
```

### 恢复数据库

```bash
# 从备份恢复
gunzip -c /opt/cloudcontrol/backups/backup_20251105_030000.sql.gz | \
  docker compose exec -T postgres psql -U cloudcontrol cloudcontrol_db
```

### 清理Docker资源

```bash
# 清理未使用的镜像
docker image prune -a

# 清理未使用的容器
docker container prune

# 清理未使用的网络
docker network prune

# 清理未使用的卷
docker volume prune

# 一次性清理所有
docker system prune -a --volumes
```

## 性能优化

### 1. 调整Docker资源限制

编辑 `docker-compose.yml`:

```yaml
services:
  backend:
    deploy:
      resources:
        limits:
          cpus: '2.0'
          memory: 2G
        reservations:
          cpus: '1.0'
          memory: 1G
          
  postgres:
    deploy:
      resources:
        limits:
          cpus: '1.0'
          memory: 1G
```

### 2. 优化PostgreSQL

```bash
# 进入PostgreSQL容器
docker compose exec postgres bash

# 编辑配置
vi /var/lib/postgresql/data/postgresql.conf

# 根据服务器内存调整（4GB内存示例）
shared_buffers = 1GB
effective_cache_size = 3GB
maintenance_work_mem = 256MB
checkpoint_completion_target = 0.9
wal_buffers = 16MB
default_statistics_target = 100
random_page_cost = 1.1
effective_io_concurrency = 200
work_mem = 10MB
min_wal_size = 1GB
max_wal_size = 4GB
```

### 3. 配置Redis持久化

编辑 `docker-compose.yml`:

```yaml
services:
  redis:
    command: >
      redis-server
      --requirepass your-redis-password
      --appendonly yes
      --appendfsync everysec
```

## 安全加固

### 1. 修改SSH端口

```bash
sudo vim /etc/ssh/sshd_config

# 修改端口
Port 2222

# 重启SSH
sudo systemctl restart sshd

# 更新防火墙规则
sudo ufw allow 2222/tcp
sudo ufw delete allow 22/tcp
```

### 2. 禁用root密码登录

```bash
sudo vim /etc/ssh/sshd_config

# 修改
PermitRootLogin no
PasswordAuthentication no

sudo systemctl restart sshd
```

### 3. 安装Fail2Ban

```bash
# 安装
sudo apt install -y fail2ban

# 配置
sudo cp /etc/fail2ban/jail.conf /etc/fail2ban/jail.local
sudo vim /etc/fail2ban/jail.local

# 启动
sudo systemctl start fail2ban
sudo systemctl enable fail2ban
```

## 故障排查

### 问题1：容器无法启动

```bash
# 查看容器日志
docker compose logs [service_name]

# 查看详细错误
docker compose up

# 检查端口占用
sudo netstat -tulpn | grep :8080
sudo netstat -tulpn | grep :5432
```

### 问题2：数据库连接失败

```bash
# 检查数据库状态
docker compose ps postgres

# 进入数据库容器
docker compose exec postgres bash

# 测试连接
psql -U cloudcontrol -d cloudcontrol_db

# 检查日志
docker compose logs postgres
```

### 问题3：内存不足

```bash
# 查看内存使用
free -h
docker stats

# 增加swap空间
sudo fallocate -l 4G /swapfile
sudo chmod 600 /swapfile
sudo mkswap /swapfile
sudo swapon /swapfile

# 永久启用
echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab
```

### 问题4：磁盘空间不足

```bash
# 查看磁盘使用
df -h

# 清理Docker
docker system prune -a --volumes

# 清理日志
sudo journalctl --vacuum-time=3d

# 清理旧备份
find /opt/cloudcontrol/backups -mtime +30 -delete
```

## 访问应用

部署完成后，可以通过以下方式访问：

- **HTTP**: `http://your-server-ip` 或 `http://your-domain.com`
- **HTTPS**: `https://your-domain.com`
- **pgAdmin**: `http://your-domain.com:5050`

**默认登录凭证**:
- 用户名: `admin` (或注册时设置的用户名)
- 密码: `Admin@123456` (或注册时设置的密码)

## 附录：完整部署脚本

创建自动化部署脚本：

```bash
vim /opt/cloudcontrol/deploy.sh
```

内容见下一个文件...

