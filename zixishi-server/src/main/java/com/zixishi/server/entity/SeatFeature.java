package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("seat_feature")
public class SeatFeature {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long seatId;

    private String featureName;

    private String featureValue;

    private String featureType;

    private Double weight;

    private Integer isActive;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
