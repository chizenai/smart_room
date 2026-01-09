package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.entity.SeatReview;
import com.zixishi.server.service.SeatReviewService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/review")
public class SeatReviewController {

    @Resource
    private SeatReviewService seatReviewService;

    // 提交评价
    @PostMapping
    public R<Boolean> addReview(@RequestBody SeatReview review) {
        // 检查是否已评价
        SeatReview existing = seatReviewService.lambdaQuery()
                .eq(SeatReview::getReservationId, review.getReservationId())
                .one();
        if (existing != null) {
            return R.error("该预约已评价");
        }
        review.setCreateTime(LocalDateTime.now());
        boolean success = seatReviewService.save(review);
        return R.ok(success);
    }

    // 获取座位的评价列表
    @GetMapping("/seat/{seatId}")
    public R<List<SeatReview>> getReviewsBySeatId(@PathVariable Long seatId) {
        List<SeatReview> list = seatReviewService.lambdaQuery()
                .eq(SeatReview::getSeatId, seatId)
                .orderByDesc(SeatReview::getCreateTime)
                .list();
        return R.ok(list);
    }

    // 获取座位的平均评分
    @GetMapping("/seat/{seatId}/stats")
    public R<Map<String, Object>> getSeatReviewStats(@PathVariable Long seatId) {
        List<SeatReview> reviews = seatReviewService.lambdaQuery()
                .eq(SeatReview::getSeatId, seatId)
                .list();
        
        if (reviews.isEmpty()) {
            return R.ok(Map.of(
                "avgQuiet", 0, "avgComfort", 0, "avgLight", 0, "avgOverall", 0, "count", 0
            ));
        }
        
        double avgQuiet = reviews.stream().mapToInt(SeatReview::getQuietScore).average().orElse(0);
        double avgComfort = reviews.stream().mapToInt(SeatReview::getComfortScore).average().orElse(0);
        double avgLight = reviews.stream().mapToInt(SeatReview::getLightScore).average().orElse(0);
        double avgOverall = reviews.stream().mapToInt(SeatReview::getOverallScore).average().orElse(0);
        
        return R.ok(Map.of(
            "avgQuiet", Math.round(avgQuiet * 10) / 10.0,
            "avgComfort", Math.round(avgComfort * 10) / 10.0,
            "avgLight", Math.round(avgLight * 10) / 10.0,
            "avgOverall", Math.round(avgOverall * 10) / 10.0,
            "count", reviews.size()
        ));
    }

    // 检查预约是否已评价
    @GetMapping("/check/{reservationId}")
    public R<Boolean> checkReviewed(@PathVariable Long reservationId) {
        long count = seatReviewService.lambdaQuery()
                .eq(SeatReview::getReservationId, reservationId)
                .count();
        return R.ok(count > 0);
    }
}
