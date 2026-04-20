package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.StudyEfficiency;
import com.zixishi.server.mapper.StudyEfficiencyMapper;
import com.zixishi.server.service.StudyEfficiencyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudyEfficiencyServiceImpl extends ServiceImpl<StudyEfficiencyMapper, StudyEfficiency> implements StudyEfficiencyService {

    private final StudyEfficiencyMapper studyEfficiencyMapper;

    @Override
    public List<StudyEfficiency> getByStudentId(Long studentId) {
        return studyEfficiencyMapper.findByStudentId(studentId);
    }

    @Override
    public List<Map<String, Object>> getDailyEfficiency(Long studentId, LocalDate startDate, LocalDate endDate) {
        return studyEfficiencyMapper.findDailyEfficiency(studentId, startDate, endDate);
    }

    @Override
    public Map<String, Object> getEfficiencySummary(Long studentId, LocalDate startDate, LocalDate endDate) {
        return studyEfficiencyMapper.getEfficiencySummary(studentId, startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> getEfficiencyByHour(Long studentId, LocalDate startDate, LocalDate endDate) {
        return studyEfficiencyMapper.findEfficiencyByHour(studentId, startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> getEfficiencyByDayOfWeek(Long studentId, LocalDate startDate, LocalDate endDate) {
        return studyEfficiencyMapper.findEfficiencyByDayOfWeek(studentId, startDate, endDate);
    }

    @Override
    public Map<String, Object> getEfficiencyAnalysis(Long studentId) {
        Map<String, Object> result = new HashMap<>();
        
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);
        
        Map<String, Object> summary = studyEfficiencyMapper.getEfficiencySummary(studentId, startDate, endDate);
        result.put("summary", summary);
        
        List<Map<String, Object>> dailyEfficiency = studyEfficiencyMapper.findDailyEfficiency(studentId, startDate, endDate);
        result.put("dailyEfficiency", dailyEfficiency);
        
        List<Map<String, Object>> efficiencyByHour = studyEfficiencyMapper.findEfficiencyByHour(studentId, startDate, endDate);
        result.put("efficiencyByHour", efficiencyByHour);
        
        List<Map<String, Object>> efficiencyByDayOfWeek = studyEfficiencyMapper.findEfficiencyByDayOfWeek(studentId, startDate, endDate);
        result.put("efficiencyByDayOfWeek", efficiencyByDayOfWeek);
        
        String bestDay = determineBestDay(efficiencyByDayOfWeek);
        result.put("bestDay", bestDay);
        
        String bestHour = determineBestHour(efficiencyByHour);
        result.put("bestHour", bestHour);
        
        List<String> recommendations = generateEfficiencyRecommendations(summary, efficiencyByHour, efficiencyByDayOfWeek);
        result.put("recommendations", recommendations);
        
        return result;
    }

    private String determineBestDay(List<Map<String, Object>> efficiencyByDayOfWeek) {
        if (efficiencyByDayOfWeek == null || efficiencyByDayOfWeek.isEmpty()) {
            return "暂无数据";
        }
        
        double maxEfficiency = 0;
        String bestDay = "周一";
        
        for (Map<String, Object> day : efficiencyByDayOfWeek) {
            Number efficiencyNum = (Number) day.get("avg_efficiency");
            Double efficiency = efficiencyNum != null ? efficiencyNum.doubleValue() : null;
            if (efficiency != null && efficiency > maxEfficiency) {
                maxEfficiency = efficiency;
                bestDay = (String) day.get("day_of_week");
            }
        }
        
        return bestDay;
    }

    private String determineBestHour(List<Map<String, Object>> efficiencyByHour) {
        if (efficiencyByHour == null || efficiencyByHour.isEmpty()) {
            return "暂无数据";
        }
        
        double maxEfficiency = 0;
        int bestHour = 9;
        
        for (Map<String, Object> hour : efficiencyByHour) {
            Number efficiencyNum = (Number) hour.get("avg_efficiency");
            Double efficiency = efficiencyNum != null ? efficiencyNum.doubleValue() : null;
            if (efficiency != null && efficiency > maxEfficiency) {
                maxEfficiency = efficiency;
                Number hourNum = (Number) hour.get("hour");
                bestHour = hourNum != null ? hourNum.intValue() : 9;
            }
        }
        
        return String.format("%02d:00", bestHour);
    }

    private List<String> generateEfficiencyRecommendations(Map<String, Object> summary, 
                                                           List<Map<String, Object>> efficiencyByHour,
                                                           List<Map<String, Object>> efficiencyByDayOfWeek) {
        List<String> recommendations = new ArrayList<>();
        
        if (summary != null) {
            Number avgEfficiencyNum = (Number) summary.get("avg_efficiency");
            Double avgEfficiency = avgEfficiencyNum != null ? avgEfficiencyNum.doubleValue() : null;
            if (avgEfficiency != null) {
                if (avgEfficiency >= 80) {
                    recommendations.add("您的学习效率很棒！继续保持良好的学习习惯。");
                } else if (avgEfficiency >= 60) {
                    recommendations.add("您的学习效率处于中等水平，建议尝试番茄工作法来提高专注度。");
                } else {
                    recommendations.add("您的学习效率有提升空间，建议减少干扰因素，选择更安静的学习环境。");
                }
            }
        }
        
        if (efficiencyByHour != null && !efficiencyByHour.isEmpty()) {
            Map<String, Object> bestHour = efficiencyByHour.stream()
                    .max(Comparator.comparing(h -> {
                        Number n = (Number) h.getOrDefault("avg_efficiency", 0.0);
                        return n != null ? n.doubleValue() : 0.0;
                    }))
                    .orElse(null);
            if (bestHour != null) {
                Number hourNum = (Number) bestHour.get("hour");
                int hour = hourNum != null ? hourNum.intValue() : 9;
                recommendations.add(String.format("您在%02d:00时段的学习效率最高，建议将重要任务安排在这个时段。", hour));
            }
            
            Map<String, Object> worstHour = efficiencyByHour.stream()
                    .min(Comparator.comparing(h -> {
                        Number n = (Number) h.getOrDefault("avg_efficiency", 100.0);
                        return n != null ? n.doubleValue() : 100.0;
                    }))
                    .orElse(null);
            if (worstHour != null) {
                Number hourNum = (Number) worstHour.get("hour");
                int hour = hourNum != null ? hourNum.intValue() : 9;
                recommendations.add(String.format("您在%02d:00时段的学习效率较低，建议这段时间安排休息或简单任务。", hour));
            }
        }
        
        if (efficiencyByDayOfWeek != null && !efficiencyByDayOfWeek.isEmpty()) {
            Map<String, Object> bestDay = efficiencyByDayOfWeek.stream()
                    .max(Comparator.comparing(d -> {
                        Number n = (Number) d.getOrDefault("avg_efficiency", 0.0);
                        return n != null ? n.doubleValue() : 0.0;
                    }))
                    .orElse(null);
            if (bestDay != null) {
                String dayName = (String) bestDay.get("day_of_week");
                recommendations.add(String.format("您在%s的学习效率最高，可以在这一天安排更多学习内容。", dayName));
            }
        }
        
        recommendations.add("建议每次学习25-50分钟后休息5-10分钟，使用番茄工作法可以帮助提高专注度。");
        recommendations.add("保持规律的作息时间，充足的睡眠有助于提高学习效率。");
        
        return recommendations;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordStudySession(StudyEfficiency efficiency) {
        if (efficiency.getPlannedMinutes() != null && efficiency.getPlannedMinutes() > 0) {
            double efficiencyScore = (double) efficiency.getActualMinutes() / efficiency.getPlannedMinutes() * 100;
            efficiency.setEfficiencyScore(Math.min(100, Math.round(efficiencyScore * 100.0) / 100.0));
        } else {
            efficiency.setEfficiencyScore(0.0);
        }
        
        this.save(efficiency);
        log.info("记录学习会话：学生ID={}, 日期={}, 实际分钟={}, 效率={}", 
                efficiency.getStudentId(), efficiency.getStudyDate(), efficiency.getActualMinutes(), efficiency.getEfficiencyScore());
    }
}
