package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("group_task")
public class GroupTask {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long groupId;
    private Long creatorId;
    private String title;
    private String description;
    private String taskType;
    private String priority;
    private String status;
    private Integer points;
    private Long parentTaskId;
    private LocalDateTime startTime;
    private LocalDateTime deadline;
    private LocalDateTime completeTime;
    private Integer isDeleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
