-- 终端组表创建脚本
-- 版本: V4
-- 描述: 创建终端组表，支持层级结构管理

CREATE TABLE terminal_groups (
    id BIGSERIAL PRIMARY KEY,                          -- 终端组ID，自增主键
    name VARCHAR(100) NOT NULL,                        -- 终端组名称
    description VARCHAR(500),                          -- 终端组描述
    parent_id BIGINT,                                  -- 父级终端组ID（支持层级）
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,    -- 创建时间
    updated_at TIMESTAMP,                              -- 更新时间
    sort_order INTEGER,                                -- 排序字段
    enabled BOOLEAN NOT NULL DEFAULT TRUE,             -- 是否启用
    CONSTRAINT fk_terminal_group_parent 
        FOREIGN KEY (parent_id) 
        REFERENCES terminal_groups(id) 
        ON DELETE SET NULL
);

-- 创建索引
CREATE INDEX idx_terminal_groups_parent_id ON terminal_groups(parent_id);
CREATE INDEX idx_terminal_groups_name ON terminal_groups(name);
CREATE INDEX idx_terminal_groups_enabled ON terminal_groups(enabled);
CREATE INDEX idx_terminal_groups_created_at ON terminal_groups(created_at);

-- 添加注释
COMMENT ON TABLE terminal_groups IS '终端组表，支持层级结构';
COMMENT ON COLUMN terminal_groups.id IS '终端组ID，自增主键';
COMMENT ON COLUMN terminal_groups.name IS '终端组名称';
COMMENT ON COLUMN terminal_groups.description IS '终端组描述';
COMMENT ON COLUMN terminal_groups.parent_id IS '父级终端组ID，支持层级结构';
COMMENT ON COLUMN terminal_groups.created_at IS '创建时间';
COMMENT ON COLUMN terminal_groups.updated_at IS '更新时间';
COMMENT ON COLUMN terminal_groups.sort_order IS '排序字段';
COMMENT ON COLUMN terminal_groups.enabled IS '是否启用';

