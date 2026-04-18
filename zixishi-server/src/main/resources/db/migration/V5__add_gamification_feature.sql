-- =============================================
-- 游戏化功能数据库设计
-- 包含：签到系统、积分系统
-- =============================================

-- 1. 为学生表添加积分字段（用于游戏化机制）
DELIMITER //
DROP PROCEDURE IF EXISTS add_student_points_column//
CREATE PROCEDURE add_student_points_column()
BEGIN
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'student' AND column_name = 'study_points') THEN
        ALTER TABLE `student` ADD COLUMN `study_points` INT(11) DEFAULT 0 COMMENT '学习积分，用于游戏化机制' AFTER `credit_score`;
    END IF;
END//
DELIMITER ;
CALL add_student_points_column();
DROP PROCEDURE IF EXISTS add_student_points_column;

-- 2. 创建每日签到记录表
CREATE TABLE IF NOT EXISTS `daily_checkin` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '签到记录ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
    `checkin_date` DATE NOT NULL COMMENT '签到日期',
    `checkin_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '签到时间',
    `points_earned` INT(11) DEFAULT 5 COMMENT '本次签到获得的积分',
    `streak_days` INT(11) DEFAULT 1 COMMENT '连续签到天数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_student_date` (`student_id`, `checkin_date`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_checkin_date` (`checkin_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日签到记录表';

-- 3. 为积分字段创建索引
CREATE INDEX idx_student_study_points ON `student`(`study_points`);

-- 4. 初始化现有学生的积分为0（如果字段是新增的）
UPDATE `student` SET `study_points` = 0 WHERE `study_points` IS NULL;
