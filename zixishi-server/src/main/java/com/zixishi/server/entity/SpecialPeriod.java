package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("special_period")
public class SpecialPeriod {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Long roomId;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer needApproval;
    private Integer isActive;
    private LocalDateTime createTime;
}
