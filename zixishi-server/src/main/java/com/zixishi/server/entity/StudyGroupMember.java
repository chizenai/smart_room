package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("study_group_member")
public class StudyGroupMember {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long groupId;
    private Long studentId;
    private String role;
    private LocalDateTime joinTime;
    private Long totalStudyMinutes;
    private Integer totalPosts;
    private Integer isActive;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
