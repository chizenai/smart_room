package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("violation_record")
public class ViolationRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long studentId;
    private Long reservationId;
    private Integer type; // 1-未签到，2-迟到，3-早退，4-其他
    private String description;
    private Integer deductScore;
    private LocalDateTime createTime;
}
