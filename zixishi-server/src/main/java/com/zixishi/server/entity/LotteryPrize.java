package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("lottery_prize")
public class LotteryPrize {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long lotteryId;
    private String prizeName;
    private String prizeType;
    private Integer prizeValue;
    private String prizeIcon;
    private Double probability;
    private Integer totalStock;
    private Integer remainingStock;
    private Integer dailyStock;
    private Integer sortOrder;
    private Integer isActive;
    private String extraConfig;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
