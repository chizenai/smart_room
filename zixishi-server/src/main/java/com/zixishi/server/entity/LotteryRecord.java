package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("lottery_record")
public class LotteryRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;
    private Long lotteryId;
    private String lotteryCode;
    private Long prizeId;
    private String prizeName;
    private String prizeType;
    private Integer prizeValue;
    private Integer costPoints;
    private Integer isClaimed;
    private LocalDateTime claimTime;
    private LocalDateTime lotteryTime;
    private LocalDateTime createTime;
}
