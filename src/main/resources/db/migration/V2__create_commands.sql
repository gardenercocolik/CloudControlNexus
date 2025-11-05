-- 指令表创建脚本
-- 版本: V2
-- 描述: 创建指令表，用于存储发送给终端的指令

CREATE TABLE commands (
    id BIGSERIAL PRIMARY KEY,                          -- 指令ID，自增主键
    terminal_id INTEGER NOT NULL,                      -- 终端ID（关联终端表）
    cmd_num INTEGER NOT NULL,                          -- 指令类型编号（对应CommandType枚举）
    cmd_type VARCHAR(50),                              -- 指令类型名称
    status VARCHAR(20) DEFAULT 'PENDING',              -- 指令状态：PENDING, EXECUTING, SUCCESS, FAILED, CANCELLED
    method VARCHAR(10),                                -- HTTP方法：GET, POST, PUT, DELETE
    request_url VARCHAR(500),                          -- 请求URL
    request_body TEXT,                                 -- 请求体内容
    response_body TEXT,                                -- 响应体内容
    response_code INTEGER,                             -- HTTP响应码
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,    -- 创建时间
    updated_at TIMESTAMP,                              -- 更新时间
    executed_at TIMESTAMP,                             -- 执行时间
    user_id BIGINT                                     -- 创建指令的用户ID
);

-- 创建索引
CREATE INDEX idx_commands_terminal_id ON commands(terminal_id);
CREATE INDEX idx_commands_cmd_num ON commands(cmd_num);
CREATE INDEX idx_commands_status ON commands(status);
CREATE INDEX idx_commands_created_at ON commands(created_at);
CREATE INDEX idx_commands_user_id ON commands(user_id);

-- 添加注释
COMMENT ON TABLE commands IS '指令表';
COMMENT ON COLUMN commands.id IS '指令ID，自增主键';
COMMENT ON COLUMN commands.terminal_id IS '终端ID';
COMMENT ON COLUMN commands.cmd_num IS '指令类型编号：0=亮度, 1=升级, 2=重启, 3=截屏, 4=睡眠, 5=唤醒, 等';
COMMENT ON COLUMN commands.cmd_type IS '指令类型名称';
COMMENT ON COLUMN commands.status IS '指令状态：PENDING(待执行), EXECUTING(执行中), SUCCESS(成功), FAILED(失败), CANCELLED(已取消)';
COMMENT ON COLUMN commands.method IS 'HTTP方法';
COMMENT ON COLUMN commands.request_url IS '请求URL';
COMMENT ON COLUMN commands.request_body IS '请求体内容';
COMMENT ON COLUMN commands.response_body IS '响应体内容';
COMMENT ON COLUMN commands.response_code IS 'HTTP响应码';
COMMENT ON COLUMN commands.created_at IS '创建时间';
COMMENT ON COLUMN commands.updated_at IS '更新时间';
COMMENT ON COLUMN commands.executed_at IS '执行时间';
COMMENT ON COLUMN commands.user_id IS '创建指令的用户ID';

