package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("seat_usage_statistics")
public class SeatUsageStatistics {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long seatId;

    private Long roomId;

    private LocalDate statisticDate;

    private Integer statisticHour;

    private Integer dayOfWeek;

    private Integer isWeekend;

    private Integer isHoliday;

    private String weatherCondition;

    private Integer reservationCount;

    private Integer actualUseCount;

    private Double checkinRate;

    private Integer averageStayMinutes;

    private Integer cancelCount;

    private Integer noShowCount;

    private Double usageScore;

    private LocalDateTime createTime;
}
