package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.entity.StudyGoal;
import com.zixishi.server.service.StudyGoalService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/study-goal")
public class StudyGoalController {

    @Resource
    private StudyGoalService studyGoalService;

    @GetMapping("/list/{studentId}")
    public R<List<StudyGoal>> getGoalList(@PathVariable Long studentId) {
        List<StudyGoal> goals = studyGoalService.getActiveGoals(studentId);
        return R.ok(goals);
    }

    @GetMapping("/details/{studentId}")
    public R<Map<String, Object>> getGoalDetails(@PathVariable Long studentId) {
        Map<String, Object> details = studyGoalService.getGoalDetails(studentId);
        return R.ok(details);
    }

    @GetMapping("/{id}")
    public R<StudyGoal> getGoalById(@PathVariable Long id) {
        StudyGoal goal = studyGoalService.getById(id);
        return R.ok(goal);
    }

    @GetMapping("/progress/{id}")
    public R<Map<String, Object>> getGoalProgress(@PathVariable Long id) {
        Map<String, Object> progress = studyGoalService.getGoalProgress(id);
        return R.ok(progress);
    }

    @PostMapping
    public R<StudyGoal> createGoal(@RequestBody StudyGoal goal) {
        StudyGoal createdGoal = studyGoalService.createGoal(goal);
        return R.ok(createdGoal);
    }

    @PutMapping("/{id}")
    public R<Boolean> updateGoal(@PathVariable Long id, @RequestBody StudyGoal goal) {
        boolean success = studyGoalService.updateGoal(id, goal);
        return R.ok(success);
    }

    @DeleteMapping("/{id}")
    public R<Boolean> deleteGoal(@PathVariable Long id) {
        boolean success = studyGoalService.deleteGoal(id);
        return R.ok(success);
    }

    @PostMapping("/update-progress/{studentId}")
    public R<Void> updateGoalProgress(@PathVariable Long studentId) {
        studyGoalService.updateGoalProgress(studentId);
        return R.ok(null);
    }
}
