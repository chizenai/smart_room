package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.entity.UserPreference;
import com.zixishi.server.service.RecommendService;
import com.zixishi.server.vo.RecommendSeatVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/recommend")
public class RecommendController {

    @Resource
    private RecommendService recommendService;

    // 获取推荐座位
    @GetMapping("/seats")
    public R<List<RecommendSeatVO>> getRecommendSeats(@RequestParam Long studentId, 
                                                      @RequestParam LocalDate date, 
                                                      @RequestParam LocalTime startTime, 
                                                      @RequestParam LocalTime endTime) {
        List<RecommendSeatVO> recommendSeats = recommendService.recommendSeats(studentId, date, startTime, endTime);
        return R.ok(recommendSeats);
    }

    // 获取用户偏好
    @GetMapping("/preference/{studentId}")
    public R<UserPreference> getUserPreference(@PathVariable Long studentId) {
        UserPreference userPreference = recommendService.getUserPreference(studentId);
        return R.ok(userPreference);
    }

    // 保存用户偏好
    @PostMapping("/preference")
    public R<Boolean> saveUserPreference(@RequestBody UserPreference userPreference) {
        boolean success = recommendService.saveUserPreference(userPreference);
        return R.ok(success);
    }

    // 分析用户行为，更新偏好
    @PostMapping("/analyze/{studentId}")
    public R<Boolean> analyzeUserBehavior(@PathVariable Long studentId) {
        recommendService.analyzeUserBehavior(studentId);
        return R.ok(true);
    }
}