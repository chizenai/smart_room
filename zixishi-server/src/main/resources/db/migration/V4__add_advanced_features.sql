-- =============================================
-- 高级功能数据库设计
-- =============================================

-- 1. 座位收藏表
CREATE TABLE IF NOT EXISTS `seat_favorite` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
  `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
  `seat_id` BIGINT(20) NOT NULL COMMENT '座位ID',
  `room_id` BIGINT(20) NOT NULL COMMENT '自习室ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_seat` (`student_id`, `seat_id`),
  INDEX `idx_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='座位收藏表';

-- 2. 座位评价表
CREATE TABLE IF NOT EXISTS `seat_review` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
  `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
  `seat_id` BIGINT(20) NOT NULL COMMENT '座位ID',
  `reservation_id` BIGINT(20) NOT NULL COMMENT '预约ID',
  `quiet_score` INT(11) DEFAULT 5 COMMENT '安静程度 1-5',
  `comfort_score` INT(11) DEFAULT 5 COMMENT '舒适度 1-5',
  `light_score` INT(11) DEFAULT 5 COMMENT '光线 1-5',
  `overall_score` INT(11) DEFAULT 5 COMMENT '总体评分 1-5',
  `comment` VARCHAR(500) COMMENT '评价内容',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_reservation` (`reservation_id`),
  INDEX `idx_seat_id` (`seat_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='座位评价表';

-- 3. 学习时长统计表（按天汇总）
CREATE TABLE IF NOT EXISTS `study_record` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
  `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
  `study_date` DATE NOT NULL COMMENT '学习日期',
  `total_minutes` INT(11) DEFAULT 0 COMMENT '当日学习总分钟数',
  `reservation_count` INT(11) DEFAULT 0 COMMENT '当日预约次数',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_date` (`student_id`, `study_date`),
  INDEX `idx_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习时长统计表';

-- 4. 座位排队表
CREATE TABLE IF NOT EXISTS `seat_queue` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
  `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
  `seat_id` BIGINT(20) NOT NULL COMMENT '座位ID',
  `room_id` BIGINT(20) NOT NULL COMMENT '自习室ID',
  `queue_date` DATE NOT NULL COMMENT '排队日期',
  `start_time` TIME NOT NULL COMMENT '期望开始时间',
  `end_time` TIME NOT NULL COMMENT '期望结束时间',
  `status` INT(11) DEFAULT 0 COMMENT '状态：0-排队中，1-已通知，2-已预约，3-已过期',
  `queue_position` INT(11) DEFAULT 0 COMMENT '排队位置',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `notify_time` DATETIME COMMENT '通知时间',
  PRIMARY KEY (`id`),
  INDEX `idx_seat_date` (`seat_id`, `queue_date`),
  INDEX `idx_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='座位排队表';

-- 5. 黑名单/违约记录表
CREATE TABLE IF NOT EXISTS `violation_record` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
  `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
  `reservation_id` BIGINT(20) COMMENT '关联预约ID',
  `type` INT(11) NOT NULL COMMENT '违约类型：1-未签到，2-迟到，3-早退，4-其他',
  `description` VARCHAR(500) COMMENT '违约描述',
  `deduct_score` INT(11) DEFAULT 0 COMMENT '扣除信用分',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `idx_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='违约记录表';

-- 6. 系统公告表
CREATE TABLE IF NOT EXISTS `announcement` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(200) NOT NULL COMMENT '公告标题',
  `content` TEXT NOT NULL COMMENT '公告内容',
  `type` INT(11) DEFAULT 0 COMMENT '类型：0-普通公告，1-紧急公告，2-自习室公告',
  `room_id` BIGINT(20) COMMENT '关联自习室ID（自习室公告时使用）',
  `is_active` INT(11) DEFAULT 1 COMMENT '是否有效',
  `start_time` DATETIME COMMENT '生效开始时间',
  `end_time` DATETIME COMMENT '生效结束时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `create_by` BIGINT(20) COMMENT '创建人ID',
  PRIMARY KEY (`id`),
  INDEX `idx_active_time` (`is_active`, `start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统公告表';

-- 7. 预约审批表（考试周等特殊时段）
CREATE TABLE IF NOT EXISTS `reservation_approval` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
  `reservation_id` BIGINT(20) NOT NULL COMMENT '预约ID',
  `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
  `status` INT(11) DEFAULT 0 COMMENT '审批状态：0-待审批，1-已通过，2-已拒绝',
  `reason` VARCHAR(500) COMMENT '申请理由',
  `reject_reason` VARCHAR(500) COMMENT '拒绝理由',
  `approve_by` BIGINT(20) COMMENT '审批人ID',
  `approve_time` DATETIME COMMENT '审批时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `idx_reservation_id` (`reservation_id`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约审批表';

-- 8. 特殊时段配置表（需要审批的时段）
CREATE TABLE IF NOT EXISTS `special_period` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL COMMENT '时段名称，如"期末考试周"',
  `room_id` BIGINT(20) COMMENT '关联自习室ID，NULL表示全部自习室',
  `start_date` DATE NOT NULL COMMENT '开始日期',
  `end_date` DATE NOT NULL COMMENT '结束日期',
  `need_approval` INT(11) DEFAULT 1 COMMENT '是否需要审批',
  `is_active` INT(11) DEFAULT 1 COMMENT '是否有效',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `idx_date_range` (`start_date`, `end_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='特殊时段配置表';

-- 更新学生表，添加黑名单相关字段（如果字段已存在会报错，可忽略）
-- 方法：使用存储过程安全添加字段
DELIMITER //
DROP PROCEDURE IF EXISTS add_student_columns//
CREATE PROCEDURE add_student_columns()
BEGIN
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'student' AND column_name = 'is_blacklisted') THEN
        ALTER TABLE `student` ADD COLUMN `is_blacklisted` INT(11) DEFAULT 0 COMMENT '是否在黑名单：0-否，1-是';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'student' AND column_name = 'blacklist_reason') THEN
        ALTER TABLE `student` ADD COLUMN `blacklist_reason` VARCHAR(500) COMMENT '加入黑名单原因';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'student' AND column_name = 'blacklist_time') THEN
        ALTER TABLE `student` ADD COLUMN `blacklist_time` DATETIME COMMENT '加入黑名单时间';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'student' AND column_name = 'blacklist_end_time') THEN
        ALTER TABLE `student` ADD COLUMN `blacklist_end_time` DATETIME COMMENT '黑名单结束时间';
    END IF;
END//
DELIMITER ;
CALL add_student_columns();
DROP PROCEDURE IF EXISTS add_student_columns;

-- 更新座位表，添加评分统计字段
DELIMITER //
DROP PROCEDURE IF EXISTS add_seat_columns//
CREATE PROCEDURE add_seat_columns()
BEGIN
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'seat' AND column_name = 'avg_quiet_score') THEN
        ALTER TABLE `seat` ADD COLUMN `avg_quiet_score` DECIMAL(3,2) DEFAULT 0 COMMENT '平均安静评分';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'seat' AND column_name = 'avg_comfort_score') THEN
        ALTER TABLE `seat` ADD COLUMN `avg_comfort_score` DECIMAL(3,2) DEFAULT 0 COMMENT '平均舒适评分';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'seat' AND column_name = 'avg_light_score') THEN
        ALTER TABLE `seat` ADD COLUMN `avg_light_score` DECIMAL(3,2) DEFAULT 0 COMMENT '平均光线评分';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'seat' AND column_name = 'avg_overall_score') THEN
        ALTER TABLE `seat` ADD COLUMN `avg_overall_score` DECIMAL(3,2) DEFAULT 0 COMMENT '平均总体评分';
    END IF;
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'seat' AND column_name = 'review_count') THEN
        ALTER TABLE `seat` ADD COLUMN `review_count` INT(11) DEFAULT 0 COMMENT '评价数量';
    END IF;
END//
DELIMITER ;
CALL add_seat_columns();
DROP PROCEDURE IF EXISTS add_seat_columns;
