-- =============================================
-- 添加积分系统优化功能
-- 包含：积分任务系统、成就系统、积分抽奖、积分商城数据库配置
-- =============================================

-- 1. 积分任务配置表
CREATE TABLE IF NOT EXISTS `points_task_config` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '任务ID',
    `task_code` VARCHAR(50) NOT NULL COMMENT '任务代码（唯一标识）',
    `task_name` VARCHAR(100) NOT NULL COMMENT '任务名称',
    `task_description` VARCHAR(500) DEFAULT NULL COMMENT '任务描述',
    `task_type` VARCHAR(20) NOT NULL COMMENT '任务类型：DAILY-每日任务，ACHIEVEMENT-成就任务，ONE_TIME-一次性任务',
    `task_category` VARCHAR(20) DEFAULT 'STUDY' COMMENT '任务分类：STUDY-学习类，SOCIAL-社交类，ACTIVITY-活动类',
    `points` INT(11) NOT NULL COMMENT '完成任务获得的积分',
    `target_count` INT(11) DEFAULT 1 COMMENT '目标完成次数（如连续签到7天）',
    `reset_type` VARCHAR(20) DEFAULT NULL COMMENT '重置类型：DAILY-每日重置，WEEKLY-每周重置，MONTHLY-每月重置，NULL-不重置',
    `icon` VARCHAR(100) DEFAULT NULL COMMENT '任务图标',
    `sort_order` INT(11) DEFAULT 0 COMMENT '排序（数字越大越靠前）',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用：1-是，0-否',
    `start_time` DATETIME DEFAULT NULL COMMENT '任务开始时间（NULL表示立即开始）',
    `end_time` DATETIME DEFAULT NULL COMMENT '任务结束时间（NULL表示永久有效）',
    `extra_config` TEXT DEFAULT NULL COMMENT '额外配置（JSON格式，用于存储任务特定配置）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_task_code` (`task_code`),
    INDEX `idx_task_type` (`task_type`),
    INDEX `idx_task_category` (`task_category`),
    INDEX `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分任务配置表';

-- 2. 用户任务完成记录表
CREATE TABLE IF NOT EXISTS `points_task_record` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '用户ID',
    `task_id` BIGINT(20) NOT NULL COMMENT '任务ID',
    `task_code` VARCHAR(50) NOT NULL COMMENT '任务代码',
    `task_type` VARCHAR(20) NOT NULL COMMENT '任务类型',
    `current_count` INT(11) DEFAULT 0 COMMENT '当前完成次数',
    `target_count` INT(11) DEFAULT 1 COMMENT '目标次数',
    `is_completed` TINYINT(1) DEFAULT 0 COMMENT '是否完成：1-是，0-否',
    `complete_time` DATETIME DEFAULT NULL COMMENT '完成时间',
    `is_claimed` TINYINT(1) DEFAULT 0 COMMENT '奖励是否已领取：1-是，0-否',
    `claim_time` DATETIME DEFAULT NULL COMMENT '领取时间',
    `points_earned` INT(11) DEFAULT 0 COMMENT '实际获得积分',
    `period_date` DATE DEFAULT NULL COMMENT '周期日期（每日/每周/每月任务的周期标识）',
    `extra_data` TEXT DEFAULT NULL COMMENT '额外数据（JSON格式）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_student_task_period` (`student_id`, `task_id`, `period_date`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_task_id` (`task_id`),
    INDEX `idx_task_code` (`task_code`),
    INDEX `idx_is_completed` (`is_completed`),
    INDEX `idx_period_date` (`period_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户任务完成记录表';

-- 3. 成就配置表
CREATE TABLE IF NOT EXISTS `achievement_config` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '成就ID',
    `achievement_code` VARCHAR(50) NOT NULL COMMENT '成就代码（唯一标识）',
    `achievement_name` VARCHAR(100) NOT NULL COMMENT '成就名称',
    `achievement_description` VARCHAR(500) DEFAULT NULL COMMENT '成就描述',
    `achievement_category` VARCHAR(20) DEFAULT 'STUDY' COMMENT '成就分类：STUDY-学习类，SOCIAL-社交类，COLLECTION-收藏类',
    `level` INT(11) DEFAULT 1 COMMENT '成就等级（1-5级）',
    `points` INT(11) DEFAULT 0 COMMENT '解锁获得的积分',
    `icon` VARCHAR(100) DEFAULT NULL COMMENT '成就图标',
    `badge_color` VARCHAR(20) DEFAULT '#FFD700' COMMENT '徽章颜色（HEX格式）',
    `condition_type` VARCHAR(20) NOT NULL COMMENT '条件类型：COUNT-累计次数，STREAK-连续次数，DURATION-累计时长',
    `condition_target` INT(11) NOT NULL COMMENT '条件目标值',
    `condition_field` VARCHAR(50) DEFAULT NULL COMMENT '条件字段（如study_minutes, post_count等）',
    `parent_achievement_id` BIGINT(20) DEFAULT NULL COMMENT '父成就ID（用于成就链）',
    `sort_order` INT(11) DEFAULT 0 COMMENT '排序',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    `is_secret` TINYINT(1) DEFAULT 0 COMMENT '是否隐藏：1-是（未解锁时不显示），0-否',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_achievement_code` (`achievement_code`),
    INDEX `idx_achievement_category` (`achievement_category`),
    INDEX `idx_level` (`level`),
    INDEX `idx_parent_achievement_id` (`parent_achievement_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成就配置表';

-- 4. 用户成就记录表
CREATE TABLE IF NOT EXISTS `user_achievement` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '用户ID',
    `achievement_id` BIGINT(20) NOT NULL COMMENT '成就ID',
    `achievement_code` VARCHAR(50) NOT NULL COMMENT '成就代码',
    `current_progress` INT(11) DEFAULT 0 COMMENT '当前进度',
    `target_progress` INT(11) NOT NULL COMMENT '目标进度',
    `is_unlocked` TINYINT(1) DEFAULT 0 COMMENT '是否解锁：1-是，0-否',
    `unlock_time` DATETIME DEFAULT NULL COMMENT '解锁时间',
    `is_claimed` TINYINT(1) DEFAULT 0 COMMENT '奖励是否已领取',
    `claim_time` DATETIME DEFAULT NULL COMMENT '领取时间',
    `points_earned` INT(11) DEFAULT 0 COMMENT '获得积分',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_student_achievement` (`student_id`, `achievement_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_achievement_id` (`achievement_id`),
    INDEX `idx_is_unlocked` (`is_unlocked`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户成就记录表';

-- 5. 积分抽奖配置表
CREATE TABLE IF NOT EXISTS `lottery_config` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '配置ID',
    `lottery_code` VARCHAR(50) NOT NULL COMMENT '抽奖活动代码',
    `lottery_name` VARCHAR(100) NOT NULL COMMENT '抽奖活动名称',
    `lottery_description` VARCHAR(500) DEFAULT NULL COMMENT '活动描述',
    `cost_points` INT(11) NOT NULL COMMENT '单次抽奖消耗积分',
    `daily_limit` INT(11) DEFAULT NULL COMMENT '每日抽奖次数限制（NULL表示不限制）',
    `total_limit` INT(11) DEFAULT NULL COMMENT '总抽奖次数限制（NULL表示不限制）',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    `start_time` DATETIME DEFAULT NULL COMMENT '活动开始时间',
    `end_time` DATETIME DEFAULT NULL COMMENT '活动结束时间',
    `icon` VARCHAR(100) DEFAULT NULL COMMENT '活动图标',
    `sort_order` INT(11) DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_lottery_code` (`lottery_code`),
    INDEX `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分抽奖配置表';

-- 6. 抽奖奖品配置表
CREATE TABLE IF NOT EXISTS `lottery_prize` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '奖品ID',
    `lottery_id` BIGINT(20) NOT NULL COMMENT '所属抽奖活动ID',
    `prize_name` VARCHAR(100) NOT NULL COMMENT '奖品名称',
    `prize_type` VARCHAR(20) NOT NULL COMMENT '奖品类型：POINTS-积分，COUPON-优惠券，BADGE-徽章，PHYSICAL-实物，THANK_YOU-谢谢参与',
    `prize_value` INT(11) DEFAULT 0 COMMENT '奖品价值（积分时为积分数）',
    `prize_icon` VARCHAR(100) DEFAULT NULL COMMENT '奖品图标',
    `probability` DECIMAL(5,4) NOT NULL COMMENT '中奖概率（0.0000-1.0000）',
    `total_stock` INT(11) DEFAULT NULL COMMENT '总库存（NULL表示无限）',
    `remaining_stock` INT(11) DEFAULT NULL COMMENT '剩余库存',
    `daily_stock` INT(11) DEFAULT NULL COMMENT '每日库存限制',
    `sort_order` INT(11) DEFAULT 0 COMMENT '排序',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    `extra_config` TEXT DEFAULT NULL COMMENT '额外配置（JSON格式）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_lottery_id` (`lottery_id`),
    INDEX `idx_prize_type` (`prize_type`),
    INDEX `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='抽奖奖品配置表';

-- 7. 抽奖记录表
CREATE TABLE IF NOT EXISTS `lottery_record` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '用户ID',
    `lottery_id` BIGINT(20) NOT NULL COMMENT '抽奖活动ID',
    `lottery_code` VARCHAR(50) NOT NULL COMMENT '抽奖活动代码',
    `prize_id` BIGINT(20) NOT NULL COMMENT '中奖奖品ID',
    `prize_name` VARCHAR(100) NOT NULL COMMENT '奖品名称',
    `prize_type` VARCHAR(20) NOT NULL COMMENT '奖品类型',
    `prize_value` INT(11) DEFAULT 0 COMMENT '奖品价值',
    `cost_points` INT(11) NOT NULL COMMENT '消耗积分',
    `is_claimed` TINYINT(1) DEFAULT 0 COMMENT '是否已领取',
    `claim_time` DATETIME DEFAULT NULL COMMENT '领取时间',
    `lottery_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '抽奖时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_lottery_id` (`lottery_id`),
    INDEX `idx_lottery_time` (`lottery_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='抽奖记录表';

-- 8. 扩展积分商城配置表，添加更多字段以支持完全数据库配置
ALTER TABLE `points_exchange_config` 
ADD COLUMN `exchange_code` VARCHAR(50) DEFAULT NULL COMMENT '兑换代码（唯一标识）' AFTER `id`,
ADD COLUMN `stock` INT(11) DEFAULT NULL COMMENT '库存（NULL表示无限）' AFTER `description`,
ADD COLUMN `daily_limit` INT(11) DEFAULT NULL COMMENT '每日兑换限制' AFTER `stock`,
ADD COLUMN `user_limit` INT(11) DEFAULT NULL COMMENT '每人兑换限制' AFTER `daily_limit`,
ADD COLUMN `icon` VARCHAR(255) DEFAULT NULL COMMENT '商品图标' AFTER `user_limit`,
ADD COLUMN `category` VARCHAR(50) DEFAULT 'GENERAL' COMMENT '商品分类' AFTER `icon`,
ADD COLUMN `start_time` DATETIME DEFAULT NULL COMMENT '上架时间' AFTER `sort_order`,
ADD COLUMN `end_time` DATETIME DEFAULT NULL COMMENT '下架时间' AFTER `start_time`,
ADD COLUMN `extra_data` TEXT DEFAULT NULL COMMENT '额外数据（JSON格式）' AFTER `end_time`;

-- 添加唯一索引
CREATE UNIQUE INDEX idx_points_exchange_code ON `points_exchange_config`(`exchange_code`);
CREATE INDEX idx_points_exchange_category ON `points_exchange_config`(`category`);

-- 9. 初始化积分任务数据
INSERT IGNORE INTO `points_task_config` (`task_code`, `task_name`, `task_description`, `task_type`, `task_category`, `points`, `target_count`, `reset_type`, `sort_order`, `is_active`, `create_time`) VALUES
('daily_checkin', '每日签到', '每日签到获得积分', 'DAILY', 'STUDY', 5, 1, 'DAILY', 1, 1, NOW()),
('daily_study_1h', '学习1小时', '当日累计学习满1小时', 'DAILY', 'STUDY', 10, 60, 'DAILY', 2, 1, NOW()),
('daily_study_2h', '学习2小时', '当日累计学习满2小时', 'DAILY', 'STUDY', 20, 120, 'DAILY', 3, 1, NOW()),
('daily_post', '发布动态', '当日发布一条学习动态', 'DAILY', 'SOCIAL', 3, 1, 'DAILY', 4, 1, NOW()),
('daily_comment', '评论互动', '当日评论3条动态', 'DAILY', 'SOCIAL', 2, 3, 'DAILY', 5, 1, NOW()),
('weekly_study_10h', '周学习10小时', '本周累计学习满10小时', 'DAILY', 'STUDY', 50, 600, 'WEEKLY', 6, 1, NOW()),
('continuous_checkin_7', '连续签到7天', '连续签到7天', 'ACHIEVEMENT', 'STUDY', 50, 7, NULL, 7, 1, NOW()),
('continuous_checkin_30', '连续签到30天', '连续签到30天', 'ACHIEVEMENT', 'STUDY', 200, 30, NULL, 8, 1, NOW()),
('first_reservation', '首次预约', '完成首次座位预约', 'ONE_TIME', 'STUDY', 20, 1, NULL, 9, 1, NOW()),
('first_group', '加入小组', '首次加入学习小组', 'ONE_TIME', 'SOCIAL', 15, 1, NULL, 10, 1, NOW());

-- 10. 初始化成就数据
INSERT IGNORE INTO `achievement_config` (`achievement_code`, `achievement_name`, `achievement_description`, `achievement_category`, `level`, `points`, `condition_type`, `condition_target`, `condition_field`, `sort_order`, `is_active`, `create_time`) VALUES
('study_newbie', '学习新手', '累计学习满10小时', 'STUDY', 1, 20, 'COUNT', 600, 'study_minutes', 1, 1, NOW()),
('study_intermediate', '学习达人', '累计学习满50小时', 'STUDY', 2, 50, 'COUNT', 3000, 'study_minutes', 2, 1, NOW()),
('study_master', '学习大师', '累计学习满200小时', 'STUDY', 3, 100, 'COUNT', 12000, 'study_minutes', 3, 1, NOW()),
('study_legend', '学习传奇', '累计学习满500小时', 'STUDY', 4, 200, 'COUNT', 30000, 'study_minutes', 4, 1, NOW()),
('checkin_streak_7', '坚持不懈', '连续签到7天', 'STUDY', 1, 30, 'STREAK', 7, 'checkin_streak', 5, 1, NOW()),
('checkin_streak_30', '持之以恒', '连续签到30天', 'STUDY', 2, 100, 'STREAK', 30, 'checkin_streak', 6, 1, NOW()),
('post_first', '初次分享', '发布第一条学习动态', 'SOCIAL', 1, 10, 'COUNT', 1, 'post_count', 7, 1, NOW()),
('post_10', '分享达人', '累计发布10条动态', 'SOCIAL', 2, 30, 'COUNT', 10, 'post_count', 8, 1, NOW()),
('post_50', '社交明星', '累计发布50条动态', 'SOCIAL', 3, 80, 'COUNT', 50, 'post_count', 9, 1, NOW()),
('friend_1', '初交好友', '关注1位用户', 'SOCIAL', 1, 5, 'COUNT', 1, 'following_count', 10, 1, NOW()),
('friend_10', '广结善缘', '关注10位用户', 'SOCIAL', 2, 20, 'COUNT', 10, 'following_count', 11, 1, NOW()),
('group_creator', '小组创建者', '创建一个学习小组', 'SOCIAL', 2, 50, 'COUNT', 1, 'group_created_count', 12, 1, NOW());

-- 11. 初始化抽奖配置
INSERT IGNORE INTO `lottery_config` (`lottery_code`, `lottery_name`, `lottery_description`, `cost_points`, `daily_limit`, `is_active`, `sort_order`, `create_time`) VALUES
('daily_lottery', '每日抽奖', '消耗积分参与每日抽奖', 10, 5, 1, 1, NOW());

-- 12. 初始化抽奖奖品
INSERT IGNORE INTO `lottery_prize` (`lottery_id`, `prize_name`, `prize_type`, `prize_value`, `probability`, `sort_order`, `is_active`, `create_time`)
SELECT l.`id`, '1积分', 'POINTS', 1, 0.3000, 1, 1, NOW()
FROM `lottery_config` l WHERE l.`lottery_code` = 'daily_lottery';

INSERT IGNORE INTO `lottery_prize` (`lottery_id`, `prize_name`, `prize_type`, `prize_value`, `probability`, `sort_order`, `is_active`, `create_time`)
SELECT l.`id`, '5积分', 'POINTS', 5, 0.2000, 2, 1, NOW()
FROM `lottery_config` l WHERE l.`lottery_code` = 'daily_lottery';

INSERT IGNORE INTO `lottery_prize` (`lottery_id`, `prize_name`, `prize_type`, `prize_value`, `probability`, `sort_order`, `is_active`, `create_time`)
SELECT l.`id`, '10积分', 'POINTS', 10, 0.1000, 3, 1, NOW()
FROM `lottery_config` l WHERE l.`lottery_code` = 'daily_lottery';

INSERT IGNORE INTO `lottery_prize` (`lottery_id`, `prize_name`, `prize_type`, `prize_value`, `probability`, `sort_order`, `is_active`, `create_time`)
SELECT l.`id`, '20积分', 'POINTS', 20, 0.0500, 4, 1, NOW()
FROM `lottery_config` l WHERE l.`lottery_code` = 'daily_lottery';

INSERT IGNORE INTO `lottery_prize` (`lottery_id`, `prize_name`, `prize_type`, `prize_value`, `probability`, `sort_order`, `is_active`, `create_time`)
SELECT l.`id`, '50积分', 'POINTS', 50, 0.0200, 5, 1, NOW()
FROM `lottery_config` l WHERE l.`lottery_code` = 'daily_lottery';

INSERT IGNORE INTO `lottery_prize` (`lottery_id`, `prize_name`, `prize_type`, `prize_value`, `probability`, `sort_order`, `is_active`, `create_time`)
SELECT l.`id`, '谢谢参与', 'THANK_YOU', 0, 0.3300, 6, 1, NOW()
FROM `lottery_config` l WHERE l.`lottery_code` = 'daily_lottery';

-- 13. 将枚举中的积分商城配置迁移到数据库
INSERT IGNORE INTO `points_exchange_config` (`exchange_code`, `exchange_type`, `exchange_name`, `points`, `description`, `enabled`, `sort_order`, `category`, `create_time`, `update_time`) VALUES
('extend_reservation', 'extend_reservation', '延长预约时长', 50, '单次最多延长6小时', 1, 1, 'SERVICE', NOW(), NOW()),
('small_gift', 'small_gift', '小礼品', 100, '精美小礼品一份', 1, 2, 'PHYSICAL', NOW(), NOW()),
('special_seat_mark', 'special_seat_mark', '专属座位标识', 200, '显示特殊图标', 1, 3, 'BADGE', NOW(), NOW()),
('remove_violation', 'remove_violation', '免除一次违约记录', 500, '消除一条违约记录', 1, 4, 'SERVICE', NOW(), NOW());

-- 14. 添加积分优化相关权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看任务列表', 'points:task:view', 'button', p.id, 'GET', '/api/points/tasks', 1
FROM `sys_permission` p WHERE p.permission_code = 'points:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '领取任务奖励', 'points:task:claim', 'button', p.id, 'POST', '/api/points/tasks/claim', 2
FROM `sys_permission` p WHERE p.permission_code = 'points:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看成就', 'points:achievement:view', 'button', p.id, 'GET', '/api/points/achievements', 3
FROM `sys_permission` p WHERE p.permission_code = 'points:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '积分抽奖', 'points:lottery:draw', 'button', p.id, 'POST', '/api/points/lottery', 4
FROM `sys_permission` p WHERE p.permission_code = 'points:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看抽奖记录', 'points:lottery:view', 'button', p.id, 'GET', '/api/points/lottery/records', 5
FROM `sys_permission` p WHERE p.permission_code = 'points:view';

-- 管理员权限：任务管理
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `path`, `component`, `icon`, `sort_order`) VALUES
('任务管理', 'task:manage', 'menu', 0, '/admin/tasks', 'TaskManagement', 'Task', 18);

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看任务配置', 'task:config:view', 'button', p.id, 'GET', '/api/admin/tasks', 1
FROM `sys_permission` p WHERE p.permission_code = 'task:manage';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '创建任务', 'task:config:add', 'button', p.id, 'POST', '/api/admin/tasks', 2
FROM `sys_permission` p WHERE p.permission_code = 'task:manage';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '编辑任务', 'task:config:edit', 'button', p.id, 'PUT', '/api/admin/tasks/*', 3
FROM `sys_permission` p WHERE p.permission_code = 'task:manage';

-- 管理员权限：成就管理
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `path`, `component`, `icon`, `sort_order`) VALUES
('成就管理', 'achievement:manage', 'menu', 0, '/admin/achievements', 'AchievementManagement', 'Trophy', 19);

-- 管理员权限：抽奖管理
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `path`, `component`, `icon`, `sort_order`) VALUES
('抽奖管理', 'lottery:manage', 'menu', 0, '/admin/lottery', 'LotteryManagement', 'Gift', 20);

-- 为普通学生用户分配积分优化权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, p.id FROM `sys_permission` p 
WHERE p.permission_code IN (
    'points:task:view',
    'points:task:claim',
    'points:achievement:view',
    'points:lottery:draw',
    'points:lottery:view'
);

-- 为管理员分配积分管理权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 2, p.id FROM `sys_permission` p 
WHERE p.permission_code IN (
    'task:manage',
    'task:config:view',
    'task:config:add',
    'task:config:edit',
    'achievement:manage',
    'lottery:manage'
);
