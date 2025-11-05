-- 终端表创建脚本
-- 版本: V5
-- 描述: 创建终端表，存储播控终端的详细信息

CREATE TABLE terminals (
    serial_no SERIAL PRIMARY KEY,                      -- 设备序列号，自增主键
    device_name VARCHAR(255) NOT NULL UNIQUE,          -- 设备名称，唯一约束
    password VARCHAR(255) NOT NULL,                    -- 终端账号密码（加密）
    account_name VARCHAR(255),                         -- 终端账号名称
    terminal_group_id BIGINT,                          -- 所属终端组ID
    led_description VARCHAR(255),                      -- 设备描述
    last_heartbeat TIMESTAMP,                          -- 最后心跳时间
    status VARCHAR(64),                                -- 终端状态（online/offline/sleep等）
    power_status INTEGER,                              -- 电源状态（0=睡眠, 1=唤醒）
    brightness INTEGER,                                -- 亮度（0-255）
    colortemp INTEGER,                                 -- 色温（2000-10000）
    volume INTEGER,                                    -- 音量（0-15）
    input_mode VARCHAR(64),                            -- 信号源（hdmi/dvi）
    language VARCHAR(64),                              -- 语言设置
    country VARCHAR(64),                               -- 地区设置
    timezone_id VARCHAR(64),                           -- 时区ID
    timezone REAL,                                     -- 时区偏移
    is_auto_time INTEGER,                              -- 是否自动同步时间（0=否, 1=是）
    program VARCHAR(255),                              -- 当前播放节目名
    program_type VARCHAR(64),                          -- 节目来源类型
    gps_report_interval INTEGER,                       -- GPS上报间隔（秒）
    sensor_report_interval INTEGER,                    -- 监控上报间隔（秒）
    content_report_status INTEGER,                     -- 内容上报开关（0=关, 1=开）
    log_report VARCHAR(64),                            -- 日志上报开关（on/off）
    rotate_program_vsns_report VARCHAR(64),            -- 轮播节目名上报开关（on/off）
    lat REAL,                                          -- GPS纬度
    lng REAL,                                          -- GPS经度
    extra TEXT,                                        -- 扩展字段（JSON格式）
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,    -- 创建时间
    updated_at TIMESTAMP,                              -- 更新时间
    CONSTRAINT fk_terminal_group 
        FOREIGN KEY (terminal_group_id) 
        REFERENCES terminal_groups(id) 
        ON DELETE SET NULL
);

-- 创建索引
CREATE INDEX idx_terminals_device_name ON terminals(device_name);
CREATE INDEX idx_terminals_status ON terminals(status);
CREATE INDEX idx_terminals_terminal_group_id ON terminals(terminal_group_id);
CREATE INDEX idx_terminals_last_heartbeat ON terminals(last_heartbeat);
CREATE INDEX idx_terminals_created_at ON terminals(created_at);
CREATE INDEX idx_terminals_program ON terminals(program);

-- 添加注释
COMMENT ON TABLE terminals IS '终端设备表';
COMMENT ON COLUMN terminals.serial_no IS '设备序列号，自增主键';
COMMENT ON COLUMN terminals.device_name IS '设备名称，唯一标识';
COMMENT ON COLUMN terminals.password IS '终端账号密码（加密存储）';
COMMENT ON COLUMN terminals.account_name IS '终端账号名称';
COMMENT ON COLUMN terminals.terminal_group_id IS '所属终端组ID';
COMMENT ON COLUMN terminals.led_description IS '设备描述信息';
COMMENT ON COLUMN terminals.last_heartbeat IS '最后心跳时间，用于判断在线状态';
COMMENT ON COLUMN terminals.status IS '终端状态：online(在线), offline(离线), sleep(睡眠), maintenance(维护中)';
COMMENT ON COLUMN terminals.power_status IS '电源状态：0=睡眠, 1=唤醒';
COMMENT ON COLUMN terminals.brightness IS '屏幕亮度：0-255';
COMMENT ON COLUMN terminals.colortemp IS '色温：2000-10000';
COMMENT ON COLUMN terminals.volume IS '音量：0-15';
COMMENT ON COLUMN terminals.input_mode IS '信号源：hdmi/dvi';
COMMENT ON COLUMN terminals.lat IS 'GPS纬度';
COMMENT ON COLUMN terminals.lng IS 'GPS经度';
COMMENT ON COLUMN terminals.extra IS '扩展字段，JSON格式存储额外信息';
COMMENT ON COLUMN terminals.created_at IS '终端注册时间';
COMMENT ON COLUMN terminals.updated_at IS '信息更新时间';

