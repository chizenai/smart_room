package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("seat_allocation_strategy")
public class SeatAllocationStrategy {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String strategyName;

    private String strategyType;

    private Integer priority;

    private Integer isActive;

    private Long roomId;

    private String applicableDays;

    private String applicableTimeSlots;

    private Integer demandThresholdLow;

    private Integer demandThresholdMedium;

    private Integer demandThresholdHigh;

    private String lowDemandAction;

    private String mediumDemandAction;

    private String highDemandAction;

    private Integer reservationLimitPerUser;

    private Integer advanceBookingDays;

    private Integer autoReleaseMinutes;

    private String strategyRules;

    private Double effectivenessScore;

    private Integer usageCount;

    private String description;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
