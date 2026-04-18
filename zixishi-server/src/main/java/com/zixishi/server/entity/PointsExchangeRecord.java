package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("points_exchange_record")
public class PointsExchangeRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;

    private String exchangeType;

    private Integer pointsCost;

    private String exchangeName;

    private String exchangeValue;

    private Integer status;

    private LocalDateTime expireTime;

    private LocalDateTime usedTime;

    private Long usedBy;

    private String remark;

    private LocalDateTime createTime;
}
