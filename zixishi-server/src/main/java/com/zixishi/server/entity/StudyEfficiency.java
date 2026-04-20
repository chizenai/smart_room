package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("study_efficiency")
public class StudyEfficiency {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;

    private Long reservationId;

    private LocalDate studyDate;

    private Integer startHour;

    private Integer endHour;

    private Integer plannedMinutes;

    private Integer actualMinutes;

    private Double efficiencyScore;

    private Integer distractionCount;

    private Double focusScore;

    private String notes;

    private LocalDateTime createTime;
}
