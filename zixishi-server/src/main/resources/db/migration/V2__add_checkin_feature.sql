-- 预约状态说明：
-- 0: PENDING (待签到/已预约)
-- 1: CHECKED_IN (已签到/使用中)
-- 2: FINISHED (已结束/签退)
-- 3: CANCELLED (用户取消)
-- 4: VIOLATION (违约/超时未签到)

-- 座位状态说明：
-- 0: AVAILABLE (可用)
-- 1: RESERVED (已预约)
-- 2: IN_USE (使用中)
-- 3: MAINTENANCE (维护中)
-- 4: UNAVAILABLE (不可用)

-- 如果 reservation 表的 status 字段需要添加注释
ALTER TABLE `reservation`
MODIFY COLUMN `status` INT(11) DEFAULT 0 COMMENT '预约状态：0-待签到，1-已签到，2-已结束，3-已取消，4-违约';

-- 如果 seat 表的 status 字段需要添加注释
ALTER TABLE `seat`
MODIFY COLUMN `status` INT(11) DEFAULT 0 COMMENT '座位状态：0-可用，1-已预约，2-使用中，3-维护中，4-不可用';

-- 确保 checkin_time 字段存在（如果不存在则添加）
-- ALTER TABLE `reservation`
-- ADD COLUMN `checkin_time` DATETIME NULL COMMENT '签到时间' AFTER `status`;

-- 确保 checkout_time 字段存在（如果不存在则添加）
-- ALTER TABLE `reservation`
-- ADD COLUMN `checkout_time` DATETIME NULL COMMENT '签退时间' AFTER `checkin_time`;

-- 确保 cancel_time 字段存在（如果不存在则添加）
-- ALTER TABLE `reservation`
-- ADD COLUMN `cancel_time` DATETIME NULL COMMENT '取消时间' AFTER `checkout_time`;

-- 确保 violation_id 字段存在（如果不存在则添加）
-- ALTER TABLE `reservation`
-- ADD COLUMN `violation_id` BIGINT(20) NULL COMMENT '违约记录ID' AFTER `cancel_time`;

-- 添加信用分字段到学生表
ALTER TABLE `student`
ADD COLUMN `credit_score` INT(11) DEFAULT 100 COMMENT '信用分，默认100分，低于60分将限制预约权限' AFTER `ban_end_time`;

-- 为定时任务查询创建索引，提高性能
CREATE INDEX idx_reservation_status_date ON `reservation`(`status`, `reserve_date`, `start_time`);

-- 为信用分查询创建索引
CREATE INDEX idx_student_credit_score ON `student`(`credit_score`);

-- 更新现有学生的信用分为默认值（如果字段是新增的）
UPDATE `student` SET `credit_score` = 100 WHERE `credit_score` IS NULL;
