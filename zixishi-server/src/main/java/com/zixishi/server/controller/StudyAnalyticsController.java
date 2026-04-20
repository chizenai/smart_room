package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.entity.StudyReport;
import com.zixishi.server.service.*;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/study-analytics")
public class StudyAnalyticsController {

    @Resource
    private StudyTimePreferenceService studyTimePreferenceService;

    @Resource
    private StudyEfficiencyService studyEfficiencyService;

    @Resource
    private StudyReportService studyReportService;

    @GetMapping("/time-preference/{studentId}")
    public R<Map<String, Object>> getTimePreference(@PathVariable Long studentId) {
        Map<String, Object> result = studyTimePreferenceService.getTimePreferenceAnalysis(studentId);
        return R.ok(result);
    }

    @GetMapping("/top-hours/{studentId}")
    public R<List<Map<String, Object>>> getTopHours(@PathVariable Long studentId) {
        List<Map<String, Object>> result = studyTimePreferenceService.getTopHours(studentId);
        return R.ok(result);
    }

    @GetMapping("/period-preference/{studentId}")
    public R<List<Map<String, Object>>> getPeriodPreference(@PathVariable Long studentId) {
        List<Map<String, Object>> result = studyTimePreferenceService.getPeriodPreference(studentId);
        return R.ok(result);
    }

    @GetMapping("/efficiency/{studentId}")
    public R<Map<String, Object>> getEfficiencyAnalysis(@PathVariable Long studentId) {
        Map<String, Object> result = studyEfficiencyService.getEfficiencyAnalysis(studentId);
        return R.ok(result);
    }

    @GetMapping("/efficiency/daily/{studentId}")
    public R<List<Map<String, Object>>> getDailyEfficiency(
            @PathVariable Long studentId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : LocalDate.now();
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : end.minusDays(30);
        List<Map<String, Object>> result = studyEfficiencyService.getDailyEfficiency(studentId, start, end);
        return R.ok(result);
    }

    @GetMapping("/efficiency/summary/{studentId}")
    public R<Map<String, Object>> getEfficiencySummary(
            @PathVariable Long studentId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : LocalDate.now();
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : end.minusDays(30);
        Map<String, Object> result = studyEfficiencyService.getEfficiencySummary(studentId, start, end);
        return R.ok(result);
    }

    @GetMapping("/efficiency/by-hour/{studentId}")
    public R<List<Map<String, Object>>> getEfficiencyByHour(
            @PathVariable Long studentId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : LocalDate.now();
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : end.minusDays(30);
        List<Map<String, Object>> result = studyEfficiencyService.getEfficiencyByHour(studentId, start, end);
        return R.ok(result);
    }

    @GetMapping("/efficiency/by-day-of-week/{studentId}")
    public R<List<Map<String, Object>>> getEfficiencyByDayOfWeek(
            @PathVariable Long studentId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : LocalDate.now();
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : end.minusDays(30);
        List<Map<String, Object>> result = studyEfficiencyService.getEfficiencyByDayOfWeek(studentId, start, end);
        return R.ok(result);
    }

    @GetMapping("/report/list/{studentId}")
    public R<List<Map<String, Object>>> getReportList(
            @PathVariable Long studentId,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        List<Map<String, Object>> result = studyReportService.getReportList(studentId, limit);
        return R.ok(result);
    }

    @GetMapping("/report/latest/{studentId}")
    public R<StudyReport> getLatestReport(
            @PathVariable Long studentId,
            @RequestParam(required = false, defaultValue = "WEEKLY") String reportType) {
        StudyReport result = studyReportService.getLatestReport(studentId, reportType);
        return R.ok(result);
    }

    @GetMapping("/report/{id}")
    public R<Map<String, Object>> getReportDetails(@PathVariable Long id) {
        Map<String, Object> result = studyReportService.getReportDetails(id);
        return R.ok(result);
    }

    @PostMapping("/report/generate/{studentId}")
    public R<StudyReport> generateReport(
            @PathVariable Long studentId,
            @RequestParam(required = false, defaultValue = "CUSTOM") String reportType,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        StudyReport result = studyReportService.generateReport(studentId, reportType, start, end);
        return R.ok(result);
    }

    @PutMapping("/report/mark-read/{id}")
    public R<Void> markReportAsRead(@PathVariable Long id) {
        studyReportService.markAsRead(id);
        return R.ok(null);
    }

    @GetMapping("/unread-count/{studentId}")
    public R<Integer> getUnreadReportCount(@PathVariable Long studentId) {
        int count = studyReportService.countUnreadReports(studentId);
        return R.ok(count);
    }

    @GetMapping("/comprehensive/{studentId}")
    public R<Map<String, Object>> getComprehensiveAnalytics(@PathVariable Long studentId) {
        Map<String, Object> timePreference = studyTimePreferenceService.getTimePreferenceAnalysis(studentId);
        Map<String, Object> efficiency = studyEfficiencyService.getEfficiencyAnalysis(studentId);
        
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("timePreference", timePreference);
        result.put("efficiency", efficiency);
        
        return R.ok(result);
    }
}
