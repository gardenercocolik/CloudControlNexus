#!/bin/bash

# Cloud Control Nexus 构建脚本

set -e

echo "🚀 开始构建 Cloud Control Nexus..."

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 检查Docker是否安装
if ! command -v docker &> /dev/null; then
    echo -e "${RED}❌ Docker 未安装，请先安装 Docker${NC}"
    exit 1
fi

# 检查Docker Compose是否安装
if ! command -v docker-compose &> /dev/null; then
    echo -e "${RED}❌ Docker Compose 未安装，请先安装 Docker Compose${NC}"
    exit 1
fi

# 创建必要的目录
echo -e "${BLUE}📁 创建必要的目录...${NC}"
mkdir -p logs uploads docker/nginx/ssl

echo -e "${BLUE}📦 构建后端应用...${NC}"

# 构建后端镜像
docker build -f Dockerfile.backend -t cloud-control-nexus/backend:latest .

if [ $? -ne 0 ]; then
    echo -e "${RED}❌ 后端镜像构建失败${NC}"
    exit 1
fi

echo -e "${BLUE}🎨 构建前端应用...${NC}"

# 构建前端镜像
docker build -f Dockerfile.frontend -t cloud-control-nexus/frontend:latest .

if [ $? -ne 0 ]; then
    echo -e "${RED}❌ 前端镜像构建失败${NC}"
    exit 1
fi

echo -e "${GREEN}✅ 镜像构建完成！${NC}"

# 生成SSL证书
echo -e "${BLUE}🔐 生成SSL证书...${NC}"

SSL_DIR="./docker/nginx/ssl"
CERT_FILE="$SSL_DIR/cert.pem"
KEY_FILE="$SSL_DIR/key.pem"

# 检查证书是否已存在
if [ -f "$CERT_FILE" ] && [ -f "$KEY_FILE" ]; then
    echo -e "${YELLOW}  SSL证书已存在，跳过生成${NC}"
else
    # 使用 Docker 容器生成 SSL 证书（确保 openssl 可用）
    docker run --rm \
        -v "$(pwd)/docker/nginx/ssl:/ssl" \
        alpine sh -c "apk add --no-cache openssl && \
        openssl genrsa -out /ssl/key.pem 2048 && \
        openssl req -new -key /ssl/key.pem -out /ssl/cert.csr -subj '/C=CN/ST=Shanghai/L=Shanghai/O=CloudControl/CN=localhost' && \
        openssl x509 -req -days 365 -in /ssl/cert.csr -signkey /ssl/key.pem -out /ssl/cert.pem && \
        rm /ssl/cert.csr && \
        echo 'SSL证书生成成功'"
    
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✅ SSL证书生成完成！${NC}"
    else
        echo -e "${YELLOW}⚠️  SSL证书生成失败，nginx 容器可能无法启动 HTTPS${NC}"
    fi
fi

echo -e "${YELLOW}📋 构建摘要:${NC}"
echo "  - 后端镜像: cloud-control-nexus/backend:latest"
echo "  - 前端镜像: cloud-control-nexus/frontend:latest"
echo "  - SSL证书: docker/nginx/ssl/"

echo -e "${GREEN}🎉 构建完成！使用以下命令启动服务：${NC}"
echo "  docker-compose up -d"


