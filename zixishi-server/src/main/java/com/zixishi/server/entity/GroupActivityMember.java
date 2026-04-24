package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("group_activity_member")
public class GroupActivityMember {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long activityId;
    private Long studentId;
    private String status;
    private LocalDateTime registerTime;
    private LocalDateTime checkinTime;
    private Integer isAwarded;
    private Integer pointsAwarded;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
