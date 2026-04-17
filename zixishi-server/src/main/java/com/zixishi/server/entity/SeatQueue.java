package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("seat_queue")
public class SeatQueue {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long studentId;
    private Long seatId;
    private Long roomId;
    private LocalDate queueDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer status; // 0-排队中，1-已通知，2-已预约，3-已过期
    private Integer queuePosition;
    private LocalDateTime createTime;
    private LocalDateTime notifyTime;
}
