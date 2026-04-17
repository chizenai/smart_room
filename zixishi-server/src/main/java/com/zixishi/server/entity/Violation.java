package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("violation")
public class Violation {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;
    private Long reservationId;
    private Integer violationType;
    private String description;
    private LocalDateTime recordTime;
    private Integer punishDays;
    private LocalDateTime punishStartTime;
    private LocalDateTime punishEndTime;
    private LocalDateTime createTime;
}
