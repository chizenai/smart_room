package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("study_pattern")
public class StudyPattern {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;

    private String patternType;

    private String patternData;

    private Integer avgStudyMinutes;

    private Double avgEfficiencyScore;

    private String mostActiveDay;

    private Integer mostActiveHour;

    private Integer studyStreakDays;

    private Integer breakStreakDays;

    private LocalDate patternStartDate;

    private LocalDate patternEndDate;

    private String insights;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
