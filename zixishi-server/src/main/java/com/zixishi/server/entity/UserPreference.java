package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_preference")
public class UserPreference {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;
    private Integer preferSocket;
    private Integer preferWindow;
    private String preferTimeSlot;
    private String preferRoomIds;
    private String otherPreference;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
