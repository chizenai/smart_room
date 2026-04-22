package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("study_post")
public class StudyPost {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;
    private String content;
    private String contentType;
    private String visibility;
    private String images;
    private Integer studyMinutes;
    private String studyContent;
    private Long seatId;
    private Long roomId;
    private Long groupId;
    private Integer likeCount;
    private Integer commentCount;
    private Integer shareCount;
    private Integer isVisible;
    private Integer isTop;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
