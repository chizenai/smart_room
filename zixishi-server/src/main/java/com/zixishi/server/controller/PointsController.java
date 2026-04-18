package com.zixishi.server.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zixishi.server.common.R;
import com.zixishi.server.entity.PointsTransaction;
import com.zixishi.server.service.PointsTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/points")
@RequiredArgsConstructor
public class PointsController {

    private final PointsTransactionService pointsTransactionService;

    @GetMapping("/summary")
    public R<Map<String, Object>> getPointsSummary(@RequestParam Long studentId) {
        try {
            Map<String, Object> summary = pointsTransactionService.getPointsSummary(studentId);
            return R.ok(summary);
        } catch (Exception e) {
            return R.error("获取积分概览失败：" + e.getMessage());
        }
    }

    @GetMapping("/transactions")
    public R<Page<PointsTransaction>> getTransactions(
            @RequestParam Long studentId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Page<PointsTransaction> page = pointsTransactionService.getTransactionPage(studentId, pageNum, pageSize);
            return R.ok(page);
        } catch (Exception e) {
            return R.error("获取积分明细失败：" + e.getMessage());
        }
    }

    @GetMapping("/ranking")
    public R<List<Map<String, Object>>> getPointsRanking(
            @RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<Map<String, Object>> ranking = pointsTransactionService.getPointsRanking(limit);
            return R.ok(ranking);
        } catch (Exception e) {
            return R.error("获取积分排行榜失败：" + e.getMessage());
        }
    }
}
