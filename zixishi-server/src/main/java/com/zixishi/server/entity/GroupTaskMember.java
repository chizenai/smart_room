package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("group_task_member")
public class GroupTaskMember {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long taskId;
    private Long studentId;
    private String status;
    private String submitContent;
    private LocalDateTime submitTime;
    private String feedback;
    private LocalDateTime feedbackTime;
    private Integer score;
    private Integer pointsAwarded;
    private Integer isAwarded;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
