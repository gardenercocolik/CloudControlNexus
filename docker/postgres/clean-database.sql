-- 清空数据库和所有迁移记录脚本
-- 确保V1、V2等迁移记录无痕迹

-- 1. 断开所有活动连接（除了当前连接）
-- 注意：这个操作可能会中断其他连接，但不影响当前脚本执行
DO $$
DECLARE
    r RECORD;
BEGIN
    FOR r IN (
        SELECT pid 
        FROM pg_stat_activity 
        WHERE datname = 'cloud_control_nexus'
          AND pid <> pg_backend_pid()
          AND state = 'active'
    ) LOOP
        PERFORM pg_terminate_backend(r.pid);
    END LOOP;
END $$;

-- 2. 删除public schema中的所有表（包括Flyway历史表）
DO $$
DECLARE
    r RECORD;
    table_count INTEGER := 0;
BEGIN
    -- 获取所有表名并删除
    FOR r IN (SELECT tablename FROM pg_tables WHERE schemaname = 'public') LOOP
        EXECUTE 'DROP TABLE IF EXISTS public.' || quote_ident(r.tablename) || ' CASCADE';
        table_count := table_count + 1;
    END LOOP;
    
    RAISE NOTICE '已删除 % 个表', table_count;
END $$;

-- 3. 删除所有序列（如果有）
DO $$
DECLARE
    r RECORD;
BEGIN
    FOR r IN (SELECT sequence_name FROM information_schema.sequences WHERE sequence_schema = 'public') LOOP
        EXECUTE 'DROP SEQUENCE IF EXISTS public.' || quote_ident(r.sequence_name) || ' CASCADE';
    END LOOP;
END $$;

-- 4. 删除所有视图（如果有）
DO $$
DECLARE
    r RECORD;
BEGIN
    FOR r IN (SELECT table_name FROM information_schema.views WHERE table_schema = 'public') LOOP
        EXECUTE 'DROP VIEW IF EXISTS public.' || quote_ident(r.table_name) || ' CASCADE';
    END LOOP;
END $$;

-- 5. 删除所有函数（如果有）
DO $$
DECLARE
    r RECORD;
BEGIN
    FOR r IN (
        SELECT routine_name 
        FROM information_schema.routines 
        WHERE routine_schema = 'public' 
        AND routine_type = 'FUNCTION'
    ) LOOP
        EXECUTE 'DROP FUNCTION IF EXISTS public.' || quote_ident(r.routine_name) || ' CASCADE';
    END LOOP;
END $$;

-- 6. 验证Flyway历史表已被删除
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.tables 
        WHERE table_schema = 'public' 
        AND table_name = 'flyway_schema_history'
    ) THEN
        RAISE WARNING 'Flyway历史表仍然存在！';
    ELSE
        RAISE NOTICE '✅ Flyway历史表已成功删除';
    END IF;
END $$;

-- 7. 显示清理结果
DO $$
DECLARE
    remaining_count INTEGER;
    remaining_tables TEXT;
BEGIN
    SELECT COUNT(*) INTO remaining_count
    FROM pg_tables 
    WHERE schemaname = 'public';
    
    SELECT string_agg(tablename, ', ') INTO remaining_tables
    FROM pg_tables 
    WHERE schemaname = 'public';
    
    IF remaining_count = 0 THEN
        RAISE NOTICE '✅ 数据库清理完成！所有表和迁移记录已删除。';
        RAISE NOTICE '   剩余表数量: %', remaining_count;
    ELSE
        RAISE WARNING '⚠️  仍有 % 个表存在: %', remaining_count, COALESCE(remaining_tables, '未知');
    END IF;
END $$;

-- 8. 显示最终状态
SELECT 
    COUNT(*) as remaining_tables,
    COALESCE(string_agg(tablename, ', '), '无') as table_names
FROM pg_tables 
WHERE schemaname = 'public';

