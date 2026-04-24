-- =============================================
-- 添加学习动态增强功能
-- 包含：话题标签、@用户提及、热门动态排行榜、动态收藏、动态举报/审核
-- =============================================

-- 1. 话题标签表
CREATE TABLE IF NOT EXISTS `topic_tag` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '标签ID',
    `tag_name` VARCHAR(50) NOT NULL COMMENT '标签名称（不带#号）',
    `tag_color` VARCHAR(20) DEFAULT NULL COMMENT '标签颜色（HEX格式）',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '标签描述',
    `use_count` INT(11) DEFAULT 0 COMMENT '使用次数',
    `post_count` INT(11) DEFAULT 0 COMMENT '关联动态数',
    `is_hot` TINYINT(1) DEFAULT 0 COMMENT '是否热门标签：1-是，0-否',
    `sort_order` INT(11) DEFAULT 0 COMMENT '排序（数字越大越靠前）',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用：1-是，0-否',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tag_name` (`tag_name`),
    INDEX `idx_use_count` (`use_count`),
    INDEX `idx_is_hot` (`is_hot`),
    INDEX `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='话题标签表';

-- 2. 动态标签关联表
CREATE TABLE IF NOT EXISTS `study_post_tag` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `post_id` BIGINT(20) NOT NULL COMMENT '动态ID',
    `tag_id` BIGINT(20) NOT NULL COMMENT '标签ID',
    `tag_name` VARCHAR(50) NOT NULL COMMENT '标签名称（冗余存储）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_post_tag` (`post_id`, `tag_id`),
    INDEX `idx_post_id` (`post_id`),
    INDEX `idx_tag_id` (`tag_id`),
    INDEX `idx_tag_name` (`tag_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='动态标签关联表';

-- 3. @用户提及记录表
CREATE TABLE IF NOT EXISTS `post_mention` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `post_id` BIGINT(20) NOT NULL COMMENT '动态ID',
    `comment_id` BIGINT(20) DEFAULT NULL COMMENT '评论ID（评论中@时使用）',
    `mentioner_id` BIGINT(20) NOT NULL COMMENT '提及者ID',
    `mentioned_id` BIGINT(20) NOT NULL COMMENT '被提及者ID',
    `content_type` VARCHAR(20) DEFAULT 'POST' COMMENT '内容类型：POST-动态，COMMENT-评论',
    `is_read` TINYINT(1) DEFAULT 0 COMMENT '是否已读：1-是，0-否',
    `read_time` DATETIME DEFAULT NULL COMMENT '阅读时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_post_id` (`post_id`),
    INDEX `idx_comment_id` (`comment_id`),
    INDEX `idx_mentioned_id` (`mentioned_id`),
    INDEX `idx_mentioner_id` (`mentioner_id`),
    INDEX `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户提及记录表';

-- 4. 动态收藏表
CREATE TABLE IF NOT EXISTS `study_post_favorite` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '收藏者ID',
    `post_id` BIGINT(20) NOT NULL COMMENT '动态ID',
    `folder_id` BIGINT(20) DEFAULT NULL COMMENT '收藏夹ID（NULL表示默认收藏夹）',
    `remark` VARCHAR(200) DEFAULT NULL COMMENT '收藏备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_student_post` (`student_id`, `post_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_post_id` (`post_id`),
    INDEX `idx_folder_id` (`folder_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='动态收藏表';

-- 5. 收藏夹表
CREATE TABLE IF NOT EXISTS `favorite_folder` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '收藏夹ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '用户ID',
    `folder_name` VARCHAR(50) NOT NULL COMMENT '收藏夹名称',
    `folder_icon` VARCHAR(50) DEFAULT NULL COMMENT '收藏夹图标',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '收藏夹描述',
    `favorite_count` INT(11) DEFAULT 0 COMMENT '收藏数量',
    `is_default` TINYINT(1) DEFAULT 0 COMMENT '是否默认收藏夹：1-是，0-否',
    `is_private` TINYINT(1) DEFAULT 1 COMMENT '是否私有：1-是，0-否（公开）',
    `sort_order` INT(11) DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_is_default` (`is_default`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏夹表';

-- 6. 动态举报表
CREATE TABLE IF NOT EXISTS `study_post_report` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '举报ID',
    `post_id` BIGINT(20) NOT NULL COMMENT '动态ID',
    `comment_id` BIGINT(20) DEFAULT NULL COMMENT '评论ID（举报评论时使用）',
    `reporter_id` BIGINT(20) NOT NULL COMMENT '举报者ID',
    `report_type` VARCHAR(50) NOT NULL COMMENT '举报类型：SPAM-垃圾信息，HARASSMENT-骚扰，VIOLENCE-暴力，ADULT-成人内容，FAKE-虚假信息，OTHER-其他',
    `report_reason` VARCHAR(500) DEFAULT NULL COMMENT '举报原因描述',
    `evidence_images` TEXT DEFAULT NULL COMMENT '证据图片URL列表（JSON格式）',
    `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING-待处理，UNDER_REVIEW-审核中，RESOLVED-已处理，DISMISSED-已驳回',
    `handler_id` BIGINT(20) DEFAULT NULL COMMENT '处理人ID（管理员）',
    `handle_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `handle_result` VARCHAR(20) DEFAULT NULL COMMENT '处理结果：DELETE-删除内容，WARNING-警告，BAN-封禁，NO_ACTION-无动作',
    `handle_remark` VARCHAR(500) DEFAULT NULL COMMENT '处理备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_post_id` (`post_id`),
    INDEX `idx_comment_id` (`comment_id`),
    INDEX `idx_reporter_id` (`reporter_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='动态举报表';

-- 7. 扩展学习动态表，添加热门相关字段
ALTER TABLE `study_post` 
ADD COLUMN `hot_score` DECIMAL(10,2) DEFAULT 0.00 COMMENT '热门评分（用于热门排行榜）' AFTER `share_count`,
ADD COLUMN `report_count` INT(11) DEFAULT 0 COMMENT '举报次数' AFTER `hot_score`,
ADD COLUMN `audit_status` VARCHAR(20) DEFAULT 'PASSED' COMMENT '审核状态：PENDING-待审核，PASSED-已通过，REJECTED-已拒绝' AFTER `report_count`;

-- 添加索引
CREATE INDEX idx_study_post_hot_score ON `study_post`(`hot_score`);
CREATE INDEX idx_study_post_audit_status ON `study_post`(`audit_status`);

-- 8. 扩展小组动态表，添加热门相关字段
ALTER TABLE `group_post` 
ADD COLUMN `hot_score` DECIMAL(10,2) DEFAULT 0.00 COMMENT '热门评分' AFTER `comment_count`,
ADD COLUMN `report_count` INT(11) DEFAULT 0 COMMENT '举报次数' AFTER `hot_score`,
ADD COLUMN `audit_status` VARCHAR(20) DEFAULT 'PASSED' COMMENT '审核状态' AFTER `report_count`;

-- 添加索引
CREATE INDEX idx_group_post_hot_score ON `group_post`(`hot_score`);

-- 9. 初始化一些热门标签
INSERT IGNORE INTO `topic_tag` (`tag_name`, `description`, `is_hot`, `sort_order`, `create_time`) VALUES
('考研', '考研备考相关', 1, 1, NOW()),
('考公', '公务员考试备考', 1, 2, NOW()),
('四六级', '英语四六级考试', 1, 3, NOW()),
('雅思', '雅思考试备考', 1, 4, NOW()),
('托福', '托福考试备考', 0, 5, NOW()),
('GRE', 'GRE考试备考', 0, 6, NOW()),
('期末复习', '期末考试复习', 1, 7, NOW()),
('毕业设计', '毕业设计/论文', 0, 8, NOW()),
('编程学习', '编程技术学习', 1, 9, NOW()),
('读书', '阅读分享', 0, 10, NOW()),
('健身', '健身运动', 0, 11, NOW()),
('早起打卡', '早起学习打卡', 1, 12, NOW());

-- 10. 添加学习动态增强相关权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '收藏动态', 'study-post:favorite:add', 'button', p.id, 'POST', '/api/study-post/favorite', 1
FROM `sys_permission` p WHERE p.permission_code = 'study-post:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看收藏', 'study-post:favorite:view', 'button', p.id, 'GET', '/api/study-post/favorite/*', 2
FROM `sys_permission` p WHERE p.permission_code = 'study-post:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '举报动态', 'study-post:report:add', 'button', p.id, 'POST', '/api/study-post/report', 3
FROM `sys_permission` p WHERE p.permission_code = 'study-post:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看热门标签', 'study-post:tag:view', 'button', p.id, 'GET', '/api/study-post/tags', 4
FROM `sys_permission` p WHERE p.permission_code = 'study-post:view';

-- 管理员审核权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `path`, `component`, `icon`, `sort_order`) VALUES
('举报管理', 'report:manage', 'menu', 0, '/admin/reports', 'ReportManagement', 'Report', 17);

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看举报列表', 'report:view', 'button', p.id, 'GET', '/api/admin/reports', 1
FROM `sys_permission` p WHERE p.permission_code = 'report:manage';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '处理举报', 'report:handle', 'button', p.id, 'PUT', '/api/admin/reports/*', 2
FROM `sys_permission` p WHERE p.permission_code = 'report:manage';

-- 为普通学生用户分配动态增强权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, p.id FROM `sys_permission` p 
WHERE p.permission_code IN (
    'study-post:favorite:add',
    'study-post:favorite:view',
    'study-post:report:add',
    'study-post:tag:view'
);

-- 为管理员分配举报管理权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 2, p.id FROM `sys_permission` p 
WHERE p.permission_code IN (
    'report:manage',
    'report:view',
    'report:handle'
);
