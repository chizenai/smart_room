-- =============================================
-- 添加即时通讯功能
-- 包含：聊天会话、聊天消息、消息已读记录
-- =============================================

-- 1. 聊天会话表（支持小组聊天和用户私信）
CREATE TABLE IF NOT EXISTS `chat_session` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '会话ID',
    `session_type` VARCHAR(20) NOT NULL COMMENT '会话类型：GROUP-小组聊天，PRIVATE-私信',
    `group_id` BIGINT(20) DEFAULT NULL COMMENT '小组ID（小组聊天时使用）',
    `name` VARCHAR(100) DEFAULT NULL COMMENT '会话名称（小组聊天为小组名，私信为对方用户名）',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '会话头像URL',
    `last_message` VARCHAR(500) DEFAULT NULL COMMENT '最后一条消息',
    `last_message_time` DATETIME DEFAULT NULL COMMENT '最后一条消息时间',
    `last_message_sender_id` BIGINT(20) DEFAULT NULL COMMENT '最后一条消息发送者ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_group_session` (`group_id`),
    INDEX `idx_session_type` (`session_type`),
    INDEX `idx_last_message_time` (`last_message_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天会话表';

-- 2. 聊天会话成员表（用于记录每个用户在会话中的信息，如未读数）
CREATE TABLE IF NOT EXISTS `chat_session_member` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `session_id` BIGINT(20) NOT NULL COMMENT '会话ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '用户ID',
    `unread_count` INT(11) DEFAULT 0 COMMENT '未读消息数',
    `last_read_message_id` BIGINT(20) DEFAULT NULL COMMENT '最后已读消息ID',
    `last_read_time` DATETIME DEFAULT NULL COMMENT '最后阅读时间',
    `is_muted` TINYINT(1) DEFAULT 0 COMMENT '是否免打扰：1-是，0-否',
    `is_top` TINYINT(1) DEFAULT 0 COMMENT '是否置顶：1-是，0-否',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否在会话中：1-是，0-否（已退出）',
    `join_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_session_student` (`session_id`, `student_id`),
    INDEX `idx_session_id` (`session_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天会话成员表';

-- 3. 聊天消息表
CREATE TABLE IF NOT EXISTS `chat_message` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    `session_id` BIGINT(20) NOT NULL COMMENT '会话ID',
    `sender_id` BIGINT(20) NOT NULL COMMENT '发送者ID',
    `message_type` VARCHAR(20) DEFAULT 'TEXT' COMMENT '消息类型：TEXT-文本，IMAGE-图片，FILE-文件，SYSTEM-系统消息',
    `content` TEXT COMMENT '消息内容',
    `media_url` VARCHAR(500) DEFAULT NULL COMMENT '媒体文件URL（图片、文件时使用）',
    `media_name` VARCHAR(200) DEFAULT NULL COMMENT '媒体文件名称',
    `media_size` BIGINT(20) DEFAULT 0 COMMENT '媒体文件大小（字节）',
    `reply_to_id` BIGINT(20) DEFAULT NULL COMMENT '回复的消息ID',
    `is_recalled` TINYINT(1) DEFAULT 0 COMMENT '是否撤回：1-是，0-否',
    `recall_time` DATETIME DEFAULT NULL COMMENT '撤回时间',
    `send_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_session_id` (`session_id`),
    INDEX `idx_sender_id` (`sender_id`),
    INDEX `idx_send_time` (`send_time`),
    INDEX `idx_session_time` (`session_id`, `send_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天消息表';

-- 4. 私信会话关联表（用于快速查询两个用户之间的私信会话）
CREATE TABLE IF NOT EXISTS `private_chat_relation` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `session_id` BIGINT(20) NOT NULL COMMENT '会话ID',
    `user1_id` BIGINT(20) NOT NULL COMMENT '用户1ID（较小的ID）',
    `user2_id` BIGINT(20) NOT NULL COMMENT '用户2ID（较大的ID）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_pair` (`user1_id`, `user2_id`),
    INDEX `idx_session_id` (`session_id`),
    INDEX `idx_user1_id` (`user1_id`),
    INDEX `idx_user2_id` (`user2_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='私信会话关联表';

-- 5. 扩展通知表类型，支持更多通知类型
-- 为通知表添加更多字段以支持丰富的通知内容
ALTER TABLE `notification` 
ADD COLUMN `extra_data` TEXT DEFAULT NULL COMMENT '额外数据（JSON格式，用于存储通知相关的扩展信息）' AFTER `read_time`;

-- 添加通知类型索引
CREATE INDEX idx_notification_type ON `notification`(`type`);
CREATE INDEX idx_notification_is_read ON `notification`(`is_read`);

-- 6. 预约提醒记录表（用于定时发送预约提醒）
CREATE TABLE IF NOT EXISTS `reservation_reminder` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '提醒记录ID',
    `reservation_id` BIGINT(20) NOT NULL COMMENT '预约ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
    `reminder_type` VARCHAR(20) NOT NULL COMMENT '提醒类型：BEFORE_1H-提前1小时，BEFORE_30M-提前30分钟，START-开始时',
    `reminder_time` DATETIME NOT NULL COMMENT '提醒时间',
    `is_sent` TINYINT(1) DEFAULT 0 COMMENT '是否已发送：1-是，0-否',
    `send_time` DATETIME DEFAULT NULL COMMENT '实际发送时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_reservation_id` (`reservation_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_reminder_time` (`reminder_time`),
    INDEX `idx_is_sent` (`is_sent`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约提醒记录表';

-- 7. 为现有学习小组创建聊天会话
-- 插入小组聊天会话
INSERT INTO `chat_session` (`session_type`, `group_id`, `name`, `avatar`, `create_time`, `update_time`)
SELECT 'GROUP', `id`, `group_name`, `group_avatar`, `create_time`, `update_time`
FROM `study_group` WHERE `status` = 1;

-- 为小组会话添加成员
INSERT INTO `chat_session_member` (`session_id`, `student_id`, `unread_count`, `is_active`, `join_time`, `create_time`, `update_time`)
SELECT cs.`id`, gm.`student_id`, 0, 1, gm.`join_time`, NOW(), NOW()
FROM `chat_session` cs
JOIN `study_group` sg ON cs.`group_id` = sg.`id`
JOIN `study_group_member` gm ON sg.`id` = gm.`group_id`
WHERE cs.`session_type` = 'GROUP' AND gm.`is_active` = 1;

-- 8. 添加即时通讯相关权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `path`, `component`, `icon`, `sort_order`) VALUES
('即时通讯', 'chat:view', 'menu', 0, '/student/chat', 'Chat', 'Message', 16);

-- 聊天相关权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看会话列表', 'chat:session:view', 'button', p.id, 'GET', '/api/chat/sessions', 1
FROM `sys_permission` p WHERE p.permission_code = 'chat:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '发送消息', 'chat:message:send', 'button', p.id, 'POST', '/api/chat/messages', 2
FROM `sys_permission` p WHERE p.permission_code = 'chat:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看历史消息', 'chat:message:view', 'button', p.id, 'GET', '/api/chat/messages/*', 3
FROM `sys_permission` p WHERE p.permission_code = 'chat:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '标记已读', 'chat:message:read', 'button', p.id, 'PUT', '/api/chat/messages/read', 4
FROM `sys_permission` p WHERE p.permission_code = 'chat:view';

-- 为普通学生用户分配聊天权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, p.id FROM `sys_permission` p 
WHERE p.permission_code IN (
    'chat:view',
    'chat:session:view',
    'chat:message:send',
    'chat:message:view',
    'chat:message:read'
);
