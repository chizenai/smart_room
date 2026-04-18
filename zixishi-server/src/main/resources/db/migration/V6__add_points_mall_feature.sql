-- =============================================
-- 积分商城功能数据库设计
-- 包含：积分交易记录、积分兑换记录
-- =============================================

-- 1. 创建积分交易记录表
CREATE TABLE IF NOT EXISTS `points_transaction` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '交易记录ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
    `type` INT(11) NOT NULL COMMENT '交易类型：1-收入，2-支出',
    `points` INT(11) NOT NULL COMMENT '交易积分（正数为收入，负数为支出）',
    `balance` INT(11) NOT NULL COMMENT '交易后余额',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '交易描述',
    `source` VARCHAR(50) DEFAULT NULL COMMENT '交易来源标识',
    `source_id` BIGINT(20) DEFAULT NULL COMMENT '关联来源ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_create_time` (`create_time`),
    INDEX `idx_student_time` (`student_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分交易记录表';

-- 2. 创建积分兑换记录表
CREATE TABLE IF NOT EXISTS `points_exchange_record` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '兑换记录ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
    `exchange_type` VARCHAR(50) NOT NULL COMMENT '兑换类型',
    `points_cost` INT(11) NOT NULL COMMENT '消耗积分',
    `exchange_name` VARCHAR(100) NOT NULL COMMENT '兑换物品名称',
    `exchange_value` VARCHAR(255) DEFAULT NULL COMMENT '兑换物品值',
    `status` INT(11) DEFAULT 1 COMMENT '状态：1-有效，0-已过期/已使用',
    `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_exchange_type` (`exchange_type`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分兑换记录表';
