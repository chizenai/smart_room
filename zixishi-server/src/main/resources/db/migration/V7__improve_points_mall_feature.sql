-- =============================================
-- 积分商城功能增强
-- 包含：兑换配置管理、专属座位标识、预约券使用等
-- =============================================

-- 1. 创建积分兑换配置表（用于开关控制）
CREATE TABLE IF NOT EXISTS `points_exchange_config` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '配置ID',
    `exchange_type` VARCHAR(50) NOT NULL COMMENT '兑换类型',
    `exchange_name` VARCHAR(100) NOT NULL COMMENT '兑换名称',
    `points` INT(11) NOT NULL COMMENT '所需积分',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '描述',
    `enabled` TINYINT(1) DEFAULT 1 COMMENT '是否启用：1-启用，0-禁用',
    `sort_order` INT(11) DEFAULT 0 COMMENT '排序顺序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE INDEX `uk_exchange_type` (`exchange_type`),
    INDEX `idx_enabled` (`enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分兑换配置表';

-- 2. 初始化积分兑换配置数据
INSERT INTO `points_exchange_config` (`exchange_type`, `exchange_name`, `points`, `description`, `enabled`, `sort_order`) VALUES
('extend_reservation', '延长预约时长', 50, '单次最多延长6小时', 1, 1),
('small_gift', '小礼品', 100, '精美小礼品一份', 1, 2),
('special_seat_mark', '专属座位标识', 200, '显示特殊图标', 1, 3),
('remove_violation', '免除一次违约记录', 500, '消除一条违约记录', 1, 4);

-- 3. 为学生表添加专属座位标识图标字段
ALTER TABLE `student` ADD COLUMN `special_seat_icon` VARCHAR(255) DEFAULT NULL COMMENT '专属座位标识图标URL' AFTER `study_points`;
ALTER TABLE `student` ADD COLUMN `has_special_seat_mark` TINYINT(1) DEFAULT 0 COMMENT '是否有专属座位标识：1-是，0-否' AFTER `special_seat_icon`;
ALTER TABLE `student` ADD COLUMN `extend_reservation_hours` INT(11) DEFAULT 0 COMMENT '可延长预约时长（小时）' AFTER `has_special_seat_mark`;

-- 4. 为积分兑换记录表添加使用状态相关字段
ALTER TABLE `points_exchange_record` ADD COLUMN `used_time` DATETIME DEFAULT NULL COMMENT '使用时间' AFTER `expire_time`;
ALTER TABLE `points_exchange_record` ADD COLUMN `used_by` BIGINT(20) DEFAULT NULL COMMENT '使用人ID（管理员操作时）' AFTER `used_time`;
ALTER TABLE `points_exchange_record` ADD COLUMN `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注' AFTER `used_by`;

-- 5. 创建学生可用兑换项视图（用于快速查询学生可用的兑换物品）
-- 注意：这里使用常规表而不是视图，因为需要跟踪使用情况
-- 实际逻辑通过代码实现

-- 6. 添加索引优化查询
ALTER TABLE `points_exchange_record` ADD INDEX `idx_status` (`status`);
ALTER TABLE `points_exchange_record` ADD INDEX `idx_student_type_status` (`student_id`, `exchange_type`, `status`);
