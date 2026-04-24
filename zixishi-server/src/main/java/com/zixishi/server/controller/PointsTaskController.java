package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.service.PointsTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/points/tasks")
@RequiredArgsConstructor
public class PointsTaskController {

    private final PointsTaskService pointsTaskService;

    @GetMapping("")
    public R<List<Map<String, Object>>> getTaskList(
            @RequestParam Long studentId,
            @RequestParam(required = false) String taskType) {
        try {
            List<Map<String, Object>> tasks = pointsTaskService.getTaskList(studentId, taskType);
            return R.ok(tasks);
        } catch (Exception e) {
            return R.error("获取任务列表失败：" + e.getMessage());
        }
    }

    @GetMapping("/daily")
    public R<List<Map<String, Object>>> getDailyTasks(@RequestParam Long studentId) {
        try {
            List<Map<String, Object>> tasks = pointsTaskService.getDailyTasks(studentId);
            return R.ok(tasks);
        } catch (Exception e) {
            return R.error("获取每日任务失败：" + e.getMessage());
        }
    }

    @GetMapping("/achievement")
    public R<List<Map<String, Object>>> getAchievementTasks(@RequestParam Long studentId) {
        try {
            List<Map<String, Object>> tasks = pointsTaskService.getAchievementTasks(studentId);
            return R.ok(tasks);
        } catch (Exception e) {
            return R.error("获取成就任务失败：" + e.getMessage());
        }
    }

    @PostMapping("/claim")
    public R<Map<String, Object>> claimTaskReward(
            @RequestParam Long taskId,
            @RequestParam Long studentId) {
        try {
            Map<String, Object> result = pointsTaskService.claimTaskReward(taskId, studentId);
            return R.ok(result);
        } catch (Exception e) {
            return R.error("领取奖励失败：" + e.getMessage());
        }
    }

    @GetMapping("/{taskId}/progress")
    public R<Map<String, Object>> getTaskProgress(
            @PathVariable Long taskId,
            @RequestParam Long studentId) {
        try {
            Map<String, Object> progress = pointsTaskService.getTaskProgress(taskId, studentId);
            return R.ok(progress);
        } catch (Exception e) {
            return R.error("获取任务进度失败：" + e.getMessage());
        }
    }

    @GetMapping("/statistics")
    public R<Map<String, Object>> getTaskStatistics(@RequestParam Long studentId) {
        try {
            Map<String, Object> statistics = pointsTaskService.getTaskStatistics(studentId);
            return R.ok(statistics);
        } catch (Exception e) {
            return R.error("获取任务统计失败：" + e.getMessage());
        }
    }
}
