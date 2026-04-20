-- =============================================
-- 添加学习目标设定和学习分析增强功能
-- =============================================

-- 1. 学习目标表
CREATE TABLE IF NOT EXISTS `study_goal` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '目标ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
    `goal_type` VARCHAR(50) NOT NULL COMMENT '目标类型：DAILY_MINUTES(每日时长), WEEKLY_DAYS(每周天数), WEEKLY_MINUTES(每周时长), MONTHLY_MINUTES(每月时长)',
    `target_value` INT(11) NOT NULL COMMENT '目标值',
    `current_value` INT(11) DEFAULT 0 COMMENT '当前完成值',
    `unit` VARCHAR(20) DEFAULT 'minutes' COMMENT '单位：minutes(分钟), days(天)',
    `start_date` DATE NOT NULL COMMENT '目标开始日期',
    `end_date` DATE NOT NULL COMMENT '目标结束日期',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：1-进行中，2-已完成，3-已过期',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否激活',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '目标描述',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_goal_type` (`goal_type`),
    INDEX `idx_status` (`status`),
    INDEX `idx_date_range` (`start_date`, `end_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习目标表';

-- 2. 目标达成记录表
CREATE TABLE IF NOT EXISTS `goal_achievement` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `goal_id` BIGINT(20) NOT NULL COMMENT '目标ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
    `achievement_date` DATE NOT NULL COMMENT '达成日期',
    `achievement_value` INT(11) DEFAULT 0 COMMENT '达成值',
    `is_achieved` TINYINT(1) DEFAULT 0 COMMENT '是否达成：0-未达成，1-已达成',
    `bonus_points_awarded` INT(11) DEFAULT 0 COMMENT '已发放的奖励积分',
    `bonus_points_value` INT(11) DEFAULT 0 COMMENT '应获得的奖励积分',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_goal_id` (`goal_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_achievement_date` (`achievement_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='目标达成记录表';

-- 3. 学习时段偏好分析表（用于记录学习时段偏好）
CREATE TABLE IF NOT EXISTS `study_time_preference` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
    `hour_of_day` INT(2) NOT NULL COMMENT '小时（0-23）',
    `study_count` INT(11) DEFAULT 0 COMMENT '该时段学习次数',
    `total_minutes` INT(11) DEFAULT 0 COMMENT '该时段总学习分钟数',
    `avg_efficiency_score` DECIMAL(5,2) DEFAULT 0 COMMENT '平均效率评分',
    `last_update_date` DATE NOT NULL COMMENT '最后更新日期',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_student_hour` (`student_id`, `hour_of_day`),
    INDEX `idx_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习时段偏好表';

-- 4. 学习效率记录表
CREATE TABLE IF NOT EXISTS `study_efficiency` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
    `reservation_id` BIGINT(20) DEFAULT NULL COMMENT '关联预约ID',
    `study_date` DATE NOT NULL COMMENT '学习日期',
    `start_hour` INT(2) NOT NULL COMMENT '开始小时',
    `end_hour` INT(2) NOT NULL COMMENT '结束小时',
    `planned_minutes` INT(11) DEFAULT 0 COMMENT '计划学习分钟数',
    `actual_minutes` INT(11) DEFAULT 0 COMMENT '实际学习分钟数',
    `efficiency_score` DECIMAL(5,2) DEFAULT 0 COMMENT '效率评分 (实际/计划 * 100)',
    `distraction_count` INT(11) DEFAULT 0 COMMENT '分心次数（预留字段）',
    `focus_score` DECIMAL(5,2) DEFAULT 0 COMMENT '专注度评分（预留字段）',
    `notes` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_study_date` (`study_date`),
    INDEX `idx_reservation_id` (`reservation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习效率记录表';

-- 5. 学习报告表
CREATE TABLE IF NOT EXISTS `study_report` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '报告ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
    `report_type` VARCHAR(50) NOT NULL COMMENT '报告类型：WEEKLY(周报), MONTHLY(月报), CUSTOM(自定义)',
    `start_date` DATE NOT NULL COMMENT '报告开始日期',
    `end_date` DATE NOT NULL COMMENT '报告结束日期',
    `total_study_minutes` INT(11) DEFAULT 0 COMMENT '总学习分钟数',
    `total_study_days` INT(11) DEFAULT 0 COMMENT '总学习天数',
    `avg_daily_minutes` DECIMAL(10,2) DEFAULT 0 COMMENT '平均每日学习分钟数',
    `peak_study_hours` VARCHAR(100) DEFAULT NULL COMMENT '高峰学习时段（JSON格式）',
    `avg_efficiency_score` DECIMAL(5,2) DEFAULT 0 COMMENT '平均效率评分',
    `goal_completion_rate` DECIMAL(5,2) DEFAULT 0 COMMENT '目标完成率',
    `recommendations` TEXT COMMENT '学习建议',
    `strengths` TEXT COMMENT '优点分析',
    `weaknesses` TEXT COMMENT '不足分析',
    `is_viewed` TINYINT(1) DEFAULT 0 COMMENT '是否已查看',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_report_type` (`report_type`),
    INDEX `idx_date_range` (`start_date`, `end_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习报告表';

-- 6. 为积分来源枚举添加新类型（在代码中添加，这里只添加相关权限）
-- 学习目标达成积分奖励
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `path`, `component`, `icon`, `sort_order`) VALUES
('学习目标', 'study-goal:view', 'menu', 0, '/student/study-goals', 'StudyGoals', 'Target', 11);

-- 学习目标管理相关权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '创建学习目标', 'study-goal:add', 'button', p.id, 'POST', '/api/study-goal', 1
FROM `sys_permission` p WHERE p.permission_code = 'study-goal:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看学习目标', 'study-goal:view', 'button', p.id, 'GET', '/api/study-goal/*', 2
FROM `sys_permission` p WHERE p.permission_code = 'study-goal:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '更新学习目标', 'study-goal:edit', 'button', p.id, 'PUT', '/api/study-goal/*', 3
FROM `sys_permission` p WHERE p.permission_code = 'study-goal:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '删除学习目标', 'study-goal:delete', 'button', p.id, 'DELETE', '/api/study-goal/*', 4
FROM `sys_permission` p WHERE p.permission_code = 'study-goal:view';

-- 学习分析相关权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `path`, `component`, `icon`, `sort_order`) VALUES
('学习分析', 'study-analytics:view', 'menu', 0, '/student/study-analytics', 'StudyAnalytics', 'DataAnalysis', 12);

-- 学习分析API权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '获取时段偏好', 'study-analytics:time-preference', 'button', p.id, 'GET', '/api/study-analytics/time-preference/*', 1
FROM `sys_permission` p WHERE p.permission_code = 'study-analytics:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '获取学习效率', 'study-analytics:efficiency', 'button', p.id, 'GET', '/api/study-analytics/efficiency/*', 2
FROM `sys_permission` p WHERE p.permission_code = 'study-analytics:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '获取学习报告', 'study-analytics:report', 'button', p.id, 'GET', '/api/study-analytics/report/*', 3
FROM `sys_permission` p WHERE p.permission_code = 'study-analytics:view';

-- 为普通学生用户分配新权限（通过角色）
-- 假设学生角色ID为3（如果不存在会跳过）
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, p.id FROM `sys_permission` p 
WHERE p.permission_code IN (
    'study-goal:view',
    'study-goal:add',
    'study-goal:edit',
    'study-goal:delete',
    'study-analytics:view',
    'study-analytics:time-preference',
    'study-analytics:efficiency',
    'study-analytics:report'
);

-- 更新学习记录统计表，添加更多分析字段
DELIMITER //
DROP PROCEDURE IF EXISTS add_study_record_columns//
CREATE PROCEDURE add_study_record_columns()
BEGIN
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'study_record' AND column_name = 'peak_hours') THEN
        ALTER TABLE `study_record` ADD COLUMN `peak_hours` VARCHAR(100) DEFAULT NULL COMMENT '高峰学习时段（JSON）';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'study_record' AND column_name = 'efficiency_score') THEN
        ALTER TABLE `study_record` ADD COLUMN `efficiency_score` DECIMAL(5,2) DEFAULT 0 COMMENT '当日效率评分';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'study_record' AND column_name = 'room_id') THEN
        ALTER TABLE `study_record` ADD COLUMN `room_id` BIGINT(20) DEFAULT NULL COMMENT '学习的自习室ID';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'study_record' AND column_name = 'seat_id') THEN
        ALTER TABLE `study_record` ADD COLUMN `seat_id` BIGINT(20) DEFAULT NULL COMMENT '学习的座位ID';
    END IF;
END//
DELIMITER ;
CALL add_study_record_columns();
DROP PROCEDURE IF EXISTS add_study_record_columns;
