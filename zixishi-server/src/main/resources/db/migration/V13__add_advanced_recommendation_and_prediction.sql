-- =============================================
-- 添加高级推荐算法和座位需求预测功能
-- 包括：协同过滤、内容推荐混合、学习行为分析增强、座位需求预测
-- =============================================

-- 1. 用户相似度表（用于协同过滤推荐）
CREATE TABLE IF NOT EXISTS `user_similarity` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id1` BIGINT(20) NOT NULL COMMENT '用户1ID',
    `user_id2` BIGINT(20) NOT NULL COMMENT '用户2ID',
    `similarity_score` DECIMAL(10,8) NOT NULL DEFAULT 0 COMMENT '相似度评分（0-1）',
    `similarity_type` VARCHAR(50) NOT NULL DEFAULT 'COLLABORATIVE' COMMENT '相似度类型：COLLABORATIVE(协同过滤), CONTENT(内容相似), HYBRID(混合)',
    `common_seat_count` INT(11) DEFAULT 0 COMMENT '共同预约过的座位数量',
    `common_time_count` INT(11) DEFAULT 0 COMMENT '共同学习时段数量',
    `last_calculate_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '最后计算时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_pair` (`user_id1`, `user_id2`),
    INDEX `idx_user_id1` (`user_id1`),
    INDEX `idx_user_id2` (`user_id2`),
    INDEX `idx_similarity_score` (`similarity_score`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户相似度表';

-- 2. 座位特征表（用于内容推荐）
CREATE TABLE IF NOT EXISTS `seat_feature` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '特征ID',
    `seat_id` BIGINT(20) NOT NULL COMMENT '座位ID',
    `feature_name` VARCHAR(100) NOT NULL COMMENT '特征名称',
    `feature_value` VARCHAR(500) DEFAULT NULL COMMENT '特征值',
    `feature_type` VARCHAR(50) NOT NULL COMMENT '特征类型：CATEGORICAL(分类), NUMERICAL(数值), BOOLEAN(布尔)',
    `weight` DECIMAL(5,2) DEFAULT 1.0 COMMENT '特征权重',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_seat_id` (`seat_id`),
    INDEX `idx_feature_name` (`feature_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='座位特征表';

-- 3. 推荐记录表（用于跟踪推荐效果和优化算法）
CREATE TABLE IF NOT EXISTS `recommend_log` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
    `recommend_type` VARCHAR(50) NOT NULL COMMENT '推荐类型：SEAT(座位), STUDY_GROUP(学习小组), CONTENT(学习内容)',
    `algorithm_type` VARCHAR(50) NOT NULL COMMENT '算法类型：COLLABORATIVE(协同过滤), CONTENT(内容推荐), HYBRID(混合推荐), RULE_BASED(规则推荐)',
    `recommend_items` TEXT COMMENT '推荐的项目列表（JSON格式）',
    `selected_item_id` BIGINT(20) DEFAULT NULL COMMENT '用户选择的项目ID',
    `recommend_score` DECIMAL(10,2) DEFAULT 0 COMMENT '推荐评分',
    `recommend_reason` TEXT COMMENT '推荐理由',
    `is_clicked` TINYINT(1) DEFAULT 0 COMMENT '是否点击',
    `is_booked` TINYINT(1) DEFAULT 0 COMMENT '是否预约（座位推荐时）',
    `click_time` DATETIME DEFAULT NULL COMMENT '点击时间',
    `booking_time` DATETIME DEFAULT NULL COMMENT '预约时间',
    `recommend_date` DATE NOT NULL COMMENT '推荐日期',
    `recommend_hour` INT(2) NOT NULL COMMENT '推荐小时',
    `context_info` TEXT COMMENT '上下文信息（JSON格式，如天气、节假日等）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_recommend_type` (`recommend_type`),
    INDEX `idx_recommend_date` (`recommend_date`),
    INDEX `idx_is_booked` (`is_booked`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推荐记录表';

-- 4. 学习模式分析表（用于学习行为分析增强）
CREATE TABLE IF NOT EXISTS `study_pattern` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
    `pattern_type` VARCHAR(50) NOT NULL COMMENT '模式类型：DAILY(每日), WEEKLY(每周), MONTHLY(每月)',
    `pattern_data` TEXT NOT NULL COMMENT '模式数据（JSON格式）',
    `avg_study_minutes` INT(11) DEFAULT 0 COMMENT '平均学习分钟数',
    `avg_efficiency_score` DECIMAL(5,2) DEFAULT 0 COMMENT '平均效率评分',
    `most_active_day` VARCHAR(20) DEFAULT NULL COMMENT '最活跃的星期几',
    `most_active_hour` INT(2) DEFAULT NULL COMMENT '最活跃的小时',
    `study_streak_days` INT(11) DEFAULT 0 COMMENT '连续学习天数',
    `break_streak_days` INT(11) DEFAULT 0 COMMENT '连续休息天数',
    `pattern_start_date` DATE NOT NULL COMMENT '模式开始日期',
    `pattern_end_date` DATE NOT NULL COMMENT '模式结束日期',
    `insights` TEXT COMMENT '洞察分析',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_pattern_type` (`pattern_type`),
    INDEX `idx_date_range` (`pattern_start_date`, `pattern_end_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习模式分析表';

-- 5. 学习高峰低谷分析表（用于识别学习效率高峰期和低谷期）
CREATE TABLE IF NOT EXISTS `study_peak_analysis` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
    `analysis_period` VARCHAR(50) NOT NULL COMMENT '分析周期：DAILY(每日), WEEKLY(每周), MONTHLY(每月)',
    `peak_hours` TEXT COMMENT '高峰时段（JSON格式数组）',
    `peak_count` INT(11) DEFAULT 0 COMMENT '高峰时段数量',
    `valley_hours` TEXT COMMENT '低谷时段（JSON格式数组）',
    `valley_count` INT(11) DEFAULT 0 COMMENT '低谷时段数量',
    `avg_peak_efficiency` DECIMAL(5,2) DEFAULT 0 COMMENT '高峰时段平均效率',
    `avg_valley_efficiency` DECIMAL(5,2) DEFAULT 0 COMMENT '低谷时段平均效率',
    `efficiency_variance` DECIMAL(10,2) DEFAULT 0 COMMENT '效率方差（表示稳定性）',
    `analysis_start_date` DATE NOT NULL COMMENT '分析开始日期',
    `analysis_end_date` DATE NOT NULL COMMENT '分析结束日期',
    `recommendations` TEXT COMMENT '基于高峰低谷的学习建议',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_analysis_period` (`analysis_period`),
    INDEX `idx_analysis_date` (`analysis_start_date`, `analysis_end_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习高峰低谷分析表';

-- 6. 个性化学习建议表（用于存储和跟踪学习建议）
CREATE TABLE IF NOT EXISTS `study_advice` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '建议ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
    `advice_type` VARCHAR(50) NOT NULL COMMENT '建议类型：TIME_OPTIMIZATION(时间优化), EFFICIENCY_IMPROVEMENT(效率提升), HABIT_CULTIVATION(习惯培养), GOAL_GUIDANCE(目标引导)',
    `priority` INT(1) DEFAULT 1 COMMENT '优先级：1-低, 2-中, 3-高',
    `title` VARCHAR(200) NOT NULL COMMENT '建议标题',
    `content` TEXT NOT NULL COMMENT '建议内容',
    `action_items` TEXT COMMENT '行动项（JSON格式数组）',
    `expected_benefit` VARCHAR(500) DEFAULT NULL COMMENT '预期收益',
    `evidence_data` TEXT COMMENT '依据数据（JSON格式）',
    `is_read` TINYINT(1) DEFAULT 0 COMMENT '是否已读',
    `is_implemented` TINYINT(1) DEFAULT 0 COMMENT '是否已执行',
    `read_time` DATETIME DEFAULT NULL COMMENT '阅读时间',
    `implement_time` DATETIME DEFAULT NULL COMMENT '执行时间',
    `effect_rating` INT(1) DEFAULT NULL COMMENT '效果评分（1-5）',
    `effect_feedback` TEXT COMMENT '效果反馈',
    `generate_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
    `valid_until` DATETIME DEFAULT NULL COMMENT '有效期至',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_advice_type` (`advice_type`),
    INDEX `idx_is_read` (`is_read`),
    INDEX `idx_generate_time` (`generate_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='个性化学习建议表';

-- 7. 座位使用统计表（用于座位需求预测）
CREATE TABLE IF NOT EXISTS `seat_usage_statistics` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '统计ID',
    `seat_id` BIGINT(20) NOT NULL COMMENT '座位ID',
    `room_id` BIGINT(20) NOT NULL COMMENT '自习室ID',
    `statistic_date` DATE NOT NULL COMMENT '统计日期',
    `statistic_hour` INT(2) NOT NULL COMMENT '统计小时（0-23）',
    `day_of_week` INT(1) NOT NULL COMMENT '星期几（1-7，1=周一）',
    `is_weekend` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否周末',
    `is_holiday` TINYINT(1) DEFAULT 0 COMMENT '是否节假日',
    `weather_condition` VARCHAR(50) DEFAULT NULL COMMENT '天气情况',
    `reservation_count` INT(11) DEFAULT 0 COMMENT '预约次数',
    `actual_use_count` INT(11) DEFAULT 0 COMMENT '实际使用次数（签到后）',
    `checkin_rate` DECIMAL(5,2) DEFAULT 0 COMMENT '签到率',
    `average_stay_minutes` INT(11) DEFAULT 0 COMMENT '平均停留分钟数',
    `cancel_count` INT(11) DEFAULT 0 COMMENT '取消次数',
    `no_show_count` INT(11) DEFAULT 0 COMMENT '未签到次数',
    `usage_score` DECIMAL(5,2) DEFAULT 0 COMMENT '使用率评分',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_seat_hour_date` (`seat_id`, `statistic_date`, `statistic_hour`),
    INDEX `idx_seat_id` (`seat_id`),
    INDEX `idx_room_id` (`room_id`),
    INDEX `idx_statistic_date` (`statistic_date`),
    INDEX `idx_day_of_week` (`day_of_week`),
    INDEX `idx_is_weekend` (`is_weekend`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='座位使用统计表';

-- 8. 座位需求预测表（用于存储预测结果）
CREATE TABLE IF NOT EXISTS `seat_demand_forecast` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '预测ID',
    `forecast_type` VARCHAR(50) NOT NULL COMMENT '预测类型：SEAT(单座位), ROOM(整个自习室), GLOBAL(全局)',
    `target_id` BIGINT(20) NOT NULL COMMENT '目标ID（座位ID或自习室ID）',
    `forecast_date` DATE NOT NULL COMMENT '预测日期',
    `forecast_hour` INT(2) NOT NULL COMMENT '预测小时（0-23）',
    `day_of_week` INT(1) NOT NULL COMMENT '星期几（1-7）',
    `is_weekend` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否周末',
    `is_holiday` TINYINT(1) DEFAULT 0 COMMENT '是否节假日',
    `predicted_demand` DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '预测需求量（0-100）',
    `predicted_usage_rate` DECIMAL(5,2) DEFAULT 0 COMMENT '预测使用率',
    `confidence_score` DECIMAL(5,2) DEFAULT 0 COMMENT '置信度评分',
    `forecast_model` VARCHAR(100) NOT NULL COMMENT '预测模型：TIME_SERIES(时间序列), REGRESSION(回归), MACHINE_LEARNING(机器学习), RULE_BASED(规则)',
    `historical_data_points` INT(11) DEFAULT 0 COMMENT '历史数据点数',
    `trend_direction` VARCHAR(20) DEFAULT NULL COMMENT '趋势方向：INCREASING(上升), DECLINING(下降), STABLE(稳定)',
    `seasonal_pattern` VARCHAR(20) DEFAULT NULL COMMENT '季节性模式：DAILY(每日), WEEKLY(每周), MONTHLY(每月)',
    `external_factors` TEXT COMMENT '外部因素影响（JSON格式：天气、事件等）',
    `generate_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
    `actual_demand` DECIMAL(10,2) DEFAULT NULL COMMENT '实际需求量（用于事后评估）',
    `prediction_error` DECIMAL(10,2) DEFAULT NULL COMMENT '预测误差',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_target_id` (`target_id`),
    INDEX `idx_forecast_type` (`forecast_type`),
    INDEX `idx_forecast_date` (`forecast_date`),
    INDEX `idx_generate_time` (`generate_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='座位需求预测表';

-- 9. 座位分配策略表（用于存储和管理座位分配策略）
CREATE TABLE IF NOT EXISTS `seat_allocation_strategy` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '策略ID',
    `strategy_name` VARCHAR(100) NOT NULL COMMENT '策略名称',
    `strategy_type` VARCHAR(50) NOT NULL COMMENT '策略类型：DEMAND_BASED(基于需求), EFFICIENCY_BASED(基于效率), USER_PREFERENCE(用户偏好), HYBRID(混合)',
    `priority` INT(1) DEFAULT 1 COMMENT '优先级：1-低, 2-中, 3-高',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    `room_id` BIGINT(20) DEFAULT NULL COMMENT '适用的自习室ID（NULL表示全局适用）',
    `applicable_days` VARCHAR(50) DEFAULT NULL COMMENT '适用日期（JSON格式数组，1-7表示周一到周日）',
    `applicable_time_slots` TEXT COMMENT '适用时段（JSON格式数组）',
    `demand_threshold_low` INT(11) DEFAULT 30 COMMENT '低需求阈值（%）',
    `demand_threshold_medium` INT(11) DEFAULT 60 COMMENT '中需求阈值（%）',
    `demand_threshold_high` INT(11) DEFAULT 85 COMMENT '高需求阈值（%）',
    `low_demand_action` VARCHAR(100) DEFAULT 'MAINTAIN_NORMAL' COMMENT '低需求时的动作',
    `medium_demand_action` VARCHAR(100) DEFAULT 'INCREASE_AVAILABILITY' COMMENT '中需求时的动作',
    `high_demand_action` VARCHAR(100) DEFAULT 'DYNAMIC_ALLOCATION' COMMENT '高需求时的动作',
    `reservation_limit_per_user` INT(11) DEFAULT 1 COMMENT '每人限制预约数量',
    `advance_booking_days` INT(11) DEFAULT 7 COMMENT '可提前预订天数',
    `auto_release_minutes` INT(11) DEFAULT 15 COMMENT '自动释放超时分钟数',
    `strategy_rules` TEXT COMMENT '策略规则（JSON格式，存储复杂规则）',
    `effectiveness_score` DECIMAL(5,2) DEFAULT 0 COMMENT '效果评分',
    `usage_count` INT(11) DEFAULT 0 COMMENT '使用次数',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '策略描述',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_strategy_type` (`strategy_type`),
    INDEX `idx_is_active` (`is_active`),
    INDEX `idx_room_id` (`room_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='座位分配策略表';

-- 10. 推荐算法配置表（用于管理推荐算法参数）
CREATE TABLE IF NOT EXISTS `recommendation_config` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '配置ID',
    `config_name` VARCHAR(100) NOT NULL COMMENT '配置名称',
    `config_key` VARCHAR(100) NOT NULL COMMENT '配置键',
    `config_value` TEXT NOT NULL COMMENT '配置值',
    `config_type` VARCHAR(50) NOT NULL COMMENT '配置类型：ALGORITHM(算法), WEIGHT(权重), PARAMETER(参数), THRESHOLD(阈值)',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '配置描述',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`),
    INDEX `idx_config_type` (`config_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推荐算法配置表';

-- 初始化推荐算法配置
INSERT IGNORE INTO `recommendation_config` (`config_name`, `config_key`, `config_value`, `config_type`, `description`) VALUES
('协同过滤权重', 'collaborative.weight', '0.4', 'WEIGHT', '协同过滤在混合推荐中的权重'),
('内容推荐权重', 'content.weight', '0.3', 'WEIGHT', '内容推荐在混合推荐中的权重'),
('规则推荐权重', 'rule.weight', '0.3', 'WEIGHT', '规则推荐在混合推荐中的权重'),
('用户相似度阈值', 'similarity.threshold', '0.5', 'THRESHOLD', '用户相似度最低阈值'),
('推荐数量', 'recommend.count', '5', 'PARAMETER', '每次推荐的座位数量'),
('时间偏好权重', 'time_preference.weight', '0.2', 'WEIGHT', '时间偏好的权重'),
('历史评价权重', 'review.weight', '0.15', 'WEIGHT', '历史评价的权重'),
('同行人员权重', 'companion.weight', '0.1', 'WEIGHT', '同行人员偏好的权重'),
('座位特征权重-插座', 'feature.socket.weight', '0.15', 'WEIGHT', '插座特征的权重'),
('座位特征权重-靠窗', 'feature.window.weight', '0.15', 'WEIGHT', '靠窗特征的权重'),
('座位特征权重-区域', 'feature.area.weight', '0.1', 'WEIGHT', '区域偏好的权重');

-- 添加相关权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `path`, `component`, `icon`, `sort_order`) VALUES
('智能推荐管理', 'recommendation:manage', 'menu', 0, '/admin/recommendation', 'RecommendationManage', 'Magic', 16),
('座位预测管理', 'prediction:manage', 'menu', 0, '/admin/prediction', 'PredictionManage', 'TrendingUp', 17),
('学习分析管理', 'analytics:manage', 'menu', 0, '/admin/analytics', 'AnalyticsManage', 'BarChart', 18);

-- 智能推荐管理相关权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看推荐配置', 'recommendation:view', 'button', p.id, 'GET', '/api/recommendation/*', 1
FROM `sys_permission` p WHERE p.permission_code = 'recommendation:manage';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '更新推荐配置', 'recommendation:edit', 'button', p.id, 'PUT', '/api/recommendation/*', 2
FROM `sys_permission` p WHERE p.permission_code = 'recommendation:manage';

-- 座位预测管理相关权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看预测数据', 'prediction:view', 'button', p.id, 'GET', '/api/prediction/*', 1
FROM `sys_permission` p WHERE p.permission_code = 'prediction:manage';

INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '管理预测策略', 'prediction:edit', 'button', p.id, 'PUT', '/api/prediction/strategy/*', 2
FROM `sys_permission` p WHERE p.permission_code = 'prediction:manage';

-- 学习分析管理相关权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `parent_id`, `api_method`, `api_url`, `sort_order`)
SELECT '查看学习分析', 'analytics:view', 'button', p.id, 'GET', '/api/analytics/*', 1
FROM `sys_permission` p WHERE p.permission_code = 'analytics:manage';

-- 为管理员角色分配新权限（假设管理员角色ID为1）
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, p.id FROM `sys_permission` p 
WHERE p.permission_code IN (
    'recommendation:manage',
    'recommendation:view',
    'recommendation:edit',
    'prediction:manage',
    'prediction:view',
    'prediction:edit',
    'analytics:manage',
    'analytics:view'
);

-- 为学生用户添加高级推荐相关的API权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, p.id FROM `sys_permission` p 
WHERE p.permission_code IN (
    'recommend:view',
    'study-analytics:view',
    'study-analytics:time-preference',
    'study-analytics:efficiency',
    'study-analytics:report'
);
