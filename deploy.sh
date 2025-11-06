#!/bin/bash

#############################################
# CloudControl Nexus 一键部署脚本
# 适用于 Ubuntu 20.04/22.04
#############################################

set -e  # 遇到错误立即退出

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查是否为root用户
check_root() {
    if [ "$EUID" -eq 0 ]; then
        log_error "请不要使用root用户运行此脚本"
        exit 1
    fi
}

# 检查操作系统
check_os() {
    if [ -f /etc/os-release ]; then
        . /etc/os-release
        OS=$NAME
        VER=$VERSION_ID
        log_info "检测到操作系统: $OS $VER"
    else
        log_error "无法检测操作系统"
        exit 1
    fi
}

# 安装Docker
install_docker() {
    if command -v docker &> /dev/null; then
        log_info "Docker已安装，版本: $(docker --version)"
        return
    fi

    log_info "开始安装Docker..."
    
    # 卸载旧版本
    sudo apt remove -y docker docker-engine docker.io containerd runc 2>/dev/null || true

    # 安装依赖
    sudo apt update
    sudo apt install -y \
        ca-certificates \
        curl \
        gnupg \
        lsb-release

    # 添加Docker GPG密钥
    sudo mkdir -p /etc/apt/keyrings
    curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg

    # 添加Docker仓库
    echo \
      "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu \
      $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

    # 安装Docker
    sudo apt update
    sudo apt install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

    # 启动Docker
    sudo systemctl start docker
    sudo systemctl enable docker

    # 添加当前用户到docker组
    sudo usermod -aG docker $USER

    log_info "Docker安装完成"
}

# 配置防火墙
setup_firewall() {
    log_info "配置防火墙..."
    
    sudo apt install -y ufw
    
    # 允许SSH
    sudo ufw allow 22/tcp
    
    # 允许HTTP/HTTPS
    sudo ufw allow 80/tcp
    sudo ufw allow 443/tcp
    
    # 启用防火墙
    echo "y" | sudo ufw enable
    
    log_info "防火墙配置完成"
}

# 创建项目目录
setup_directories() {
    log_info "创建项目目录..."
    
    PROJECT_DIR="/opt/cloudcontrol"
    sudo mkdir -p $PROJECT_DIR
    sudo chown -R $USER:$USER $PROJECT_DIR
    
    mkdir -p $PROJECT_DIR/data/postgres
    mkdir -p $PROJECT_DIR/data/redis
    mkdir -p $PROJECT_DIR/logs
    mkdir -p $PROJECT_DIR/backups
    
    log_info "目录创建完成"
}

# 配置环境变量
setup_env() {
    log_info "配置环境变量..."
    
    cat > /opt/cloudcontrol/.env << EOF
# 数据库配置
POSTGRES_PASSWORD=$(openssl rand -base64 32)
POSTGRES_DB=cloudcontrol_db
POSTGRES_USER=cloudcontrol

# Redis配置
REDIS_PASSWORD=$(openssl rand -base64 32)

# 应用配置
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=production
EOF

    log_info "环境变量配置完成"
}

# 拉取代码或传输文件
deploy_code() {
    log_info "部署代码..."
    
    cd /opt/cloudcontrol
    
    # 如果是Git仓库
    if [ -d ".git" ]; then
        git pull origin main
    else
        log_warn "请手动上传项目文件到 /opt/cloudcontrol"
        read -p "文件已上传？[y/N] " -n 1 -r
        echo
        if [[ ! $REPLY =~ ^[Yy]$ ]]; then
            log_error "部署取消"
            exit 1
        fi
    fi
}

# 构建和启动服务
start_services() {
    log_info "构建和启动服务..."
    
    cd /opt/cloudcontrol
    
    # 构建镜像
    docker compose build
    
    # 启动服务
    docker compose up -d
    
    log_info "等待服务启动..."
    sleep 30
    
    # 检查服务状态
    docker compose ps
}

# 配置自动启动
setup_autostart() {
    log_info "配置自动启动..."
    
    sudo tee /etc/systemd/system/cloudcontrol.service > /dev/null << EOF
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
User=$USER
Group=$USER

[Install]
WantedBy=multi-user.target
EOF

    sudo systemctl daemon-reload
    sudo systemctl enable cloudcontrol
    
    log_info "自动启动配置完成"
}

# 配置备份
setup_backup() {
    log_info "配置自动备份..."
    
    cat > /opt/cloudcontrol/backup.sh << 'EOF'
#!/bin/bash
BACKUP_DIR="/opt/cloudcontrol/backups"
DATE=$(date +%Y%m%d_%H%M%S)
FILENAME="backup_$DATE.sql"

docker compose -f /opt/cloudcontrol/docker-compose.yml exec -T postgres \
  pg_dump -U cloudcontrol cloudcontrol_db > "$BACKUP_DIR/$FILENAME"

gzip "$BACKUP_DIR/$FILENAME"
find $BACKUP_DIR -name "backup_*.sql.gz" -mtime +30 -delete

echo "备份完成: $FILENAME.gz"
EOF

    chmod +x /opt/cloudcontrol/backup.sh
    
    # 添加定时任务
    (crontab -l 2>/dev/null; echo "0 3 * * * /opt/cloudcontrol/backup.sh >> /opt/cloudcontrol/logs/backup.log 2>&1") | crontab -
    
    log_info "自动备份配置完成（每天凌晨3点）"
}

# 显示部署信息
show_info() {
    echo ""
    echo "========================================"
    echo "  CloudControl Nexus 部署完成！"
    echo "========================================"
    echo ""
    echo "访问地址: http://$(curl -s ifconfig.me)"
    echo ""
    echo "默认管理员账号:"
    echo "  用户名: admin"
    echo "  密码: Admin@123456"
    echo "  （首次访问需要注册）"
    echo ""
    echo "数据库信息:"
    echo "  主机: localhost"
    echo "  端口: 5432"
    echo "  数据库: cloudcontrol_db"
    echo "  用户名: cloudcontrol"
    echo "  密码: 见 /opt/cloudcontrol/.env"
    echo ""
    echo "常用命令:"
    echo "  查看服务状态: cd /opt/cloudcontrol && docker compose ps"
    echo "  查看日志: docker compose logs -f"
    echo "  重启服务: docker compose restart"
    echo "  停止服务: docker compose stop"
    echo ""
    echo "重要提示:"
    echo "  1. 请修改默认密码！"
    echo "  2. 建议配置HTTPS（参考文档）"
    echo "  3. 定期备份数据库"
    echo ""
    echo "文档: /opt/cloudcontrol/docs/UBUNTU_DEPLOYMENT.md"
    echo "========================================"
}

# 主函数
main() {
    log_info "开始部署 CloudControl Nexus..."
    
    check_root
    check_os
    install_docker
    setup_firewall
    setup_directories
    setup_env
    deploy_code
    start_services
    setup_autostart
    setup_backup
    show_info
    
    log_info "部署完成！如需重新加载Docker组权限，请执行: newgrp docker"
}

# 执行主函数
main
