package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.entity.UserPreference;
import com.zixishi.server.service.*;
import com.zixishi.server.vo.RecommendSeatVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/recommend")
public class RecommendController {

    @Resource
    private RecommendService recommendService;

    @Resource
    private StudyPatternService studyPatternService;

    @Resource
    private StudyPeakAnalysisService studyPeakAnalysisService;

    @Resource
    private StudyAdviceService studyAdviceService;

    @Resource
    private SeatUsageStatisticsService seatUsageStatisticsService;

    @Resource
    private SeatDemandForecastService seatDemandForecastService;

    @Resource
    private SeatAllocationStrategyService seatAllocationStrategyService;

    // 获取推荐座位（使用混合推荐算法）
    @GetMapping("/seats")
    public R<List<RecommendSeatVO>> getRecommendSeats(@RequestParam Long studentId, 
                                                      @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date, 
                                                      @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime startTime, 
                                                      @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime endTime) {
        try {
            if (studentId == null) {
                return R.error("studentId不能为空");
            }
            if (date == null) {
                date = LocalDate.now();
            }
            if (startTime == null) {
                startTime = LocalTime.now();
            }
            if (endTime == null) {
                endTime = startTime.plusHours(2);
            }
            
            List<RecommendSeatVO> recommendSeats = recommendService.recommendSeats(studentId, date, startTime, endTime);
            return R.ok(recommendSeats);
        } catch (Exception e) {
            log.error("获取推荐座位失败: studentId={}", studentId, e);
            return R.error("获取推荐座位失败：" + e.getMessage());
        }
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

    // ==================== 学习行为分析增强接口 ====================

    // 分析用户学习模式
    @PostMapping("/study-pattern/analyze/{studentId}")
    public R<Map<String, Object>> analyzeStudyPattern(
            @PathVariable Long studentId,
            @RequestParam String patternType,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        var pattern = studyPatternService.analyzeStudyPattern(studentId, patternType, startDate, endDate);
        Map<String, Object> result = new HashMap<>();
        result.put("pattern", pattern);
        result.put("insights", studyPatternService.generatePatternInsights(studentId));
        return R.ok(result);
    }

    // 获取用户学习习惯分析
    @GetMapping("/study-habits/{studentId}")
    public R<Map<String, Object>> getStudyHabits(@PathVariable Long studentId) {
        Map<String, Object> habits = studyPatternService.analyzeStudyHabits(studentId);
        return R.ok(habits);
    }

    // 分析学习效率高峰期和低谷期
    @PostMapping("/peak-valley/analyze/{studentId}")
    public R<Map<String, Object>> analyzePeakAndValley(
            @PathVariable Long studentId,
            @RequestParam String period,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        var analysis = studyPeakAnalysisService.analyzePeakAndValley(studentId, period, startDate, endDate);
        Map<String, Object> result = new HashMap<>();
        result.put("analysis", analysis);
        result.put("recommendations", studyPeakAnalysisService.generatePeakValleyRecommendations(studentId));
        return R.ok(result);
    }

    // 获取高峰时段
    @GetMapping("/peak-hours/{studentId}")
    public R<List<Integer>> getPeakHours(@PathVariable Long studentId) {
        List<Integer> peakHours = studyPeakAnalysisService.getPeakHours(studentId);
        return R.ok(peakHours);
    }

    // 获取低谷时段
    @GetMapping("/valley-hours/{studentId}")
    public R<List<Integer>> getValleyHours(@PathVariable Long studentId) {
        List<Integer> valleyHours = studyPeakAnalysisService.getValleyHours(studentId);
        return R.ok(valleyHours);
    }

    // 生成个性化学习建议
    @PostMapping("/advice/generate/{studentId}")
    public R<List<com.zixishi.server.entity.StudyAdvice>> generateAdvice(@PathVariable Long studentId) {
        var advice = studyAdviceService.generatePersonalizedAdvice(studentId);
        return R.ok(advice);
    }

    // 获取未读建议
    @GetMapping("/advice/unread/{studentId}")
    public R<List<com.zixishi.server.entity.StudyAdvice>> getUnreadAdvice(@PathVariable Long studentId) {
        var advice = studyAdviceService.getUnreadAdvice(studentId);
        return R.ok(advice);
    }

    // 标记建议为已读
    @PutMapping("/advice/read/{adviceId}")
    public R<Boolean> markAdviceAsRead(@PathVariable Long adviceId) {
        boolean success = studyAdviceService.markAsRead(adviceId);
        return R.ok(success);
    }

    // 提交建议反馈
    @PostMapping("/advice/feedback/{adviceId}")
    public R<Boolean> submitAdviceFeedback(
            @PathVariable Long adviceId,
            @RequestParam Integer rating,
            @RequestParam(required = false) String feedback) {
        boolean success = studyAdviceService.submitFeedback(adviceId, rating, feedback);
        return R.ok(success);
    }

    // ==================== 座位需求预测接口 ====================

    // 预测座位需求
    @PostMapping("/seat-demand/forecast/{seatId}")
    public R<com.zixishi.server.entity.SeatDemandForecast> forecastSeatDemand(
            @PathVariable Long seatId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        var forecast = seatDemandForecastService.forecastSeatDemand(seatId, date);
        return R.ok(forecast);
    }

    // 预测自习室需求
    @PostMapping("/room-demand/forecast/{roomId}")
    public R<List<com.zixishi.server.entity.SeatDemandForecast>> forecastRoomDemand(
            @PathVariable Long roomId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        var forecasts = seatDemandForecastService.forecastRoomDemand(roomId, date);
        return R.ok(forecasts);
    }

    // 获取座位的历史使用统计
    @GetMapping("/seat-usage/history/{seatId}")
    public R<List<com.zixishi.server.entity.SeatUsageStatistics>> getSeatUsageHistory(
            @PathVariable Long seatId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        var stats = seatUsageStatisticsService.getSeatHistoryStatistics(seatId, startDate, endDate);
        return R.ok(stats);
    }

    // 分析座位使用规律
    @GetMapping("/seat-usage/pattern/{seatId}")
    public R<Map<String, Object>> analyzeSeatUsagePattern(@PathVariable Long seatId) {
        var pattern = seatUsageStatisticsService.analyzeSeatUsagePattern(seatId);
        return R.ok(pattern);
    }

    // 获取高需求预测
    @GetMapping("/high-demand")
    public R<List<com.zixishi.server.entity.SeatDemandForecast>> getHighDemandForecasts(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            @RequestParam(defaultValue = "10") Integer limit) {
        var forecasts = seatDemandForecastService.getHighDemandForecasts(date, limit);
        return R.ok(forecasts);
    }

    // 应用座位分配策略
    @PostMapping("/allocation-strategy/apply/{roomId}")
    public R<Map<String, Object>> applyAllocationStrategy(
            @PathVariable Long roomId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            @RequestParam Integer hour) {
        var result = seatAllocationStrategyService.applyAllocationStrategy(roomId, date, hour);
        return R.ok(result);
    }

    // 获取当前激活的策略
    @GetMapping("/allocation-strategy/active")
    public R<List<com.zixishi.server.entity.SeatAllocationStrategy>> getActiveStrategies() {
        var strategies = seatAllocationStrategyService.getActiveStrategies();
        return R.ok(strategies);
    }

    // 获取策略使用统计
    @GetMapping("/allocation-strategy/stats")
    public R<Map<String, Object>> getStrategyStatistics() {
        var stats = seatAllocationStrategyService.getStrategyUsageStatistics();
        return R.ok(stats);
    }
}