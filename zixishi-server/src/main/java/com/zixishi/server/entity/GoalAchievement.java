package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("goal_achievement")
public class GoalAchievement {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long goalId;

    private Long studentId;

    private LocalDate achievementDate;

    private Integer achievementValue;

    private Integer isAchieved;

    private Integer bonusPointsAwarded;

    private Integer bonusPointsValue;

    private LocalDateTime createTime;
}
