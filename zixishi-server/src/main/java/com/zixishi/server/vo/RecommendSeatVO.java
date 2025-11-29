package com.zixishi.server.vo;

import com.zixishi.server.entity.Seat;
import lombok.Data;

@Data
public class RecommendSeatVO {

    // 座位信息
    private Seat seat;

    // 推荐分数
    private Double score;

    // 推荐理由
    private String reason;

    // 可用状态
    private Boolean available;

    // 冲突的预约ID（如果不可用）
    private Long conflictReservationId;
}