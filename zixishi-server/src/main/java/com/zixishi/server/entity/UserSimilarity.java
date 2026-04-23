package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_similarity")
public class UserSimilarity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId1;

    private Long userId2;

    private Double similarityScore;

    private String similarityType;

    private Integer commonSeatCount;

    private Integer commonTimeCount;

    private LocalDateTime lastCalculateTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
