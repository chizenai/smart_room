package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("group_activity")
public class GroupActivity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long groupId;
    private Long creatorId;
    private String title;
    private String description;
    private String activityType;
    private String location;
    private String locationType;
    private Integer maxParticipants;
    private Integer currentParticipants;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime reminderTime;
    private Integer isReminderSent;
    private String status;
    private Integer isPublic;
    private Integer points;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
