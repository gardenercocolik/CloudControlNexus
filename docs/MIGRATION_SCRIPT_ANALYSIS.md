# 数据库迁移脚本对比分析

## 📍 V1-V3 脚本位置

**位置**: `src/main/resources/db/migration/`

**文件列表**:
- `V1__Create_Users_and_Roles_Tables.sql` - 创建用户和角色表
- `V2__Create_Terminal_Tables.sql` - 创建终端相关表
- `V3__Create_Media_And_Program_Tables.sql` - 创建媒体和节目表

**创建时间**: 2025年10月24日（项目初始化时创建）

**状态**: ✅ 已执行（数据库中存在这些表）

## 🔍 新旧迁移脚本对比

### 1. Users 表对比

**新项目 (V1)**:
```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    phone VARCHAR(20),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    account_non_expired BOOLEAN NOT NULL DEFAULT TRUE,
    account_non_locked BOOLEAN NOT NULL DEFAULT TRUE,
    credentials_non_expired BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

**旧代码 (V1)**:
```sql
CREATE TABLE users (
    id SERIAL PRIMARY KEY,                              -- 类型不同：SERIAL vs BIGSERIAL
    username VARCHAR(255) NOT NULL UNIQUE,              -- 长度不同：255 vs 50
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255),                                 -- 可为空 vs 非空唯一
    nickname VARCHAR(100),                              -- 新项目没有
    role VARCHAR(255),                                  -- 新项目使用roles表
    status VARCHAR(255),                                -- 新项目没有
    created_at TIMESTAMP,                               -- 没有默认值
    last_login TIMESTAMP,                               -- 新项目没有
    term_id INTEGER,                                    -- 新项目没有
    assigned_size BIGINT                                -- 新项目没有
);
```

**差异总结**:
- ⚠️ ID类型不同：`SERIAL` vs `BIGSERIAL`
- ⚠️ 字段差异较大：旧代码有 `nickname`, `role`, `status`, `last_login`, `term_id`, `assigned_size`
- ⚠️ 新项目使用角色表关联，旧代码使用字符串字段

### 2. Terminals 表对比

**新项目 (V2)**:
```sql
CREATE TABLE terminals (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL DEFAULT 'OFFLINE',
    ip_address VARCHAR(45),
    location VARCHAR(255),
    description TEXT,
    last_heartbeat TIMESTAMP,
    version VARCHAR(50),
    mac_address VARCHAR(17),
    serial_number VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

**旧代码 (V3)**:
```sql
CREATE TABLE terminals (
    serial_no INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,  -- 主键名不同
    device_name VARCHAR(255) NOT NULL UNIQUE,                    -- 字段名不同
    password VARCHAR(255) NOT NULL,                              -- 新项目没有
    account_name VARCHAR(255),                                    -- 新项目没有
    led_description VARCHAR(255),                                 -- 新项目没有
    last_heartbeat TIMESTAMP,
    status VARCHAR(64),                                          -- 没有默认值
    power_status INTEGER,                                         -- 新项目没有
    brightness INTEGER,                                           -- 新项目没有
    colortemp INTEGER,                                           -- 新项目没有
    volume INTEGER,                                               -- 新项目没有
    -- ... 还有很多字段新项目没有
    extra TEXT
);
```

**差异总结**:
- ⚠️ 主键名不同：`id` vs `serial_no`
- ⚠️ 字段名不同：`name` vs `device_name`, `code` 不存在
- ⚠️ 旧代码字段更多：包含大量终端配置字段（亮度、色温、音量等）
- ⚠️ 旧代码有 `password` 字段，新项目没有

### 3. 旧代码独有的表

**旧代码有但新项目没有的表**:
- `terminal_groups` (V2) - 终端组表
- `commands` (V4) - 命令表（新项目V3有但结构不同）
- `command_results` (V6) - 命令结果表
- `user_terminal_groups` (V5) - 用户终端组关联表
- `terminal_tags` (V12) - 终端标签表
- `terminal_tag_relations` (V13) - 终端标签关联表
- `program_terminal_relations` (V11) - 节目终端关联表
- `tus_upload` (V8) - TUS上传表

## 💡 建议处理方案

### 方案A：保留新项目的V1-V3，旧代码从V4开始（推荐）

**优点**:
- ✅ 不破坏现有数据库结构
- ✅ 保留新项目的设计（更规范）
- ✅ 后续迁移脚本补充缺失的表和字段

**步骤**:
1. 保留 `V1-V3` 不变
2. 旧代码迁移脚本重新编号：
   - `V1__create_users.sql` → **删除**（已由V1创建）
   - `V2__create_terminal_groups.sql` → `V4__create_terminal_groups.sql`
   - `V3__create_terminals.sql` → **需要修改**（补充字段）
   - `V4__create_commands.sql` → `V5__create_commands.sql`
   - ... 以此类推

3. 创建补充脚本：
   - `V4__add_terminal_fields.sql` - 补充终端表缺失字段
   - `V5__create_terminal_groups.sql` - 创建终端组表
   - `V6__create_commands.sql` - 创建命令表（如果结构不同）

### 方案B：删除新项目的V1-V3，使用旧代码的V1-V15

**优点**:
- ✅ 使用旧代码的完整表结构
- ✅ 包含所有业务字段

**缺点**:
- ❌ 需要清空数据库重新迁移
- ❌ 新项目的User实体可能需要调整

**步骤**:
1. 备份数据库
2. 删除或重命名 `V1-V3`
3. 使用旧代码的迁移脚本
4. 清空数据库重新执行迁移

### 方案C：合并表结构（最复杂）

**步骤**:
1. 对比每个表的字段
2. 创建合并后的迁移脚本
3. 保留两个版本都有的字段
4. 添加缺失的字段

## 🎯 推荐方案：方案A

### 实施步骤

1. **分析现有表结构**
   ```sql
   -- 查看现有表结构
   \d terminals
   \d users
   ```

2. **创建补充迁移脚本**
   - `V4__add_terminal_missing_fields.sql` - 补充终端表字段
   - `V5__create_terminal_groups.sql` - 创建终端组表
   - `V6__create_command_results.sql` - 创建命令结果表
   - ... 等等

3. **调整旧代码实体类**
   - 修改 `Terminal` 实体，使用 `id` 而不是 `serial_no`
   - 调整字段名匹配新表结构

## 📋 迁移脚本映射表

| 旧代码版本 | 新编号 | 脚本名称 | 状态 |
|-----------|--------|---------|------|
| V1 | ❌ 删除 | create_users | 已由V1创建 |
| V2 | V4 | create_terminal_groups | ✅ 需要创建 |
| V3 | ❌ 修改 | create_terminals | ⚠️ 需要补充字段 |
| V4 | V5 | create_commands | ✅ 需要创建 |
| V5 | V6 | create_user_terminal_groups | ✅ 需要创建 |
| V6 | V7 | create_command_results | ✅ 需要创建 |
| V7 | V8 | add_terminal_created_at | ⚠️ 可能已存在 |
| V8 | V9 | create_tus_upload | ✅ 需要创建 |
| V9 | V10 | create_programs | ⚠️ 已由V3创建，需对比 |
| V10 | V11 | create_media | ⚠️ 已由V3创建，需对比 |
| V11 | V12 | create_program_terminal_relations | ✅ 需要创建 |
| V12 | V13 | create_terminal_tags | ✅ 需要创建 |
| V13 | V14 | create_terminal_tag_relations | ✅ 需要创建 |
| V14 | V15 | add_missing_terminal_fields | ✅ 需要创建 |
| V15 | V16 | add_missing_program_fields | ✅ 需要创建 |

## ⚠️ 注意事项

1. **不要直接删除V1-V3**
   - 数据库已经执行了这些脚本
   - 删除会导致Flyway版本冲突

2. **先对比再迁移**
   - 对比表结构差异
   - 确认哪些字段需要补充

3. **测试环境先行**
   - 在测试环境验证迁移脚本
   - 确认无误后再应用到生产环境

4. **备份数据**
   - 迁移前备份数据库
   - 保留迁移脚本版本

## 🔧 下一步操作

1. **对比表结构详细差异**
   ```bash
   # 查看现有表结构
   docker exec cloud-control-nexus-postgres psql -U nexus_user -d cloud_control_nexus -c "\d terminals"
   ```

2. **创建补充字段脚本**
   - 基于旧代码的字段，创建ALTER TABLE脚本

3. **重新编号迁移脚本**
   - 将旧代码的V4-V15重新编号为V4-V16

4. **测试迁移**
   - 在测试环境执行迁移脚本
   - 验证表结构正确性

