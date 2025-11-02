#!/bin/bash

# Cloud Control Nexus 重新部署脚本
# 用于更新现有服务：停止 -> 重新构建 -> 启动 -> 健康检查
# 
# 首次部署请使用：
#   ./build.sh && docker-compose up -d
#
# 使用示例：
#   ./deploy.sh              # 生产环境重新部署
#   ./deploy.sh development  # 开发环境重新部署

set -e

echo "🚀 Cloud Control Nexus 重新部署脚本"
echo "=========================================="

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# 检查参数
ENVIRONMENT=${1:-production}
echo -e "${BLUE}📍 部署环境: $ENVIRONMENT${NC}"

# 停止现有服务
echo -e "${YELLOW}🛑 停止现有服务...${NC}"
docker-compose down

# 重新构建和启动服务
echo -e "${BLUE}🔄 重新构建并启动服务...${NC}"
if [ "$ENVIRONMENT" = "development" ] || [ "$ENVIRONMENT" = "dev" ]; then
    docker-compose --profile dev up -d --build
    echo -e "${GREEN}✅ 开发环境部署完成！${NC}"
    echo ""
    echo -e "${BLUE}🌐 服务地址:${NC}"
    echo "  - 前端应用: http://localhost"
    echo "  - 后端API: http://localhost:8080/api"
    echo "  - API文档: http://localhost:8080/api/actuator"
    echo "  - 数据库管理: http://localhost:5050"
    echo "  - 健康检查: http://localhost/health"
else
    docker-compose up -d --build
    echo -e "${GREEN}✅ 生产环境部署完成！${NC}"
    echo ""
    echo -e "${BLUE}🌐 服务地址:${NC}"
    echo "  - 主站点: https://localhost (需要配置SSL)"
    echo "  - HTTP重定向: http://localhost → https://localhost"
    echo "  - 健康检查: https://localhost/health"
fi

# 等待服务启动
echo -e "${YELLOW}⏳ 等待服务启动...${NC}"
sleep 10

# 检查服务状态
echo -e "${BLUE}🔍 检查服务状态...${NC}"
docker-compose ps

# 健康检查
echo -e "${BLUE}💚 运行健康检查...${NC}"

# 检查后端健康状态
if docker-compose exec backend curl -f http://localhost:8080/api/actuator/health &>/dev/null; then
    echo -e "${GREEN}✅ 后端服务正常${NC}"
else
    echo -e "${RED}❌ 后端服务异常${NC}"
fi

# 检查前端健康状态
if curl -f http://localhost/health &>/dev/null; then
    echo -e "${GREEN}✅ 前端服务正常${NC}"
else
    echo -e "${RED}❌ 前端服务异常${NC}"
fi

# 检查数据库连接
if docker-compose exec postgres pg_isready -U nexus_user -d cloud_control_nexus &>/dev/null; then
    echo -e "${GREEN}✅ 数据库连接正常${NC}"
else
    echo -e "${RED}❌ 数据库连接异常${NC}"
fi

# 显示日志
echo -e "${YELLOW}📄 最近日志:${NC}"
docker-compose logs --tail=20

echo -e "${GREEN}🎉 部署完成！${NC}"
echo ""
echo -e "${BLUE}📚 常用命令:${NC}"
echo "  查看日志: docker-compose logs -f"
echo "  重启服务: docker-compose restart"
echo "  停止服务: docker-compose down"
echo "  更新服务: docker-compose up -d --build"


