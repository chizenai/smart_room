package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("study_group")
public class StudyGroup {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String groupName;
    private String groupDescription;
    private String groupAvatar;
    private Long creatorId;
    private Integer maxMembers;
    private Integer currentMembers;
    private Integer isPublic;
    private Integer joinApprovalRequired;
    private String groupTags;
    private Long totalStudyMinutes;
    private Integer totalPosts;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
