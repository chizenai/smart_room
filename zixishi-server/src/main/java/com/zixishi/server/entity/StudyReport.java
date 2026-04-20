package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("study_report")
public class StudyReport {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;

    private String reportType;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer totalStudyMinutes;

    private Integer totalStudyDays;

    private Double avgDailyMinutes;

    private String peakStudyHours;

    private Double avgEfficiencyScore;

    private Double goalCompletionRate;

    private String recommendations;

    private String strengths;

    private String weaknesses;

    private Integer isViewed;

    private LocalDateTime createTime;
}
