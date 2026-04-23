package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zixishi.server.entity.*;
import com.zixishi.server.mapper.*;
import com.zixishi.server.service.StudyPatternService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudyPatternServiceImpl extends ServiceImpl<StudyPatternMapper, StudyPattern> implements StudyPatternService {

    private final StudyPatternMapper studyPatternMapper;
    private final StudyRecordMapper studyRecordMapper;
    private final StudyEfficiencyMapper studyEfficiencyMapper;
    private final StudyTimePreferenceMapper studyTimePreferenceMapper;
    private final ReservationMapper reservationMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StudyPattern analyzeStudyPattern(Long studentId, String patternType, LocalDate startDate, LocalDate endDate) {
        StudyPattern pattern = new StudyPattern();
        pattern.setStudentId(studentId);
        pattern.setPatternType(patternType);
        pattern.setPatternStartDate(startDate);
        pattern.setPatternEndDate(endDate);
        pattern.setCreateTime(java.time.LocalDateTime.now());
        pattern.setUpdateTime(java.time.LocalDateTime.now());

        // 1. 获取学习记录
        LambdaQueryWrapper<StudyRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(StudyRecord::getStudentId, studentId)
                .between(StudyRecord::getStudyDate, startDate, endDate)
                .orderByAsc(StudyRecord::getStudyDate);
        List<StudyRecord> records = studyRecordMapper.selectList(recordWrapper);

        // 2. 统计数据
        if (!records.isEmpty()) {
            int totalMinutes = records.stream()
                    .mapToInt(r -> r.getTotalMinutes() != null ? r.getTotalMinutes() : 0)
                    .sum();
            pattern.setAvgStudyMinutes(totalMinutes / records.size());

            // 3. 获取效率数据
            LambdaQueryWrapper<StudyEfficiency> efficiencyWrapper = new LambdaQueryWrapper<>();
            efficiencyWrapper.eq(StudyEfficiency::getStudentId, studentId)
                    .between(StudyEfficiency::getStudyDate, startDate, endDate);
            List<StudyEfficiency> efficiencies = studyEfficiencyMapper.selectList(efficiencyWrapper);

            if (!efficiencies.isEmpty()) {
                double avgEfficiency = efficiencies.stream()
                        .mapToDouble(e -> e.getEfficiencyScore() != null ? e.getEfficiencyScore() : 0)
                        .average()
                        .orElse(0.0);
                pattern.setAvgEfficiencyScore(avgEfficiency);
            }

            // 4. 分析最活跃时段
            pattern.setMostActiveDay(getMostActiveDayOfWeek(studentId));

            List<Integer> activeHours = getMostActiveHours(studentId);
            if (!activeHours.isEmpty()) {
                pattern.setMostActiveHour(activeHours.get(0));
            }

            // 5. 计算连续学习天数
            pattern.setStudyStreakDays(calculateStudyStreak(studentId));

            // 6. 生成模式数据（JSON格式）
            Map<String, Object> patternData = new HashMap<>();
            patternData.put("totalDays", records.size());
            patternData.put("totalMinutes", totalMinutes);
            patternData.put("dailyRecords", records.stream()
                    .collect(Collectors.toMap(
                            StudyRecord::getStudyDate,
                            r -> r.getTotalMinutes() != null ? r.getTotalMinutes() : 0
                    )));

            try {
                pattern.setPatternData(new ObjectMapper().writeValueAsString(patternData));
            } catch (Exception e) {
                log.error("序列化模式数据失败", e);
            }

            // 7. 生成洞察
            List<String> insights = generatePatternInsights(studentId);
            pattern.setInsights(String.join("；", insights));
        }

        // 保存分析结果
        this.save(pattern);

        return pattern;
    }

    @Override
    public List<StudyPattern> getStudyPatternHistory(Long studentId, int limit) {
        return studyPatternMapper.findRecentByStudentId(studentId, limit);
    }

    @Override
    public Map<String, Object> analyzeStudyHabits(Long studentId) {
        Map<String, Object> habits = new HashMap<>();

        // 1. 最活跃时段
        List<Integer> activeHours = getMostActiveHours(studentId);
        habits.put("mostActiveHours", activeHours);

        // 2. 最活跃星期几
        String mostActiveDay = getMostActiveDayOfWeek(studentId);
        habits.put("mostActiveDay", mostActiveDay);

        // 3. 连续学习天数
        int streak = calculateStudyStreak(studentId);
        habits.put("currentStreak", streak);

        // 4. 平均学习时长
        LambdaQueryWrapper<StudyRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(StudyRecord::getStudentId, studentId)
                .orderByDesc(StudyRecord::getStudyDate)
                .last("LIMIT 30");
        List<StudyRecord> records = studyRecordMapper.selectList(recordWrapper);

        if (!records.isEmpty()) {
            int avgMinutes = records.stream()
                    .mapToInt(r -> r.getTotalMinutes() != null ? r.getTotalMinutes() : 0)
                    .sum() / records.size();
            habits.put("avgDailyMinutes", avgMinutes);
        }

        // 5. 偏好区域
        LambdaQueryWrapper<Reservation> reservationWrapper = new LambdaQueryWrapper<>();
        reservationWrapper.eq(Reservation::getStudentId, studentId)
                .orderByDesc(Reservation::getCreateTime)
                .last("LIMIT 20");
        List<Reservation> reservations = reservationMapper.selectList(reservationWrapper);

        Map<String, Long> areaCount = reservations.stream()
                .map(Reservation::getSeatId)
                .filter(Objects::nonNull)
                .map(seatId -> {
                    try {
                        return com.zixishi.server.entity.Seat.class.getDeclaredMethod("getAreaLabel");
                    } catch (Exception e) {
                        return null;
                    }
                })
                .count() > 0 ? new HashMap<>() : new HashMap<>();

        habits.put("preferredAreas", areaCount);

        // 6. 学习习惯标签
        List<String> habitTags = new ArrayList<>();
        
        if (streak >= 7) {
            habitTags.add("坚持达人");
        }
        if (activeHours.contains(6) || activeHours.contains(7) || activeHours.contains(8)) {
            habitTags.add("早起学习者");
        }
        if (activeHours.contains(20) || activeHours.contains(21) || activeHours.contains(22)) {
            habitTags.add("夜猫子学习者");
        }
        if (activeHours.contains(12) || activeHours.contains(13)) {
            habitTags.add("午休学习者");
        }

        habits.put("habitTags", habitTags);

        return habits;
    }

    @Override
    public int calculateStudyStreak(Long studentId) {
        // 获取最近30天的学习记录
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(30);

        LambdaQueryWrapper<StudyRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyRecord::getStudentId, studentId)
                .between(StudyRecord::getStudyDate, startDate, today)
                .orderByDesc(StudyRecord::getStudyDate);
        List<StudyRecord> records = studyRecordMapper.selectList(wrapper);

        if (records.isEmpty()) {
            return 0;
        }

        // 按日期去重
        Set<LocalDate> studyDates = records.stream()
                .map(StudyRecord::getStudyDate)
                .collect(Collectors.toSet());

        // 计算连续天数
        int streak = 0;
        LocalDate checkDate = today;

        while (studyDates.contains(checkDate)) {
            streak++;
            checkDate = checkDate.minusDays(1);
        }

        return streak;
    }

    @Override
    public List<Integer> getMostActiveHours(Long studentId) {
        List<StudyTimePreference> preferences = studyTimePreferenceMapper.findByStudentId(studentId);

        if (preferences.isEmpty()) {
            // 如果没有偏好数据，从预约记录分析
            LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Reservation::getStudentId, studentId)
                    .orderByDesc(Reservation::getCreateTime)
                    .last("LIMIT 50");
            List<Reservation> reservations = reservationMapper.selectList(wrapper);

            Map<Integer, Long> hourCount = reservations.stream()
                    .filter(r -> r.getStartTime() != null)
                    .collect(Collectors.groupingBy(
                            r -> r.getStartTime().getHour(),
                            Collectors.counting()
                    ));

            return hourCount.entrySet().stream()
                    .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
                    .map(Map.Entry::getKey)
                    .limit(3)
                    .collect(Collectors.toList());
        }

        // 按总学习分钟数排序
        return preferences.stream()
                .sorted(Comparator.comparing(StudyTimePreference::getTotalMinutes, Comparator.reverseOrder()))
                .map(StudyTimePreference::getHourOfDay)
                .limit(3)
                .collect(Collectors.toList());
    }

    @Override
    public String getMostActiveDayOfWeek(Long studentId) {
        // 获取最近30天的学习记录
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(30);

        LambdaQueryWrapper<StudyRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyRecord::getStudentId, studentId)
                .between(StudyRecord::getStudyDate, startDate, today);
        List<StudyRecord> records = studyRecordMapper.selectList(wrapper);

        if (records.isEmpty()) {
            return "暂无数据";
        }

        // 统计星期几的学习次数
        Map<Integer, Long> dayCount = records.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getStudyDate().getDayOfWeek().getValue(),
                        Collectors.counting()
                ));

        // 找出最活跃的星期几
        int mostActiveDay = dayCount.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(1);

        String[] dayNames = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        return dayNames[mostActiveDay];
    }

    @Override
    public List<String> generatePatternInsights(Long studentId) {
        List<String> insights = new ArrayList<>();

        // 1. 连续学习天数洞察
        int streak = calculateStudyStreak(studentId);
        if (streak >= 14) {
            insights.add(String.format("太棒了！您已经连续学习%d天，保持这个节奏！", streak));
        } else if (streak >= 7) {
            insights.add(String.format("不错！您已经连续学习%d天，继续加油！", streak));
        } else if (streak > 0) {
            insights.add(String.format("您已经连续学习%d天，坚持就是胜利！", streak));
        } else {
            insights.add("您最近没有学习记录，建议开始今天的学习之旅！");
        }

        // 2. 最活跃时段洞察
        List<Integer> activeHours = getMostActiveHours(studentId);
        if (!activeHours.isEmpty()) {
            String timeStr = activeHours.stream()
                    .map(h -> String.format("%02d:00", h))
                    .collect(Collectors.joining("、"));
            insights.add(String.format("您通常在%s时段学习效率最高", timeStr));
        }

        // 3. 最活跃星期几洞察
        String mostActiveDay = getMostActiveDayOfWeek(studentId);
        if (!"暂无数据".equals(mostActiveDay)) {
            insights.add(String.format("您在%s的学习频率最高", mostActiveDay));
        }

        // 4. 平均学习时长洞察
        LambdaQueryWrapper<StudyRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(StudyRecord::getStudentId, studentId)
                .orderByDesc(StudyRecord::getStudyDate)
                .last("LIMIT 14");
        List<StudyRecord> records = studyRecordMapper.selectList(recordWrapper);

        if (!records.isEmpty()) {
            int totalMinutes = records.stream()
                    .mapToInt(r -> r.getTotalMinutes() != null ? r.getTotalMinutes() : 0)
                    .sum();
            int avgMinutes = totalMinutes / records.size();

            if (avgMinutes >= 180) {
                insights.add(String.format("您平均每天学习约%d分钟，学习热情很高！", avgMinutes));
            } else if (avgMinutes >= 60) {
                insights.add(String.format("您平均每天学习约%d分钟，保持良好的学习习惯", avgMinutes));
            } else {
                insights.add(String.format("您平均每天学习约%d分钟，建议增加学习时长", avgMinutes));
            }
        }

        return insights;
    }
}
