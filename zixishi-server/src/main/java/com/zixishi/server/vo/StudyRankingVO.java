package com.zixishi.server.vo;

import lombok.Data;

@Data
public class StudyRankingVO {

    private Long studentId;
    private String studentName;
    private String avatarUrl;
    private Integer totalMinutes;
    private Integer totalDays;
    private Integer rank;
}
