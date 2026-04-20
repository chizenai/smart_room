package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.StudyTimePreference;
import com.zixishi.server.mapper.StudyTimePreferenceMapper;
import com.zixishi.server.service.StudyTimePreferenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudyTimePreferenceServiceImpl extends ServiceImpl<StudyTimePreferenceMapper, StudyTimePreference> implements StudyTimePreferenceService {

    private final StudyTimePreferenceMapper studyTimePreferenceMapper;

    @Override
    public List<StudyTimePreference> getByStudentId(Long studentId) {
        return studyTimePreferenceMapper.findByStudentId(studentId);
    }

    @Override
    public List<Map<String, Object>> getTopHours(Long studentId) {
        return studyTimePreferenceMapper.findTopHoursByStudentId(studentId);
    }

    @Override
    public List<Map<String, Object>> getPeriodPreference(Long studentId) {
        return studyTimePreferenceMapper.findPeriodPreferenceByStudentId(studentId);
    }

    @Override
    public Map<String, Object> getTimePreferenceAnalysis(Long studentId) {
        Map<String, Object> result = new HashMap<>();
        
        List<StudyTimePreference> preferences = studyTimePreferenceMapper.findByStudentId(studentId);
        result.put("hourlyPreferences", preferences);
        
        List<Map<String, Object>> topHours = studyTimePreferenceMapper.findTopHoursByStudentId(studentId);
        result.put("topHours", topHours);
        
        List<Map<String, Object>> periodPreferences = studyTimePreferenceMapper.findPeriodPreferenceByStudentId(studentId);
        result.put("periodPreferences", periodPreferences);
        
        String bestPeriod = determineBestPeriod(periodPreferences);
        result.put("bestPeriod", bestPeriod);
        
        String recommendation = generateTimeRecommendation(topHours, bestPeriod);
        result.put("recommendation", recommendation);
        
        return result;
    }

    private String determineBestPeriod(List<Map<String, Object>> periodPreferences) {
        if (periodPreferences == null || periodPreferences.isEmpty()) {
            return "暂无数据";
        }
        
        int maxMinutes = 0;
        String bestPeriod = "morning";
        
        for (Map<String, Object> pref : periodPreferences) {
            Integer minutes = (Integer) pref.get("total_minutes");
            if (minutes != null && minutes > maxMinutes) {
                maxMinutes = minutes;
                bestPeriod = (String) pref.get("period");
            }
        }
        
        Map<String, String> periodNames = new HashMap<>();
        periodNames.put("morning", "上午");
        periodNames.put("afternoon", "下午");
        periodNames.put("evening", "晚上");
        
        return periodNames.getOrDefault(bestPeriod, bestPeriod);
    }

    private String generateTimeRecommendation(List<Map<String, Object>> topHours, String bestPeriod) {
        if (topHours == null || topHours.isEmpty()) {
            return "建议您尝试不同的学习时段，找到最适合自己的时间段。";
        }
        
        StringBuilder recommendation = new StringBuilder();
        recommendation.append("根据您的学习记录分析，您的最佳学习时段是").append(bestPeriod).append("。");
        
        if (!topHours.isEmpty()) {
            recommendation.append("您通常在");
            for (int i = 0; i < Math.min(3, topHours.size()); i++) {
                Map<String, Object> hour = topHours.get(i);
                Integer hourNum = (Integer) hour.get("hour");
                if (i > 0) {
                    recommendation.append(i == Math.min(3, topHours.size()) - 1 ? "和" : "、");
                }
                recommendation.append(String.format("%02d:00", hourNum));
            }
            recommendation.append("时段学习效率较高。");
        }
        
        recommendation.append("建议您在这些时段安排重要的学习任务。");
        
        return recommendation.toString();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTimePreference(Long studentId, int hourOfDay, int minutes, double efficiencyScore) {
        LambdaQueryWrapper<StudyTimePreference> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyTimePreference::getStudentId, studentId)
                .eq(StudyTimePreference::getHourOfDay, hourOfDay);
        
        StudyTimePreference preference = this.getOne(wrapper);
        
        if (preference == null) {
            preference = new StudyTimePreference();
            preference.setStudentId(studentId);
            preference.setHourOfDay(hourOfDay);
            preference.setStudyCount(1);
            preference.setTotalMinutes(minutes);
            preference.setAvgEfficiencyScore(efficiencyScore);
            preference.setLastUpdateDate(LocalDate.now());
            this.save(preference);
        } else {
            int newCount = preference.getStudyCount() + 1;
            int newTotalMinutes = preference.getTotalMinutes() + minutes;
            double newAvgEfficiency = (preference.getAvgEfficiencyScore() * preference.getStudyCount() + efficiencyScore) / newCount;
            
            preference.setStudyCount(newCount);
            preference.setTotalMinutes(newTotalMinutes);
            preference.setAvgEfficiencyScore(Math.round(newAvgEfficiency * 100.0) / 100.0);
            preference.setLastUpdateDate(LocalDate.now());
            this.updateById(preference);
        }
        
        log.info("更新学习时段偏好：学生ID={}, 小时={}, 分钟={}, 效率={}", studentId, hourOfDay, minutes, efficiencyScore);
    }
}
