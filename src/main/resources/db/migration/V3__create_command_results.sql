-- 指令结果表创建脚本
-- 版本: V3
-- 描述: 创建指令执行结果表，用于存储指令执行的详细结果信息

CREATE TABLE command_results (
    id BIGSERIAL PRIMARY KEY,                          -- 结果ID，自增主键
    command_id BIGINT NOT NULL,                        -- 关联的指令ID
    exit_code INTEGER,                                 -- 退出码
    stdout TEXT,                                       -- 标准输出
    stderr TEXT,                                       -- 标准错误输出
    started_at TIMESTAMP,                              -- 开始执行时间
    finished_at TIMESTAMP,                             -- 完成执行时间
    duration_ms BIGINT,                                -- 执行耗时（毫秒）
    error_message VARCHAR(1000),                       -- 错误信息
    environment TEXT,                                  -- 执行环境信息
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,    -- 创建时间
    CONSTRAINT fk_command_result_command 
        FOREIGN KEY (command_id) 
        REFERENCES commands(id) 
        ON DELETE CASCADE
);

-- 创建索引
CREATE INDEX idx_command_results_command_id ON command_results(command_id);
CREATE INDEX idx_command_results_exit_code ON command_results(exit_code);
CREATE INDEX idx_command_results_created_at ON command_results(created_at);
CREATE INDEX idx_command_results_started_at ON command_results(started_at);
CREATE INDEX idx_command_results_finished_at ON command_results(finished_at);

-- 添加注释
COMMENT ON TABLE command_results IS '指令执行结果表';
COMMENT ON COLUMN command_results.id IS '结果ID，自增主键';
COMMENT ON COLUMN command_results.command_id IS '关联的指令ID';
COMMENT ON COLUMN command_results.exit_code IS '退出码，0表示成功';
COMMENT ON COLUMN command_results.stdout IS '标准输出内容';
COMMENT ON COLUMN command_results.stderr IS '标准错误输出内容';
COMMENT ON COLUMN command_results.started_at IS '开始执行时间';
COMMENT ON COLUMN command_results.finished_at IS '完成执行时间';
COMMENT ON COLUMN command_results.duration_ms IS '执行耗时（毫秒）';
COMMENT ON COLUMN command_results.error_message IS '错误信息描述';
COMMENT ON COLUMN command_results.environment IS '执行环境信息（JSON格式）';
COMMENT ON COLUMN command_results.created_at IS '记录创建时间';

