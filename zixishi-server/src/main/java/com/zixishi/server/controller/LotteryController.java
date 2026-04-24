package com.zixishi.server.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zixishi.server.common.R;
import com.zixishi.server.entity.LotteryConfig;
import com.zixishi.server.entity.LotteryPrize;
import com.zixishi.server.entity.LotteryRecord;
import com.zixishi.server.service.LotteryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/points/lottery")
@RequiredArgsConstructor
public class LotteryController {

    private final LotteryService lotteryService;

    @GetMapping("")
    public R<List<LotteryConfig>> getLotteryList() {
        try {
            List<LotteryConfig> lotteries = lotteryService.getLotteryList();
            return R.ok(lotteries);
        } catch (Exception e) {
            return R.error("获取抽奖列表失败：" + e.getMessage());
        }
    }

    @GetMapping("/{lotteryId}")
    public R<LotteryConfig> getLotteryDetail(@PathVariable Long lotteryId) {
        try {
            LotteryConfig lottery = lotteryService.getLotteryDetail(lotteryId);
            return R.ok(lottery);
        } catch (Exception e) {
            return R.error("获取抽奖详情失败：" + e.getMessage());
        }
    }

    @GetMapping("/{lotteryId}/prizes")
    public R<List<LotteryPrize>> getLotteryPrizes(@PathVariable Long lotteryId) {
        try {
            List<LotteryPrize> prizes = lotteryService.getLotteryPrizes(lotteryId);
            return R.ok(prizes);
        } catch (Exception e) {
            return R.error("获取奖品列表失败：" + e.getMessage());
        }
    }

    @PostMapping("/{lotteryId}/draw")
    public R<Map<String, Object>> drawLottery(
            @PathVariable Long lotteryId,
            @RequestParam Long studentId) {
        try {
            Map<String, Object> result = lotteryService.drawLottery(lotteryId, studentId);
            return R.ok(result);
        } catch (Exception e) {
            return R.error("抽奖失败：" + e.getMessage());
        }
    }

    @GetMapping("/records")
    public R<Page<LotteryRecord>> getLotteryRecords(
            @RequestParam Long studentId,
            @RequestParam(required = false) Long lotteryId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        try {
            Page<LotteryRecord> records = lotteryService.getLotteryRecords(studentId, lotteryId, page, size);
            return R.ok(records);
        } catch (Exception e) {
            return R.error("获取抽奖记录失败：" + e.getMessage());
        }
    }

    @GetMapping("/daily-count")
    public R<Map<String, Object>> getDailyDrawCount(
            @RequestParam Long studentId,
            @RequestParam Long lotteryId) {
        try {
            Map<String, Object> count = lotteryService.getDailyDrawCount(studentId, lotteryId);
            return R.ok(count);
        } catch (Exception e) {
            return R.error("获取每日抽奖次数失败：" + e.getMessage());
        }
    }
}
