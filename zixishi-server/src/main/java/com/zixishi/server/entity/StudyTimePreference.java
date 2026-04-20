package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("study_time_preference")
public class StudyTimePreference {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;

    private Integer hourOfDay;

    private Integer studyCount;

    private Integer totalMinutes;

    private Double avgEfficiencyScore;

    private LocalDate lastUpdateDate;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
