package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("reservation_reminder")
public class ReservationReminder {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long reservationId;
    private Long studentId;
    private String reminderType;
    private LocalDateTime reminderTime;
    private Integer isSent;
    private LocalDateTime sendTime;
    private LocalDateTime createTime;
}
