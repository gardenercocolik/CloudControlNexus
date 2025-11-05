-- 用户表创建脚本
-- 版本: V1
-- 描述: 创建用户表，包含用户基本信息和角色、状态字段

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,                          -- 用户ID，自增主键
    username VARCHAR(255) NOT NULL UNIQUE,              -- 用户名，唯一约束
    password VARCHAR(255) NOT NULL,                     -- 加密后的密码
    email VARCHAR(255),                                 -- 邮箱地址
    nickname VARCHAR(100),                              -- 昵称
    role VARCHAR(50),                                   -- 用户角色（枚举字符串）：MANAGER, EDITOR, OPERATOR等
    status VARCHAR(20) DEFAULT 'ACTIVE',              -- 用户状态（枚举字符串）：ACTIVE, BANNED, TRASH
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,    -- 创建时间
    updated_at TIMESTAMP,                               -- 更新时间
    last_login TIMESTAMP,                               -- 最后登录时间
    term_id INTEGER,                                    -- 用户绑定的终端组ID
    assigned_size BIGINT,                              -- 用户分配的空间大小（字节）
    enabled BOOLEAN DEFAULT TRUE,                      -- 账户是否启用
    account_non_expired BOOLEAN DEFAULT TRUE,          -- 账户是否未过期
    account_non_locked BOOLEAN DEFAULT TRUE,           -- 账户是否未锁定
    credentials_non_expired BOOLEAN DEFAULT TRUE       -- 凭证是否未过期
);

-- 创建索引
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_status ON users(status);
CREATE INDEX idx_users_term_id ON users(term_id);
CREATE INDEX idx_users_created_at ON users(created_at);

-- 添加注释
COMMENT ON TABLE users IS '用户表';
COMMENT ON COLUMN users.id IS '用户ID，自增主键';
COMMENT ON COLUMN users.username IS '用户名，唯一约束';
COMMENT ON COLUMN users.password IS '加密后的密码';
COMMENT ON COLUMN users.email IS '邮箱地址';
COMMENT ON COLUMN users.nickname IS '昵称';
COMMENT ON COLUMN users.role IS '用户角色：MANAGER(管理员), EDITOR(编辑者), OPERATOR(操作员), CONTRIBUTOR(节目制作员), AUDITOR(审核员), SUBSCRIBER(订阅者), SUPERVISOR(监控者), INVITEE(受邀人), GUEST(未知角色), MONITOR(监控者), STATISTICIAN(统计员)';
COMMENT ON COLUMN users.status IS '用户状态：ACTIVE(激活), BANNED(封禁), TRASH(回收站)';
COMMENT ON COLUMN users.created_at IS '创建时间';
COMMENT ON COLUMN users.updated_at IS '更新时间';
COMMENT ON COLUMN users.last_login IS '最后登录时间';
COMMENT ON COLUMN users.term_id IS '用户绑定的终端组ID';
COMMENT ON COLUMN users.assigned_size IS '用户分配的空间大小（字节）';
COMMENT ON COLUMN users.enabled IS '账户是否启用';
COMMENT ON COLUMN users.account_non_expired IS '账户是否未过期';
COMMENT ON COLUMN users.account_non_locked IS '账户是否未锁定';
COMMENT ON COLUMN users.credentials_non_expired IS '凭证是否未过期';
