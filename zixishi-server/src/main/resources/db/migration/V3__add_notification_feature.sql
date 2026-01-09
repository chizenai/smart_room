-- 消息通知表
CREATE TABLE IF NOT EXISTS `notification` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `student_id` BIGINT(20) NOT NULL COMMENT '接收学生ID',
  `title` VARCHAR(100) NOT NULL COMMENT '消息标题',
  `content` TEXT NOT NULL COMMENT '消息内容',
  `type` INT(11) DEFAULT 0 COMMENT '消息类型：0-系统通知，1-座位通知，2-预约通知',
  `related_id` BIGINT(20) NULL COMMENT '关联ID（如座位ID、预约ID）',
  `is_read` INT(11) DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `read_time` DATETIME NULL COMMENT '阅读时间',
  PRIMARY KEY (`id`),
  INDEX `idx_notification_student` (`student_id`),
  INDEX `idx_notification_read` (`student_id`, `is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知表';
