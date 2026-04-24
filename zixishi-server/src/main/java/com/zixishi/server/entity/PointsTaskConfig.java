package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("points_task_config")
public class PointsTaskConfig {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String taskCode;
    private String taskName;
    private String taskDescription;
    private String taskType;
    private String taskCategory;
    private Integer points;
    private Integer targetCount;
    private String resetType;
    private String icon;
    private Integer sortOrder;
    private Integer isActive;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String extraConfig;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
