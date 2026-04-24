package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("achievement_config")
public class AchievementConfig {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String achievementCode;
    private String achievementName;
    private String achievementDescription;
    private String achievementCategory;
    private Integer level;
    private Integer points;
    private String icon;
    private String badgeColor;
    private String conditionType;
    private Integer conditionTarget;
    private String conditionField;
    private Long parentAchievementId;
    private Integer sortOrder;
    private Integer isActive;
    private Integer isSecret;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
