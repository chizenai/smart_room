package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("recommend_log")
public class RecommendLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;

    private String recommendType;

    private String algorithmType;

    private String recommendItems;

    private Long selectedItemId;

    private Double recommendScore;

    private String recommendReason;

    private Integer isClicked;

    private Integer isBooked;

    private LocalDateTime clickTime;

    private LocalDateTime bookingTime;

    private LocalDate recommendDate;

    private Integer recommendHour;

    private String contextInfo;

    private LocalDateTime createTime;
}
