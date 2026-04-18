package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("daily_checkin")
public class DailyCheckin {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;
    private LocalDate checkinDate;
    private LocalDateTime checkinTime;
    private Integer pointsEarned;
    private Integer streakDays;
    private LocalDateTime createTime;
}
