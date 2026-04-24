package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_achievement")
public class UserAchievement {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;
    private Long achievementId;
    private String achievementCode;
    private Integer currentProgress;
    private Integer targetProgress;
    private Integer isUnlocked;
    private LocalDateTime unlockTime;
    private Integer isClaimed;
    private LocalDateTime claimTime;
    private Integer pointsEarned;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
