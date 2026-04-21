-- =============================================
-- 修复公告表缺失的字段
-- 问题：announcement 表缺少多个字段
-- 原因：CREATE TABLE IF NOT EXISTS 不会修改已存在的表
-- 缺失字段：room_id, is_active, start_time, end_time, create_by
-- =============================================

-- 使用存储过程安全添加字段
DELIMITER //
DROP PROCEDURE IF EXISTS add_announcement_columns//
CREATE PROCEDURE add_announcement_columns()
BEGIN
    -- 添加 room_id 字段（如果不存在）
    IF NOT EXISTS (SELECT * FROM information_schema.columns 
                   WHERE table_schema = DATABASE() 
                   AND table_name = 'announcement' 
                   AND column_name = 'room_id') THEN
        ALTER TABLE `announcement` 
        ADD COLUMN `room_id` BIGINT(20) COMMENT '关联自习室ID（自习室公告时使用）' 
        AFTER `type`;
    END IF;
    
    -- 添加 is_active 字段（如果不存在）
    IF NOT EXISTS (SELECT * FROM information_schema.columns 
                   WHERE table_schema = DATABASE() 
                   AND table_name = 'announcement' 
                   AND column_name = 'is_active') THEN
        ALTER TABLE `announcement` 
        ADD COLUMN `is_active` INT(11) DEFAULT 1 COMMENT '是否有效' 
        AFTER `room_id`;
    END IF;
    
    -- 添加 start_time 字段（如果不存在）
    IF NOT EXISTS (SELECT * FROM information_schema.columns 
                   WHERE table_schema = DATABASE() 
                   AND table_name = 'announcement' 
                   AND column_name = 'start_time') THEN
        ALTER TABLE `announcement` 
        ADD COLUMN `start_time` DATETIME COMMENT '生效开始时间' 
        AFTER `is_active`;
    END IF;
    
    -- 添加 end_time 字段（如果不存在）
    IF NOT EXISTS (SELECT * FROM information_schema.columns 
                   WHERE table_schema = DATABASE() 
                   AND table_name = 'announcement' 
                   AND column_name = 'end_time') THEN
        ALTER TABLE `announcement` 
        ADD COLUMN `end_time` DATETIME COMMENT '生效结束时间' 
        AFTER `start_time`;
    END IF;
    
    -- 添加 create_by 字段（如果不存在）
    IF NOT EXISTS (SELECT * FROM information_schema.columns 
                   WHERE table_schema = DATABASE() 
                   AND table_name = 'announcement' 
                   AND column_name = 'create_by') THEN
        ALTER TABLE `announcement` 
        ADD COLUMN `create_by` BIGINT(20) COMMENT '创建人ID' 
        AFTER `create_time`;
    END IF;
END//
DELIMITER ;

-- 执行存储过程
CALL add_announcement_columns();

-- 清理存储过程
DROP PROCEDURE IF EXISTS add_announcement_columns;
