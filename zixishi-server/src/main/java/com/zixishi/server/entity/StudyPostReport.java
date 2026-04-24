package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("study_post_report")
public class StudyPostReport {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long postId;
    private Long commentId;
    private Long reporterId;
    private String reportType;
    private String reportReason;
    private String evidenceImages;
    private String status;
    private Long handlerId;
    private LocalDateTime handleTime;
    private String handleResult;
    private String handleRemark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
