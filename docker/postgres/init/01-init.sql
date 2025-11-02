-- PostgreSQL 初始化脚本
-- 创建数据库和用户

-- 创建数据库
CREATE DATABASE cloud_control_nexus;

-- 连接到新数据库
\c cloud_control_nexus;

-- 创建用户
CREATE USER nexus_user WITH PASSWORD 'nexus_password';

-- 授予权限
GRANT ALL PRIVILEGES ON DATABASE cloud_control_nexus TO nexus_user;

-- 切换到新用户
SET ROLE nexus_user;

-- 创建扩展
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_stat_statements";

-- 设置时区
SET timezone = 'Asia/Shanghai';

-- 显示配置信息
SELECT
    version() as postgres_version,
    current_database() as database_name,
    current_user as current_user,
    now() as current_time;
