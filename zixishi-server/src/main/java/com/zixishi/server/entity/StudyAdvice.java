package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("study_advice")
public class StudyAdvice {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;

    private String adviceType;

    private Integer priority;

    private String title;

    private String content;

    private String actionItems;

    private String expectedBenefit;

    private String evidenceData;

    private Integer isRead;

    private Integer isImplemented;

    private LocalDateTime readTime;

    private LocalDateTime implementTime;

    private Integer effectRating;

    private String effectFeedback;

    private LocalDateTime generateTime;

    private LocalDateTime validUntil;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
