#!/bin/bash

# 生成自签名SSL证书的脚本
# 用于开发环境和测试环境

SSL_DIR="./docker/nginx/ssl"
CERT_FILE="$SSL_DIR/cert.pem"
KEY_FILE="$SSL_DIR/key.pem"

# 创建SSL目录
mkdir -p "$SSL_DIR"

# 检查是否已存在证书
if [ -f "$CERT_FILE" ] && [ -f "$KEY_FILE" ]; then
    echo "SSL证书已存在"
    exit 0
fi

echo "生成自签名SSL证书..."

# 生成私钥
openssl genrsa -out "$KEY_FILE" 2048

# 生成证书签名请求
openssl req -new -key "$KEY_FILE" -out "$SSL_DIR/cert.csr" -subj "/C=CN/ST=Shanghai/L=Shanghai/O=CloudControl/CN=localhost"

# 生成自签名证书
openssl x509 -req -days 365 -in "$SSL_DIR/cert.csr" -signkey "$KEY_FILE" -out "$CERT_FILE"

# 清理证书签名请求
rm "$SSL_DIR/cert.csr"

echo "SSL证书生成完成"
echo "证书文件: $CERT_FILE"
echo "私钥文件: $KEY_FILE"
echo "有效期: 365天"


