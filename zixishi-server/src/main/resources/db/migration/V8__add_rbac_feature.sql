-- =============================================
-- RBAC权限管理功能
-- 包含：角色管理、权限管理、管理员角色关联
-- =============================================

-- 1. 创建角色表
CREATE TABLE IF NOT EXISTS `sys_role` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `role_code` VARCHAR(50) NOT NULL COMMENT '角色代码',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    `sort_order` INT(11) DEFAULT 0 COMMENT '排序顺序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统角色表';

-- 2. 创建权限表
CREATE TABLE IF NOT EXISTS `sys_permission` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '权限ID',
    `permission_name` VARCHAR(100) NOT NULL COMMENT '权限名称',
    `permission_code` VARCHAR(100) NOT NULL COMMENT '权限代码',
    `resource_type` VARCHAR(20) DEFAULT 'menu' COMMENT '资源类型：menu-菜单，button-按钮，api-接口',
    `parent_id` BIGINT(20) DEFAULT 0 COMMENT '父权限ID',
    `path` VARCHAR(255) DEFAULT NULL COMMENT '路由路径',
    `component` VARCHAR(255) DEFAULT NULL COMMENT '组件路径',
    `icon` VARCHAR(100) DEFAULT NULL COMMENT '菜单图标',
    `api_method` VARCHAR(20) DEFAULT NULL COMMENT '接口方法：GET,POST,PUT,DELETE',
    `api_url` VARCHAR(255) DEFAULT NULL COMMENT '接口URL',
    `sort_order` INT(11) DEFAULT 0 COMMENT '排序顺序',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_permission_code` (`permission_code`),
    INDEX `idx_parent_id` (`parent_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统权限表';

-- 3. 创建角色权限关联表
CREATE TABLE IF NOT EXISTS `sys_role_permission` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '关联ID',
    `role_id` BIGINT(20) NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT(20) NOT NULL COMMENT '权限ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    INDEX `idx_role_id` (`role_id`),
    INDEX `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 4. 创建管理员角色关联表
CREATE TABLE IF NOT EXISTS `sys_admin_role` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '关联ID',
    `admin_id` BIGINT(20) NOT NULL COMMENT '管理员ID',
    `role_id` BIGINT(20) NOT NULL COMMENT '角色ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_admin_role` (`admin_id`, `role_id`),
    INDEX `idx_admin_id` (`admin_id`),
    INDEX `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员角色关联表';

-- 5. 初始化角色数据
INSERT INTO `sys_role` (`role_name`, `role_code`, `description`, `sort_order`) VALUES
('超级管理员', 'SUPER_ADMIN', '拥有系统全部权限，可管理其他管理员账号', 1),
('普通管理员', 'ADMIN', '管理座位、预约、公告、查看统计', 2),
('数据管理员', 'DATA_ADMIN', '查看统计、导出报表，不能修改任何数据', 3);

-- 6. 初始化权限数据
-- 菜单权限
INSERT INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `path`, `component`, `icon`, `sort_order`) VALUES
('自习室管理', 'room:view', 'menu', 0, '/admin/room-management', 'RoomManagement', 'OfficeBuilding', 1),
('座位管理', 'seat:view', 'menu', 0, '/admin/seat-management', 'SeatManagement', 'Monitor', 2),
('数据统计', 'statistics:view', 'menu', 0, '/admin/dashboard', 'Dashboard', 'TrendCharts', 3),
('公告管理', 'announcement:view', 'menu', 0, '/admin/announcements', 'Announcements', 'Bell', 4),
('违约管理', 'violation:view', 'menu', 0, '/admin/violations', 'Violations', 'Warning', 5),
('积分商城管理', 'points-mall:view', 'menu', 0, '/admin/points-mall', 'PointsMallManagement', 'Present', 6),
('账号管理', 'admin:view', 'menu', 0, '/admin/admin-management', 'AdminManagement', 'User', 7);

-- 按钮和API权限
INSERT INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`) VALUES
-- 自习室管理相关权限
('新增自习室', 'room:add', 'button', 1, 'POST', '/api/rooms', 1),
('编辑自习室', 'room:edit', 'button', 1, 'PUT', '/api/rooms/*', 2),
('删除自习室', 'room:delete', 'button', 1, 'DELETE', '/api/rooms/*', 3),
-- 座位管理相关权限
('新增座位', 'seat:add', 'button', 2, 'POST', '/api/seats', 1),
('编辑座位', 'seat:edit', 'button', 2, 'PUT', '/api/seats/*', 2),
('删除座位', 'seat:delete', 'button', 2, 'DELETE', '/api/seats/*', 3),
-- 预约管理相关权限
('查看预约', 'reservation:view', 'button', 2, 'GET', '/api/reservations', 1),
('编辑预约', 'reservation:edit', 'button', 2, 'PUT', '/api/reservations/*', 2),
('取消预约', 'reservation:cancel', 'button', 2, 'POST', '/api/reservations/*/cancel', 3),
-- 公告管理相关权限
('新增公告', 'announcement:add', 'button', 4, 'POST', '/api/announcements', 1),
('编辑公告', 'announcement:edit', 'button', 4, 'PUT', '/api/announcements/*', 2),
('删除公告', 'announcement:delete', 'button', 4, 'DELETE', '/api/announcements/*', 3),
-- 违约管理相关权限
('处理违约', 'violation:handle', 'button', 5, 'PUT', '/api/violations/*', 1),
('删除违约记录', 'violation:delete', 'button', 5, 'DELETE', '/api/violations/*', 2),
-- 积分商城管理相关权限
('编辑积分商城配置', 'points-mall:edit', 'button', 6, 'PUT', '/api/points-exchange-configs/*', 1),
('启用/禁用兑换项', 'points-mall:toggle', 'button', 6, 'PUT', '/api/points-exchange-configs/*/toggle', 2),
-- 数据统计相关权限
('导出统计报表', 'statistics:export', 'button', 3, 'GET', '/api/statistics/export', 1),
-- 账号管理相关权限
('新增管理员', 'admin:add', 'button', 7, 'POST', '/api/admins', 1),
('编辑管理员', 'admin:edit', 'button', 7, 'PUT', '/api/admins/*', 2),
('删除管理员', 'admin:delete', 'button', 7, 'DELETE', '/api/admins/*', 3),
('重置密码', 'admin:reset-password', 'button', 7, 'PUT', '/api/admins/*/reset-password', 4),
('禁用/启用管理员', 'admin:toggle-status', 'button', 7, 'PUT', '/api/admins/*/toggle-status', 5);

-- 7. 初始化角色权限关联
-- 超级管理员拥有所有权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `sys_permission`;

-- 普通管理员权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
-- 菜单权限
(2, 1), -- 自习室管理
(2, 2), -- 座位管理
(2, 3), -- 数据统计
(2, 4), -- 公告管理
(2, 5), -- 违约管理
(2, 6), -- 积分商城管理
-- 自习室管理操作权限
(2, 8), -- 新增自习室
(2, 9), -- 编辑自习室
(2, 10), -- 删除自习室
-- 座位管理操作权限
(2, 11), -- 新增座位
(2, 12), -- 编辑座位
(2, 13), -- 删除座位
-- 预约管理操作权限
(2, 14), -- 查看预约
(2, 15), -- 编辑预约
(2, 16), -- 取消预约
-- 公告管理操作权限
(2, 17), -- 新增公告
(2, 18), -- 编辑公告
(2, 19), -- 删除公告
-- 违约管理操作权限
(2, 20), -- 处理违约
(2, 21), -- 删除违约记录
-- 积分商城管理操作权限
(2, 22), -- 编辑积分商城配置
(2, 23); -- 启用/禁用兑换项

-- 数据管理员权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
-- 菜单权限
(3, 3), -- 数据统计
-- 数据统计操作权限
(3, 24); -- 导出统计报表

-- 8. 为现有管理员分配角色
-- 假设现有管理员ID为1的是超级管理员
-- 如果admin表中已有数据，需要根据实际情况调整
-- 这里先创建一个默认的超级管理员（如果不存在的话）
-- 注意：这里使用存储过程来安全处理
DELIMITER //
DROP PROCEDURE IF EXISTS init_default_admin//
CREATE PROCEDURE init_default_admin()
BEGIN
    -- 检查admin表是否存在默认管理员
    DECLARE admin_count INT;
    SELECT COUNT(*) INTO admin_count FROM `admin` WHERE `username` = 'admin';
    
    IF admin_count = 0 THEN
        -- 创建默认超级管理员
        INSERT INTO `admin` (`username`, `password`, `name`, `role`, `status`, `create_time`) 
        VALUES ('admin', 'admin123', '超级管理员', 'SUPER_ADMIN', 1, NOW());
        
        -- 获取新创建的管理员ID
        SET @admin_id = LAST_INSERT_ID();
        
        -- 为管理员分配超级管理员角色
        INSERT INTO `sys_admin_role` (`admin_id`, `role_id`) VALUES (@admin_id, 1);
    ELSE
        -- 更新现有管理员的角色
        UPDATE `admin` SET `role` = 'SUPER_ADMIN' WHERE `username` = 'admin';
        
        -- 为现有管理员分配超级管理员角色
        INSERT INTO `sys_admin_role` (`admin_id`, `role_id`)
        SELECT `id`, 1 FROM `admin` WHERE `username` = 'admin'
        ON DUPLICATE KEY UPDATE `role_id` = 1;
    END IF;
END//
DELIMITER ;
CALL init_default_admin();
DROP PROCEDURE IF EXISTS init_default_admin;
