package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("seat_share")
public class SeatShare {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long reservationId;
    private Long sharerId;
    private Long seatId;
    private String shareType;
    private String shareStatus;
    private LocalDate shareDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Long recipientId;
    private LocalDateTime claimTime;
    private String shareNote;
    private Long exchangeTargetId;
    private Long exchangeRequesterId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
