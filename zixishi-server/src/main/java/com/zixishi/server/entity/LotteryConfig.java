package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("lottery_config")
public class LotteryConfig {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String lotteryCode;
    private String lotteryName;
    private String lotteryDescription;
    private Integer costPoints;
    private Integer dailyLimit;
    private Integer totalLimit;
    private Integer isActive;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String icon;
    private Integer sortOrder;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
