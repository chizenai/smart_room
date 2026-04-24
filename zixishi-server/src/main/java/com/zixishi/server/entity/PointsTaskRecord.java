package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("points_task_record")
public class PointsTaskRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;
    private Long taskId;
    private String taskCode;
    private String taskType;
    private Integer currentCount;
    private Integer targetCount;
    private Integer isCompleted;
    private LocalDateTime completeTime;
    private Integer isClaimed;
    private LocalDateTime claimTime;
    private Integer pointsEarned;
    private LocalDate periodDate;
    private String extraData;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
