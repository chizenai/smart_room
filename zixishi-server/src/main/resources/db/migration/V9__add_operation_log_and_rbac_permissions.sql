-- =============================================
-- 添加操作日志表和RBAC权限管理相关权限
-- =============================================

-- 1. 创建操作日志表
CREATE TABLE IF NOT EXISTS `operation_log` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `admin_id` BIGINT(20) DEFAULT NULL COMMENT '管理员ID',
    `admin_username` VARCHAR(50) DEFAULT NULL COMMENT '管理员用户名',
    `admin_name` VARCHAR(50) DEFAULT NULL COMMENT '管理员姓名',
    `operation_type` VARCHAR(50) DEFAULT NULL COMMENT '操作类型：新增、修改、删除、查询等',
    `operation_module` VARCHAR(100) DEFAULT NULL COMMENT '操作模块',
    `operation_description` VARCHAR(255) DEFAULT NULL COMMENT '操作描述',
    `request_method` VARCHAR(20) DEFAULT NULL COMMENT '请求方法',
    `request_url` VARCHAR(255) DEFAULT NULL COMMENT '请求URL',
    `request_params` TEXT DEFAULT NULL COMMENT '请求参数',
    `status` TINYINT(1) DEFAULT 1 COMMENT '操作状态：1-成功，0-失败',
    `error_message` VARCHAR(500) DEFAULT NULL COMMENT '错误信息',
    `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `user_agent` VARCHAR(500) DEFAULT NULL COMMENT '用户代理',
    `execute_time` BIGINT(20) DEFAULT NULL COMMENT '执行时间（毫秒）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_admin_id` (`admin_id`),
    INDEX `idx_operation_module` (`operation_module`),
    INDEX `idx_operation_type` (`operation_type`),
    INDEX `idx_status` (`status`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 2. 添加RBAC权限管理相关权限
-- 菜单权限
INSERT INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `path`, `component`, `icon`, `sort_order`) VALUES
('角色管理', 'role:view', 'menu', 0, '/admin/role-management', 'RoleManagement', 'UserFilled', 8),
('权限分配', 'permission:view', 'menu', 0, '/admin/permission-assignment', 'PermissionAssignment', 'Key', 9),
('操作日志', 'operation-log:view', 'menu', 0, '/admin/operation-logs', 'OperationLogs', 'Document', 10);

-- 按钮和API权限
INSERT INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`) VALUES
-- 角色管理相关权限
('新增角色', 'role:add', 'button', 25, 'POST', '/api/roles', 1),
('编辑角色', 'role:edit', 'button', 25, 'PUT', '/api/roles/*', 2),
('删除角色', 'role:delete', 'button', 25, 'DELETE', '/api/roles/*', 3),
-- 权限分配相关权限
('查看权限树', 'permission:view', 'button', 26, 'GET', '/api/roles/permissions/tree', 1),
('查看角色权限', 'role:permission-view', 'button', 26, 'GET', '/api/roles/*/permissions', 2),
('分配角色权限', 'role:permission-edit', 'button', 26, 'PUT', '/api/roles/*/permissions', 3);

-- 3. 为超级管理员分配新权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `sys_permission` WHERE `permission_code` IN (
    'role:view',
    'permission:view',
    'operation-log:view',
    'role:add',
    'role:edit',
    'role:delete',
    'role:permission-view',
    'role:permission-edit'
);

-- 4. 为普通管理员分配角色查看和权限查看权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(2, 25), -- 角色管理菜单
(2, 26); -- 权限分配菜单
