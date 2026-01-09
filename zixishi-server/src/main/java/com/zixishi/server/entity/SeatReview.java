package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("seat_review")
public class SeatReview {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long studentId;
    private Long seatId;
    private Long reservationId;
    private Integer quietScore;
    private Integer comfortScore;
    private Integer lightScore;
    private Integer overallScore;
    private String comment;
    private LocalDateTime createTime;
}
