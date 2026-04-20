package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("study_goal")
public class StudyGoal {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;

    private String goalType;

    private Integer targetValue;

    private Integer currentValue;

    private String unit;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer status;

    private Integer isActive;

    private String description;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
