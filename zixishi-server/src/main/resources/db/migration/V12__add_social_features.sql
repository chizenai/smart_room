-- =============================================
-- 添加社交功能：学习小组、座位分享、学习动态
-- =============================================

-- 1. 学习小组表
CREATE TABLE IF NOT EXISTS `study_group` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '小组ID',
    `group_name` VARCHAR(100) NOT NULL COMMENT '小组名称',
    `group_description` VARCHAR(500) DEFAULT NULL COMMENT '小组描述',
    `group_avatar` VARCHAR(255) DEFAULT NULL COMMENT '小组头像URL',
    `creator_id` BIGINT(20) NOT NULL COMMENT '创建者ID',
    `max_members` INT(11) DEFAULT 50 COMMENT '最大成员数',
    `current_members` INT(11) DEFAULT 1 COMMENT '当前成员数',
    `is_public` TINYINT(1) DEFAULT 1 COMMENT '是否公开：1-公开，0-私有',
    `join_approval_required` TINYINT(1) DEFAULT 0 COMMENT '加入是否需要审核：1-需要，0-不需要',
    `group_tags` VARCHAR(255) DEFAULT NULL COMMENT '小组标签（JSON格式）',
    `total_study_minutes` BIGINT(20) DEFAULT 0 COMMENT '小组总学习时长（分钟）',
    `total_posts` INT(11) DEFAULT 0 COMMENT '小组动态总数',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：1-正常，0-已解散',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_creator_id` (`creator_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_is_public` (`is_public`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习小组表';

-- 2. 学习小组成员表
CREATE TABLE IF NOT EXISTS `study_group_member` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '成员记录ID',
    `group_id` BIGINT(20) NOT NULL COMMENT '小组ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
    `role` VARCHAR(20) DEFAULT 'MEMBER' COMMENT '角色：CREATOR-创建者，ADMIN-管理员，MEMBER-普通成员',
    `join_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    `total_study_minutes` BIGINT(20) DEFAULT 0 COMMENT '在小组内的总学习时长',
    `total_posts` INT(11) DEFAULT 0 COMMENT '在小组内的动态数',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否活跃：1-是，0-否（已退出）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_group_student` (`group_id`, `student_id`),
    INDEX `idx_group_id` (`group_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习小组成员表';

-- 3. 小组加入申请表
CREATE TABLE IF NOT EXISTS `group_join_request` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '申请ID',
    `group_id` BIGINT(20) NOT NULL COMMENT '小组ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '申请学生ID',
    `message` VARCHAR(200) DEFAULT NULL COMMENT '申请留言',
    `status` TINYINT(1) DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已拒绝',
    `handler_id` BIGINT(20) DEFAULT NULL COMMENT '处理人ID',
    `handle_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `handle_remark` VARCHAR(200) DEFAULT NULL COMMENT '处理备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_group_id` (`group_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小组加入申请表';

-- 4. 小组资源表
CREATE TABLE IF NOT EXISTS `group_resource` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '资源ID',
    `group_id` BIGINT(20) NOT NULL COMMENT '小组ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '上传者ID',
    `resource_name` VARCHAR(200) NOT NULL COMMENT '资源名称',
    `resource_type` VARCHAR(50) NOT NULL COMMENT '资源类型：DOCUMENT-文档，LINK-链接，IMAGE-图片，OTHER-其他',
    `resource_url` VARCHAR(500) NOT NULL COMMENT '资源URL或链接地址',
    `resource_size` BIGINT(20) DEFAULT 0 COMMENT '资源大小（字节）',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '资源描述',
    `download_count` INT(11) DEFAULT 0 COMMENT '下载次数',
    `is_visible` TINYINT(1) DEFAULT 1 COMMENT '是否可见：1-是，0-否',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_group_id` (`group_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_resource_type` (`resource_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小组资源表';

-- 5. 小组动态/心得表
CREATE TABLE IF NOT EXISTS `group_post` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '动态ID',
    `group_id` BIGINT(20) NOT NULL COMMENT '小组ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '发布者ID',
    `content` TEXT NOT NULL COMMENT '动态内容',
    `content_type` VARCHAR(20) DEFAULT 'TEXT' COMMENT '内容类型：TEXT-纯文本，RICH-富文本，CHECKIN-打卡',
    `images` TEXT DEFAULT NULL COMMENT '图片URL列表（JSON格式）',
    `study_minutes` INT(11) DEFAULT 0 COMMENT '本次学习时长（打卡时使用）',
    `study_content` VARCHAR(200) DEFAULT NULL COMMENT '学习内容（打卡时使用）',
    `like_count` INT(11) DEFAULT 0 COMMENT '点赞数',
    `comment_count` INT(11) DEFAULT 0 COMMENT '评论数',
    `is_visible` TINYINT(1) DEFAULT 1 COMMENT '是否可见：1-是，0-否',
    `is_top` TINYINT(1) DEFAULT 0 COMMENT '是否置顶：1-是，0-否',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_group_id` (`group_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_create_time` (`create_time`),
    INDEX `idx_is_top` (`is_top`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小组动态表';

-- 6. 小组动态点赞表
CREATE TABLE IF NOT EXISTS `group_post_like` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
    `post_id` BIGINT(20) NOT NULL COMMENT '动态ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '点赞者ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_post_student` (`post_id`, `student_id`),
    INDEX `idx_post_id` (`post_id`),
    INDEX `idx_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小组动态点赞表';

-- 7. 小组动态评论表
CREATE TABLE IF NOT EXISTS `group_post_comment` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `post_id` BIGINT(20) NOT NULL COMMENT '动态ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '评论者ID',
    `parent_id` BIGINT(20) DEFAULT NULL COMMENT '父评论ID（回复评论时使用）',
    `reply_to_id` BIGINT(20) DEFAULT NULL COMMENT '回复的用户ID',
    `content` VARCHAR(500) NOT NULL COMMENT '评论内容',
    `like_count` INT(11) DEFAULT 0 COMMENT '点赞数',
    `is_visible` TINYINT(1) DEFAULT 1 COMMENT '是否可见',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_post_id` (`post_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小组动态评论表';

-- 8. 座位分享表
CREATE TABLE IF NOT EXISTS `seat_share` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '分享ID',
    `reservation_id` BIGINT(20) NOT NULL COMMENT '原预约ID',
    `sharer_id` BIGINT(20) NOT NULL COMMENT '分享者ID（原预约人）',
    `seat_id` BIGINT(20) NOT NULL COMMENT '座位ID',
    `share_type` VARCHAR(20) NOT NULL COMMENT '分享类型：TEMPORARY-临时分享，TRANSFER-转让，EXCHANGE-交换',
    `share_status` VARCHAR(20) DEFAULT 'AVAILABLE' COMMENT '分享状态：AVAILABLE-可认领，CLAIMED-已认领，CANCELLED-已取消，EXPIRED-已过期',
    `share_date` DATE NOT NULL COMMENT '分享日期',
    `start_time` TIME NOT NULL COMMENT '分享开始时间',
    `end_time` TIME NOT NULL COMMENT '分享结束时间',
    `recipient_id` BIGINT(20) DEFAULT NULL COMMENT '接收者ID（认领人）',
    `claim_time` DATETIME DEFAULT NULL COMMENT '认领时间',
    `share_note` VARCHAR(200) DEFAULT NULL COMMENT '分享备注',
    `exchange_target_id` BIGINT(20) DEFAULT NULL COMMENT '交换目标座位ID（交换时使用）',
    `exchange_requester_id` BIGINT(20) DEFAULT NULL COMMENT '交换请求者ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_sharer_id` (`sharer_id`),
    INDEX `idx_seat_id` (`seat_id`),
    INDEX `idx_reservation_id` (`reservation_id`),
    INDEX `idx_recipient_id` (`recipient_id`),
    INDEX `idx_share_status` (`share_status`),
    INDEX `idx_share_date` (`share_date`),
    INDEX `idx_share_type` (`share_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='座位分享表';

-- 9. 座位交换请求表
CREATE TABLE IF NOT EXISTS `seat_exchange_request` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '请求ID',
    `requester_id` BIGINT(20) NOT NULL COMMENT '请求者ID',
    `requester_reservation_id` BIGINT(20) NOT NULL COMMENT '请求者的预约ID',
    `requester_seat_id` BIGINT(20) NOT NULL COMMENT '请求者的座位ID',
    `target_id` BIGINT(20) NOT NULL COMMENT '目标用户ID',
    `target_reservation_id` BIGINT(20) NOT NULL COMMENT '目标用户的预约ID',
    `target_seat_id` BIGINT(20) NOT NULL COMMENT '目标座位ID',
    `exchange_date` DATE NOT NULL COMMENT '交换日期',
    `request_message` VARCHAR(200) DEFAULT NULL COMMENT '请求消息',
    `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING-待处理，ACCEPTED-已接受，REJECTED-已拒绝，CANCELLED-已取消',
    `handler_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `handler_remark` VARCHAR(200) DEFAULT NULL COMMENT '处理备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_requester_id` (`requester_id`),
    INDEX `idx_target_id` (`target_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_exchange_date` (`exchange_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='座位交换请求表';

-- 10. 用户关注表
CREATE TABLE IF NOT EXISTS `user_follow` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '关注ID',
    `follower_id` BIGINT(20) NOT NULL COMMENT '关注者ID',
    `following_id` BIGINT(20) NOT NULL COMMENT '被关注者ID',
    `is_mutual` TINYINT(1) DEFAULT 0 COMMENT '是否互关：1-是，0-否',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_follower_following` (`follower_id`, `following_id`),
    INDEX `idx_follower_id` (`follower_id`),
    INDEX `idx_following_id` (`following_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户关注表';

-- 11. 学习动态表（全局）
CREATE TABLE IF NOT EXISTS `study_post` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '动态ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '发布者ID',
    `content` TEXT NOT NULL COMMENT '动态内容',
    `content_type` VARCHAR(20) DEFAULT 'TEXT' COMMENT '内容类型：TEXT-纯文本，RICH-富文本，CHECKIN-打卡，SHARE-分享',
    `visibility` VARCHAR(20) DEFAULT 'PUBLIC' COMMENT '可见性：PUBLIC-公开，FOLLOWERS-仅粉丝可见，PRIVATE-仅自己可见',
    `images` TEXT DEFAULT NULL COMMENT '图片URL列表（JSON格式）',
    `study_minutes` INT(11) DEFAULT 0 COMMENT '本次学习时长（打卡时使用）',
    `study_content` VARCHAR(200) DEFAULT NULL COMMENT '学习内容（打卡时使用）',
    `seat_id` BIGINT(20) DEFAULT NULL COMMENT '关联座位ID',
    `room_id` BIGINT(20) DEFAULT NULL COMMENT '关联自习室ID',
    `group_id` BIGINT(20) DEFAULT NULL COMMENT '关联小组ID（同步到小组时使用）',
    `like_count` INT(11) DEFAULT 0 COMMENT '点赞数',
    `comment_count` INT(11) DEFAULT 0 COMMENT '评论数',
    `share_count` INT(11) DEFAULT 0 COMMENT '分享数',
    `is_visible` TINYINT(1) DEFAULT 1 COMMENT '是否可见：1-是，0-否',
    `is_top` TINYINT(1) DEFAULT 0 COMMENT '是否置顶：1-是，0-否',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_create_time` (`create_time`),
    INDEX `idx_visibility` (`visibility`),
    INDEX `idx_group_id` (`group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习动态表';

-- 12. 学习动态点赞表
CREATE TABLE IF NOT EXISTS `study_post_like` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
    `post_id` BIGINT(20) NOT NULL COMMENT '动态ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '点赞者ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_post_student` (`post_id`, `student_id`),
    INDEX `idx_post_id` (`post_id`),
    INDEX `idx_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习动态点赞表';

-- 13. 学习动态评论表
CREATE TABLE IF NOT EXISTS `study_post_comment` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `post_id` BIGINT(20) NOT NULL COMMENT '动态ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '评论者ID',
    `parent_id` BIGINT(20) DEFAULT NULL COMMENT '父评论ID（回复评论时使用）',
    `reply_to_id` BIGINT(20) DEFAULT NULL COMMENT '回复的用户ID',
    `content` VARCHAR(500) NOT NULL COMMENT '评论内容',
    `like_count` INT(11) DEFAULT 0 COMMENT '点赞数',
    `is_visible` TINYINT(1) DEFAULT 1 COMMENT '是否可见',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_post_id` (`post_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习动态评论表';

-- 14. 学习动态分享记录表
CREATE TABLE IF NOT EXISTS `study_post_share` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '分享记录ID',
    `original_post_id` BIGINT(20) NOT NULL COMMENT '原动态ID',
    `sharer_id` BIGINT(20) NOT NULL COMMENT '分享者ID',
    `share_content` VARCHAR(500) DEFAULT NULL COMMENT '分享时的附加内容',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_original_post_id` (`original_post_id`),
    INDEX `idx_sharer_id` (`sharer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习动态分享记录表';

-- 15. 添加相关权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `path`, `component`, `icon`, `sort_order`) VALUES
('学习小组', 'study-group:view', 'menu', 0, '/student/study-groups', 'StudyGroups', 'Team', 13),
('座位分享', 'seat-share:view', 'menu', 0, '/student/seat-share', 'SeatShare', 'ShareAlt', 14),
('学习动态', 'study-post:view', 'menu', 0, '/student/study-posts', 'StudyPosts', 'Moment', 15);

-- 学习小组管理相关权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '创建小组', 'study-group:add', 'button', p.id, 'POST', '/api/study-group', 1
FROM `sys_permission` p WHERE p.permission_code = 'study-group:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看小组', 'study-group:view', 'button', p.id, 'GET', '/api/study-group/*', 2
FROM `sys_permission` p WHERE p.permission_code = 'study-group:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '更新小组', 'study-group:edit', 'button', p.id, 'PUT', '/api/study-group/*', 3
FROM `sys_permission` p WHERE p.permission_code = 'study-group:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '加入小组', 'study-group:join', 'button', p.id, 'POST', '/api/study-group/join', 4
FROM `sys_permission` p WHERE p.permission_code = 'study-group:view';

-- 座位分享相关权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '分享座位', 'seat-share:add', 'button', p.id, 'POST', '/api/seat-share', 1
FROM `sys_permission` p WHERE p.permission_code = 'seat-share:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看分享', 'seat-share:view', 'button', p.id, 'GET', '/api/seat-share/*', 2
FROM `sys_permission` p WHERE p.permission_code = 'seat-share:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '认领座位', 'seat-share:claim', 'button', p.id, 'POST', '/api/seat-share/claim', 3
FROM `sys_permission` p WHERE p.permission_code = 'seat-share:view';

-- 学习动态相关权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '发布动态', 'study-post:add', 'button', p.id, 'POST', '/api/study-post', 1
FROM `sys_permission` p WHERE p.permission_code = 'study-post:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看动态', 'study-post:view', 'button', p.id, 'GET', '/api/study-post/*', 2
FROM `sys_permission` p WHERE p.permission_code = 'study-post:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '关注用户', 'study-post:follow', 'button', p.id, 'POST', '/api/user-follow', 3
FROM `sys_permission` p WHERE p.permission_code = 'study-post:view';

-- 为普通学生用户分配新权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, p.id FROM `sys_permission` p 
WHERE p.permission_code IN (
    'study-group:view',
    'study-group:add',
    'study-group:edit',
    'study-group:join',
    'seat-share:view',
    'seat-share:add',
    'seat-share:claim',
    'study-post:view',
    'study-post:add',
    'study-post:follow'
);
