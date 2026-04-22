package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("seat_exchange_request")
public class SeatExchangeRequest {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long requesterId;
    private Long requesterReservationId;
    private Long requesterSeatId;
    private Long targetId;
    private Long targetReservationId;
    private Long targetSeatId;
    private LocalDate exchangeDate;
    private String requestMessage;
    private String status;
    private LocalDateTime handlerTime;
    private String handlerRemark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
