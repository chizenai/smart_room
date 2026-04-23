package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("study_peak_analysis")
public class StudyPeakAnalysis {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;

    private String analysisPeriod;

    private String peakHours;

    private Integer peakCount;

    private String valleyHours;

    private Integer valleyCount;

    private Double avgPeakEfficiency;

    private Double avgValleyEfficiency;

    private Double efficiencyVariance;

    private LocalDate analysisStartDate;

    private LocalDate analysisEndDate;

    private String recommendations;

    private LocalDateTime createTime;
}
