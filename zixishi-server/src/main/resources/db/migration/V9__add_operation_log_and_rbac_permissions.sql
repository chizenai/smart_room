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

-- 2. 添加RBAC权限管理相关权限（使用INSERT IGNORE避免重复）
-- 菜单权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `path`, `component`, `icon`, `sort_order`) VALUES
('角色管理', 'role:view', 'menu', 0, '/admin/role-management', 'RoleManagement', 'UserFilled', 8),
('权限分配', 'permission:view', 'menu', 0, '/admin/role-management', 'RoleManagement', 'Key', 9),
('操作日志', 'operation-log:view', 'menu', 0, '/admin/operation-logs', 'OperationLogs', 'Document', 10);

-- 按钮和API权限
-- 首先获取角色管理菜单的ID（parent_id）
-- 注意：这里使用变量来获取parent_id，因为实际的ID可能不同

-- 角色管理相关权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '新增角色', 'role:add', 'button', p.id, 'POST', '/api/roles', 1
FROM `sys_permission` p WHERE p.permission_code = 'role:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '编辑角色', 'role:edit', 'button', p.id, 'PUT', '/api/roles/*', 2
FROM `sys_permission` p WHERE p.permission_code = 'role:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '删除角色', 'role:delete', 'button', p.id, 'DELETE', '/api/roles/*', 3
FROM `sys_permission` p WHERE p.permission_code = 'role:view';

-- 权限分配相关权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看权限树', 'permission:view', 'button', p.id, 'GET', '/api/roles/permissions/tree', 1
FROM `sys_permission` p WHERE p.permission_code = 'permission:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看角色权限', 'role:permission-view', 'button', p.id, 'GET', '/api/roles/*/permissions', 2
FROM `sys_permission` p WHERE p.permission_code = 'permission:view';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '分配角色权限', 'role:permission-edit', 'button', p.id, 'PUT', '/api/roles/*/permissions', 3
FROM `sys_permission` p WHERE p.permission_code = 'permission:view';

-- 3. 为超级管理员分配新权限（使用INSERT IGNORE）
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, p.id FROM `sys_permission` p 
WHERE p.permission_code IN (
    'role:view',
    'permission:view',
    'operation-log:view',
    'role:add',
    'role:edit',
    'role:delete',
    'role:permission-view',
    'role:permission-edit'
);

-- 4. 为普通管理员分配角色查看和权限查看权限（使用INSERT IGNORE）
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 2, p.id FROM `sys_permission` p 
WHERE p.permission_code IN ('role:view', 'permission:view');
