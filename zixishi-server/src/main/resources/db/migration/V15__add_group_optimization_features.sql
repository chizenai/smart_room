-- =============================================
-- 添加学习小组优化功能
-- 包含：小组任务/作业管理、小组活动安排、小组公告板
-- =============================================

-- 1. 小组任务表
CREATE TABLE IF NOT EXISTS `group_task` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '任务ID',
    `group_id` BIGINT(20) NOT NULL COMMENT '小组ID',
    `creator_id` BIGINT(20) NOT NULL COMMENT '创建者ID',
    `title` VARCHAR(100) NOT NULL COMMENT '任务标题',
    `description` TEXT COMMENT '任务描述',
    `task_type` VARCHAR(20) DEFAULT 'TASK' COMMENT '任务类型：TASK-普通任务，ASSIGNMENT-作业，PROJECT-项目',
    `priority` VARCHAR(20) DEFAULT 'NORMAL' COMMENT '优先级：LOW-低，NORMAL-中，HIGH-高，URGENT-紧急',
    `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING-待开始，IN_PROGRESS-进行中，REVIEWING-审核中，COMPLETED-已完成，CANCELLED-已取消',
    `points` INT(11) DEFAULT 0 COMMENT '完成任务获得的积分',
    `parent_task_id` BIGINT(20) DEFAULT NULL COMMENT '父任务ID（用于子任务）',
    `start_time` DATETIME DEFAULT NULL COMMENT '开始时间',
    `deadline` DATETIME DEFAULT NULL COMMENT '截止时间',
    `complete_time` DATETIME DEFAULT NULL COMMENT '完成时间',
    `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除：1-是，0-否',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_group_id` (`group_id`),
    INDEX `idx_creator_id` (`creator_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_deadline` (`deadline`),
    INDEX `idx_parent_task_id` (`parent_task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小组任务表';

-- 2. 小组任务成员表（分配任务给成员）
CREATE TABLE IF NOT EXISTS `group_task_member` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `task_id` BIGINT(20) NOT NULL COMMENT '任务ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '成员ID',
    `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING-待开始，IN_PROGRESS-进行中，SUBMITTED-已提交，COMPLETED-已完成',
    `submit_content` TEXT COMMENT '提交内容',
    `submit_time` DATETIME DEFAULT NULL COMMENT '提交时间',
    `feedback` TEXT COMMENT '反馈内容',
    `feedback_time` DATETIME DEFAULT NULL COMMENT '反馈时间',
    `score` INT(11) DEFAULT NULL COMMENT '得分',
    `points_awarded` INT(11) DEFAULT 0 COMMENT '实际获得积分',
    `is_awarded` TINYINT(1) DEFAULT 0 COMMENT '积分是否已发放：1-是，0-否',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_task_student` (`task_id`, `student_id`),
    INDEX `idx_task_id` (`task_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小组任务成员表';

-- 3. 小组活动表
CREATE TABLE IF NOT EXISTS `group_activity` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '活动ID',
    `group_id` BIGINT(20) NOT NULL COMMENT '小组ID',
    `creator_id` BIGINT(20) NOT NULL COMMENT '创建者ID',
    `title` VARCHAR(100) NOT NULL COMMENT '活动标题',
    `description` TEXT COMMENT '活动描述',
    `activity_type` VARCHAR(20) DEFAULT 'MEETING' COMMENT '活动类型：MEETING-会议，STUDY-学习，DISCUSSION-讨论，OTHER-其他',
    `location` VARCHAR(100) DEFAULT NULL COMMENT '活动地点',
    `location_type` VARCHAR(20) DEFAULT 'ONLINE' COMMENT '地点类型：ONLINE-线上，OFFLINE-线下',
    `max_participants` INT(11) DEFAULT NULL COMMENT '最大参与人数（NULL表示不限制）',
    `current_participants` INT(11) DEFAULT 0 COMMENT '当前参与人数',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME NOT NULL COMMENT '结束时间',
    `reminder_time` DATETIME DEFAULT NULL COMMENT '提醒时间',
    `is_reminder_sent` TINYINT(1) DEFAULT 0 COMMENT '提醒是否已发送：1-是，0-否',
    `status` VARCHAR(20) DEFAULT 'UPCOMING' COMMENT '状态：UPCOMING-即将开始，ONGOING-进行中，COMPLETED-已完成，CANCELLED-已取消',
    `is_public` TINYINT(1) DEFAULT 0 COMMENT '是否公开给其他小组：1-是，0-否',
    `points` INT(11) DEFAULT 0 COMMENT '参与活动获得的积分',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_group_id` (`group_id`),
    INDEX `idx_creator_id` (`creator_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_start_time` (`start_time`),
    INDEX `idx_end_time` (`end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小组活动表';

-- 4. 小组活动成员表
CREATE TABLE IF NOT EXISTS `group_activity_member` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `activity_id` BIGINT(20) NOT NULL COMMENT '活动ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '成员ID',
    `status` VARCHAR(20) DEFAULT 'REGISTERED' COMMENT '状态：REGISTERED-已报名，CHECKED_IN-已签到，ABSENT-缺席，CANCELLED-已取消',
    `register_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    `checkin_time` DATETIME DEFAULT NULL COMMENT '签到时间',
    `is_awarded` TINYINT(1) DEFAULT 0 COMMENT '积分是否已发放：1-是，0-否',
    `points_awarded` INT(11) DEFAULT 0 COMMENT '实际获得积分',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_activity_student` (`activity_id`, `student_id`),
    INDEX `idx_activity_id` (`activity_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小组活动成员表';

-- 5. 小组公告表
CREATE TABLE IF NOT EXISTS `group_announcement` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `group_id` BIGINT(20) NOT NULL COMMENT '小组ID',
    `creator_id` BIGINT(20) NOT NULL COMMENT '创建者ID',
    `title` VARCHAR(100) NOT NULL COMMENT '公告标题',
    `content` TEXT NOT NULL COMMENT '公告内容',
    `announcement_type` VARCHAR(20) DEFAULT 'NORMAL' COMMENT '公告类型：NORMAL-普通，IMPORTANT-重要，EMERGENCY-紧急',
    `is_top` TINYINT(1) DEFAULT 0 COMMENT '是否置顶：1-是，0-否',
    `top_order` INT(11) DEFAULT 0 COMMENT '置顶排序（数字越大越靠前）',
    `is_pinned` TINYINT(1) DEFAULT 0 COMMENT '是否钉在聊天顶部：1-是，0-否',
    `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间（NULL表示永不过期）',
    `view_count` INT(11) DEFAULT 0 COMMENT '查看次数',
    `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除：1-是，0-否',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_group_id` (`group_id`),
    INDEX `idx_creator_id` (`creator_id`),
    INDEX `idx_is_top` (`is_top`),
    INDEX `idx_is_pinned` (`is_pinned`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小组公告表';

-- 6. 小组公告已读记录表
CREATE TABLE IF NOT EXISTS `group_announcement_read` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `announcement_id` BIGINT(20) NOT NULL COMMENT '公告ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '用户ID',
    `read_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '阅读时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_announcement_student` (`announcement_id`, `student_id`),
    INDEX `idx_announcement_id` (`announcement_id`),
    INDEX `idx_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小组公告已读记录表';

-- 7. 扩展小组资源表，添加更多字段
ALTER TABLE `group_resource` 
ADD COLUMN `folder_id` BIGINT(20) DEFAULT NULL COMMENT '文件夹ID' AFTER `student_id`,
ADD COLUMN `resource_tags` VARCHAR(255) DEFAULT NULL COMMENT '资源标签（JSON格式）' AFTER `resource_type`,
ADD COLUMN `is_folder` TINYINT(1) DEFAULT 0 COMMENT '是否为文件夹：1-是，0-否' AFTER `is_visible`;

-- 添加文件夹索引
CREATE INDEX idx_group_resource_folder ON `group_resource`(`folder_id`);
CREATE INDEX idx_group_resource_is_folder ON `group_resource`(`is_folder`);

-- 8. 添加小组优化相关权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '创建任务', 'study-group:task:add', 'button', p.id, 'POST', '/api/study-group/task', 1
FROM `sys_permission` p WHERE p.permission_code = 'study-group:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看任务', 'study-group:task:view', 'button', p.id, 'GET', '/api/study-group/task/*', 2
FROM `sys_permission` p WHERE p.permission_code = 'study-group:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '更新任务', 'study-group:task:edit', 'button', p.id, 'PUT', '/api/study-group/task/*', 3
FROM `sys_permission` p WHERE p.permission_code = 'study-group:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '创建活动', 'study-group:activity:add', 'button', p.id, 'POST', '/api/study-group/activity', 4
FROM `sys_permission` p WHERE p.permission_code = 'study-group:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看活动', 'study-group:activity:view', 'button', p.id, 'GET', '/api/study-group/activity/*', 5
FROM `sys_permission` p WHERE p.permission_code = 'study-group:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '发布公告', 'study-group:announcement:add', 'button', p.id, 'POST', '/api/study-group/announcement', 6
FROM `sys_permission` p WHERE p.permission_code = 'study-group:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看公告', 'study-group:announcement:view', 'button', p.id, 'GET', '/api/study-group/announcement/*', 7
FROM `sys_permission` p WHERE p.permission_code = 'study-group:view';

-- 为普通学生用户分配小组优化权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, p.id FROM `sys_permission` p 
WHERE p.permission_code IN (
    'study-group:task:add',
    'study-group:task:view',
    'study-group:task:edit',
    'study-group:activity:add',
    'study-group:activity:view',
    'study-group:announcement:add',
    'study-group:announcement:view'
);
