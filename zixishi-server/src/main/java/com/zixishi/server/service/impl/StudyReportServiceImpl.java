package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.*;
import com.zixishi.server.mapper.*;
import com.zixishi.server.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudyReportServiceImpl extends ServiceImpl<StudyReportMapper, StudyReport> implements StudyReportService {

    private final StudyReportMapper studyReportMapper;
    private final StudyRecordMapper studyRecordMapper;
    private final StudyGoalMapper studyGoalMapper;
    private final StudyTimePreferenceMapper studyTimePreferenceMapper;
    private final StudyEfficiencyMapper studyEfficiencyMapper;

    @Override
    public List<StudyReport> getByStudentId(Long studentId) {
        return studyReportMapper.findByStudentId(studentId);
    }

    @Override
    public StudyReport getLatestReport(Long studentId, String reportType) {
        return studyReportMapper.findLatestByType(studentId, reportType);
    }

    @Override
    public List<Map<String, Object>> getReportList(Long studentId, Integer limit) {
        return studyReportMapper.findReportList(studentId, limit != null ? limit : 10);
    }

    @Override
    public int countUnreadReports(Long studentId) {
        return studyReportMapper.countUnreadReports(studentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StudyReport generateReport(Long studentId, String reportType, LocalDate startDate, LocalDate endDate) {
        StudyReport report = new StudyReport();
        report.setStudentId(studentId);
        report.setReportType(reportType);
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setIsViewed(0);
        
        Map<String, Object> studyStats = studyRecordMapper.getStudyStats(
                studentId, startDate.toString(), endDate.toString());
        
        int totalMinutes = studyStats != null && studyStats.get("totalMinutes") != null 
                ? ((Number) studyStats.get("totalMinutes")).intValue() : 0;
        int totalDays = studyStats != null && studyStats.get("totalDays") != null 
                ? ((Number) studyStats.get("totalDays")).intValue() : 0;
        
        report.setTotalStudyMinutes(totalMinutes);
        report.setTotalStudyDays(totalDays);
        report.setAvgDailyMinutes(totalDays > 0 ? (double) totalMinutes / totalDays : 0.0);
        
        List<Map<String, Object>> timePreferences = studyTimePreferenceMapper.findTopHoursByStudentId(studentId);
        report.setPeakStudyHours(convertToJson(timePreferences));
        
        Map<String, Object> efficiencySummary = studyEfficiencyMapper.getEfficiencySummary(
                studentId, startDate, endDate);
        Double avgEfficiency = efficiencySummary != null && efficiencySummary.get("avg_efficiency") != null 
                ? (Double) efficiencySummary.get("avg_efficiency") : 0.0;
        report.setAvgEfficiencyScore(avgEfficiency);
        
        List<StudyGoal> goals = studyGoalMapper.findGoalsByStudentAndDate(studentId, endDate);
        double completionRate = calculateGoalCompletionRate(goals, studentId, startDate, endDate);
        report.setGoalCompletionRate(completionRate);
        
        report.setStrengths(generateStrengths(totalMinutes, totalDays, avgEfficiency, completionRate));
        report.setWeaknesses(generateWeaknesses(totalMinutes, totalDays, avgEfficiency, completionRate));
        report.setRecommendations(generateRecommendations(totalMinutes, totalDays, avgEfficiency, completionRate, timePreferences));
        report.setCreateTime(LocalDateTime.now());
        
        this.save(report);
        log.info("生成学习报告：学生ID={}, 报告类型={}, 开始日期={}, 结束日期={}", 
                studentId, reportType, startDate, endDate);
        
        return report;
    }

    private String convertToJson(List<Map<String, Object>> data) {
        if (data == null || data.isEmpty()) {
            return "[]";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < data.size(); i++) {
            if (i > 0) sb.append(",");
            Map<String, Object> item = data.get(i);
            sb.append("{");
            sb.append("\"hour\":").append(item.get("hour"));
            sb.append(",\"total_minutes\":").append(item.get("total_minutes"));
            sb.append(",\"study_count\":").append(item.get("study_count"));
            sb.append("}");
        }
        sb.append("]");
        return sb.toString();
    }

    private double calculateGoalCompletionRate(List<StudyGoal> goals, Long studentId, LocalDate startDate, LocalDate endDate) {
        if (goals == null || goals.isEmpty()) {
            return 0.0;
        }
        
        int completedCount = 0;
        int totalCount = 0;
        
        for (StudyGoal goal : goals) {
            if (goal.getStatus() != null && goal.getStatus() == 2) {
                completedCount++;
            }
            totalCount++;
        }
        
        return totalCount > 0 ? (double) completedCount / totalCount * 100 : 0.0;
    }

    private String generateStrengths(int totalMinutes, int totalDays, double avgEfficiency, double completionRate) {
        List<String> strengths = new ArrayList<>();
        
        if (totalMinutes >= 1200) {
            strengths.add("学习时长充足，显示出很强的学习动力。");
        }
        if (totalDays >= 20) {
            strengths.add("学习持续性好，几乎每天都在坚持学习。");
        }
        if (avgEfficiency >= 80) {
            strengths.add("学习效率很高，时间利用得当。");
        }
        if (completionRate >= 80) {
            strengths.add("目标完成率高，执行力强。");
        }
        
        if (strengths.isEmpty()) {
            strengths.add("继续保持学习习惯，您正在进步中！");
        }
        
        return String.join(" ", strengths);
    }

    private String generateWeaknesses(int totalMinutes, int totalDays, double avgEfficiency, double completionRate) {
        List<String> weaknesses = new ArrayList<>();
        
        if (totalMinutes < 600) {
            weaknesses.add("学习时长可以进一步增加。");
        }
        if (totalDays < 15) {
            weaknesses.add("学习持续性有待提高，建议每天安排固定的学习时间。");
        }
        if (avgEfficiency < 60) {
            weaknesses.add("学习效率有提升空间，建议减少学习时的干扰因素。");
        }
        if (completionRate < 50) {
            weaknesses.add("目标完成率较低，建议设定更合理的目标或提高执行力。");
        }
        
        if (weaknesses.isEmpty()) {
            weaknesses.add("表现优秀，继续保持！");
        }
        
        return String.join(" ", weaknesses);
    }

    private String generateRecommendations(int totalMinutes, int totalDays, double avgEfficiency, 
                                            double completionRate, List<Map<String, Object>> timePreferences) {
        List<String> recommendations = new ArrayList<>();
        
        if (totalMinutes < 600) {
            recommendations.add("建议每天增加30-60分钟的学习时间，循序渐进地提高学习时长。");
        }
        
        if (totalDays < 15) {
            recommendations.add("建议建立固定的学习日程表，每天在同一时间开始学习，培养学习习惯。");
        }
        
        if (avgEfficiency < 60) {
            recommendations.add("建议使用番茄工作法：学习25分钟，休息5分钟，提高学习专注度。");
            recommendations.add("学习时关闭手机通知，减少社交媒体的干扰。");
        }
        
        if (completionRate < 50) {
            recommendations.add("建议将大目标拆分为多个小目标，每完成一个小目标都会带来成就感。");
            recommendations.add("设定目标时要考虑实际情况，SMART原则可以帮助设定更合理的目标。");
        }
        
        if (timePreferences != null && !timePreferences.isEmpty()) {
            Map<String, Object> bestHour = timePreferences.stream()
                    .max(Comparator.comparing(h -> (Integer) h.getOrDefault("total_minutes", 0)))
                    .orElse(null);
            if (bestHour != null) {
                Integer hour = (Integer) bestHour.get("hour");
                recommendations.add(String.format("根据您的学习记录，%02d:00时段是您的高效时段，建议将重要任务安排在这个时段。", hour));
            }
        }
        
        recommendations.add("保证充足的睡眠，良好的休息是高效学习的基础。");
        recommendations.add("定期回顾学习进度，根据实际情况调整学习计划。");
        
        return String.join(" ", recommendations);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long reportId) {
        StudyReport report = this.getById(reportId);
        if (report != null) {
            report.setIsViewed(1);
            this.updateById(report);
            log.info("标记学习报告为已读：报告ID={}", reportId);
        }
    }

    @Override
    public Map<String, Object> getReportDetails(Long reportId) {
        StudyReport report = this.getById(reportId);
        if (report == null) {
            return null;
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("report", report);
        
        Map<String, String> reportTypeNames = new HashMap<>();
        reportTypeNames.put("WEEKLY", "周报告");
        reportTypeNames.put("MONTHLY", "月报告");
        reportTypeNames.put("CUSTOM", "自定义报告");
        result.put("reportTypeName", reportTypeNames.getOrDefault(report.getReportType(), "报告"));
        
        result.put("totalHours", report.getTotalStudyMinutes() != null ? report.getTotalStudyMinutes() / 60 : 0);
        result.put("totalMinutesRemainder", report.getTotalStudyMinutes() != null ? report.getTotalStudyMinutes() % 60 : 0);
        
        return result;
    }
}
