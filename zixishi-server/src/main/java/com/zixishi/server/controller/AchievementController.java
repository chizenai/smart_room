package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.service.AchievementService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/points/achievements")
@RequiredArgsConstructor
public class AchievementController {

    private final AchievementService achievementService;

    @GetMapping("")
    public R<List<Map<String, Object>>> getAchievementList(@RequestParam Long studentId) {
        try {
            List<Map<String, Object>> achievements = achievementService.getAchievementList(studentId);
            return R.ok(achievements);
        } catch (Exception e) {
            return R.error("获取成就列表失败：" + e.getMessage());
        }
    }

    @GetMapping("/unlocked")
    public R<List<Map<String, Object>>> getUnlockedAchievements(@RequestParam Long studentId) {
        try {
            List<Map<String, Object>> achievements = achievementService.getUnlockedAchievements(studentId);
            return R.ok(achievements);
        } catch (Exception e) {
            return R.error("获取已解锁成就失败：" + e.getMessage());
        }
    }

    @GetMapping("/locked")
    public R<List<Map<String, Object>>> getLockedAchievements(@RequestParam Long studentId) {
        try {
            List<Map<String, Object>> achievements = achievementService.getLockedAchievements(studentId);
            return R.ok(achievements);
        } catch (Exception e) {
            return R.error("获取未解锁成就失败：" + e.getMessage());
        }
    }

    @GetMapping("/categories")
    public R<List<Map<String, Object>>> getAchievementCategories(@RequestParam Long studentId) {
        try {
            List<Map<String, Object>> categories = achievementService.getAchievementCategories(studentId);
            return R.ok(categories);
        } catch (Exception e) {
            return R.error("获取成就分类失败：" + e.getMessage());
        }
    }

    @GetMapping("/{achievementId}/progress")
    public R<Map<String, Object>> getAchievementProgress(
            @PathVariable Long achievementId,
            @RequestParam Long studentId) {
        try {
            Map<String, Object> progress = achievementService.getAchievementProgress(achievementId, studentId);
            return R.ok(progress);
        } catch (Exception e) {
            return R.error("获取成就进度失败：" + e.getMessage());
        }
    }

    @PostMapping("/claim")
    public R<Map<String, Object>> claimAchievementReward(
            @RequestParam Long achievementId,
            @RequestParam Long studentId) {
        try {
            Map<String, Object> result = achievementService.claimAchievementReward(achievementId, studentId);
            return R.ok(result);
        } catch (Exception e) {
            return R.error("领取成就奖励失败：" + e.getMessage());
        }
    }

    @GetMapping("/statistics")
    public R<Map<String, Object>> getAchievementStatistics(@RequestParam Long studentId) {
        try {
            Map<String, Object> statistics = achievementService.getAchievementStatistics(studentId);
            return R.ok(statistics);
        } catch (Exception e) {
            return R.error("获取成就统计失败：" + e.getMessage());
        }
    }
}
