package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zixishi.server.entity.*;
import com.zixishi.server.mapper.*;
import com.zixishi.server.service.StudyPeakAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudyPeakAnalysisServiceImpl extends ServiceImpl<StudyPeakAnalysisMapper, StudyPeakAnalysis> implements StudyPeakAnalysisService {

    private final StudyPeakAnalysisMapper studyPeakAnalysisMapper;
    private final StudyEfficiencyMapper studyEfficiencyMapper;
    private final StudyTimePreferenceMapper studyTimePreferenceMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StudyPeakAnalysis analyzePeakAndValley(Long studentId, String period, LocalDate startDate, LocalDate endDate) {
        StudyPeakAnalysis analysis = new StudyPeakAnalysis();
        analysis.setStudentId(studentId);
        analysis.setAnalysisPeriod(period);
        analysis.setAnalysisStartDate(startDate);
        analysis.setAnalysisEndDate(endDate);
        analysis.setCreateTime(java.time.LocalDateTime.now());

        // 1. 获取效率数据
        LambdaQueryWrapper<StudyEfficiency> efficiencyWrapper = new LambdaQueryWrapper<>();
        efficiencyWrapper.eq(StudyEfficiency::getStudentId, studentId)
                .between(StudyEfficiency::getStudyDate, startDate, endDate);
        List<StudyEfficiency> efficiencies = studyEfficiencyMapper.selectList(efficiencyWrapper);

        if (efficiencies.isEmpty()) {
            // 尝试使用时间偏好数据
            List<StudyTimePreference> preferences = studyTimePreferenceMapper.findByStudentId(studentId);
            if (preferences.isEmpty()) {
                analysis.setPeakCount(0);
                analysis.setValleyCount(0);
                this.save(analysis);
                return analysis;
            }

            // 基于时间偏好分析
            return analyzeFromTimePreference(analysis, preferences);
        }

        // 2. 按小时统计效率
        Map<Integer, List<Double>> hourEfficiencies = new HashMap<>();
        for (StudyEfficiency efficiency : efficiencies) {
            if (efficiency.getStartHour() == null || efficiency.getEfficiencyScore() == null) {
                continue;
            }
            for (int hour = efficiency.getStartHour(); hour < efficiency.getEndHour(); hour++) {
                hourEfficiencies.computeIfAbsent(hour, k -> new ArrayList<>())
                        .add(efficiency.getEfficiencyScore());
            }
        }

        // 3. 计算每个小时的平均效率
        Map<Integer, Double> hourAvgEfficiency = new HashMap<>();
        for (Map.Entry<Integer, List<Double>> entry : hourEfficiencies.entrySet()) {
            double avg = entry.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            hourAvgEfficiency.put(entry.getKey(), avg);
        }

        // 4. 确定高峰和低谷时段
        double totalAvg = hourAvgEfficiency.values().stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(50.0);

        // 标准差用于确定阈值
        double variance = calculateVariance(hourAvgEfficiency.values(), totalAvg);
        double stdDev = Math.sqrt(variance);

        // 高峰：高于平均 + 0.5 * 标准差
        // 低谷：低于平均 - 0.5 * 标准差
        double peakThreshold = totalAvg + 0.5 * stdDev;
        double valleyThreshold = totalAvg - 0.5 * stdDev;

        List<Integer> peakHours = new ArrayList<>();
        List<Integer> valleyHours = new ArrayList<>();

        for (Map.Entry<Integer, Double> entry : hourAvgEfficiency.entrySet()) {
            if (entry.getValue() >= peakThreshold) {
                peakHours.add(entry.getKey());
            } else if (entry.getValue() <= valleyThreshold) {
                valleyHours.add(entry.getKey());
            }
        }

        // 5. 保存结果
        analysis.setPeakCount(peakHours.size());
        analysis.setValleyCount(valleyHours.size());

        try {
            analysis.setPeakHours(new ObjectMapper().writeValueAsString(peakHours));
            analysis.setValleyHours(new ObjectMapper().writeValueAsString(valleyHours));
        } catch (Exception e) {
            log.error("序列化高峰低谷时段失败", e);
        }

        // 6. 计算高峰和低谷的平均效率
        if (!peakHours.isEmpty()) {
            double peakAvg = peakHours.stream()
                    .mapToDouble(hour -> hourAvgEfficiency.getOrDefault(hour, totalAvg))
                    .average()
                    .orElse(totalAvg);
            analysis.setAvgPeakEfficiency(peakAvg);
        }

        if (!valleyHours.isEmpty()) {
            double valleyAvg = valleyHours.stream()
                    .mapToDouble(hour -> hourAvgEfficiency.getOrDefault(hour, totalAvg))
                    .average()
                    .orElse(totalAvg);
            analysis.setAvgValleyEfficiency(valleyAvg);
        }

        // 7. 计算效率方差
        analysis.setEfficiencyVariance(variance);

        // 8. 生成建议
        List<String> recommendations = generatePeakValleyRecommendations(studentId);
        analysis.setRecommendations(String.join("；", recommendations));

        this.save(analysis);

        return analysis;
    }

    /**
     * 基于时间偏好数据进行分析
     */
    private StudyPeakAnalysis analyzeFromTimePreference(StudyPeakAnalysis analysis, List<StudyTimePreference> preferences) {
        // 按总学习分钟数排序
        List<StudyTimePreference> sorted = preferences.stream()
                .sorted(Comparator.comparing(StudyTimePreference::getTotalMinutes, Comparator.reverseOrder()))
                .collect(Collectors.toList());

        if (sorted.isEmpty()) {
            return analysis;
        }

        // 取前30%作为高峰，后30%作为低谷
        int total = sorted.size();
        int peakCount = (int) Math.ceil(total * 0.3);
        int valleyCount = (int) Math.ceil(total * 0.3);

        List<Integer> peakHours = sorted.stream()
                .limit(peakCount)
                .map(StudyTimePreference::getHourOfDay)
                .collect(Collectors.toList());

        List<Integer> valleyHours = sorted.stream()
                .skip(total - valleyCount)
                .limit(valleyCount)
                .map(StudyTimePreference::getHourOfDay)
                .collect(Collectors.toList());

        analysis.setPeakCount(peakHours.size());
        analysis.setValleyCount(valleyHours.size());

        try {
            analysis.setPeakHours(new ObjectMapper().writeValueAsString(peakHours));
            analysis.setValleyHours(new ObjectMapper().writeValueAsString(valleyHours));
        } catch (Exception e) {
            log.error("序列化高峰低谷时段失败", e);
        }

        // 计算平均效率
        if (!peakHours.isEmpty()) {
            double peakAvg = peakHours.stream()
                    .mapToDouble(hour -> {
                        for (StudyTimePreference pref : preferences) {
                            if (pref.getHourOfDay() != null && pref.getHourOfDay().equals(hour)) {
                                return pref.getAvgEfficiencyScore() != null ? pref.getAvgEfficiencyScore() : 50.0;
                            }
                        }
                        return 50.0;
                    })
                    .average()
                    .orElse(50.0);
            analysis.setAvgPeakEfficiency(peakAvg);
        }

        this.save(analysis);

        return analysis;
    }

    @Override
    public List<Integer> getPeakHours(Long studentId) {
        StudyPeakAnalysis latest = studyPeakAnalysisMapper.findLatestByStudentIdAndPeriod(studentId, "WEEKLY");
        if (latest == null || latest.getPeakHours() == null) {
            return new ArrayList<>();
        }

        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(latest.getPeakHours(), List.class);
        } catch (Exception e) {
            log.error("解析高峰时段失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Integer> getValleyHours(Long studentId) {
        StudyPeakAnalysis latest = studyPeakAnalysisMapper.findLatestByStudentIdAndPeriod(studentId, "WEEKLY");
        if (latest == null || latest.getValleyHours() == null) {
            return new ArrayList<>();
        }

        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(latest.getValleyHours(), List.class);
        } catch (Exception e) {
            log.error("解析低谷时段失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public double calculateEfficiencyVariance(Long studentId, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<StudyEfficiency> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyEfficiency::getStudentId, studentId)
                .between(StudyEfficiency::getStudyDate, startDate, endDate);
        List<StudyEfficiency> efficiencies = studyEfficiencyMapper.selectList(wrapper);

        if (efficiencies.isEmpty()) {
            return 0.0;
        }

        List<Double> scores = efficiencies.stream()
                .map(e -> e.getEfficiencyScore() != null ? e.getEfficiencyScore() : 0.0)
                .collect(Collectors.toList());

        double avg = scores.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        return calculateVariance(scores, avg);
    }

    /**
     * 计算方差
     */
    private double calculateVariance(Collection<Double> values, double avg) {
        if (values.isEmpty()) {
            return 0.0;
        }

        double sum = values.stream()
                .mapToDouble(v -> Math.pow(v - avg, 2))
                .sum();

        return sum / values.size();
    }

    @Override
    public double getPeakAverageEfficiency(Long studentId) {
        StudyPeakAnalysis latest = studyPeakAnalysisMapper.findLatestByStudentIdAndPeriod(studentId, "WEEKLY");
        if (latest == null || latest.getAvgPeakEfficiency() == null) {
            return 0.0;
        }
        return latest.getAvgPeakEfficiency();
    }

    @Override
    public double getValleyAverageEfficiency(Long studentId) {
        StudyPeakAnalysis latest = studyPeakAnalysisMapper.findLatestByStudentIdAndPeriod(studentId, "WEEKLY");
        if (latest == null || latest.getAvgValleyEfficiency() == null) {
            return 0.0;
        }
        return latest.getAvgValleyEfficiency();
    }

    @Override
    public List<String> generatePeakValleyRecommendations(Long studentId) {
        List<String> recommendations = new ArrayList<>();

        List<Integer> peakHours = getPeakHours(studentId);
        List<Integer> valleyHours = getValleyHours(studentId);

        if (!peakHours.isEmpty()) {
            String peakTimeStr = peakHours.stream()
                    .sorted()
                    .map(h -> String.format("%02d:00", h))
                    .collect(Collectors.joining("、"));
            recommendations.add(String.format("您在%s时段的学习效率最高，建议将重要的学习任务安排在这些时段", peakTimeStr));
        }

        if (!valleyHours.isEmpty()) {
            String valleyTimeStr = valleyHours.stream()
                    .sorted()
                    .map(h -> String.format("%02d:00", h))
                    .collect(Collectors.joining("、"));
            recommendations.add(String.format("您在%s时段的学习效率较低，建议这段时间安排休息或简单任务", valleyTimeStr));
        }

        double peakEfficiency = getPeakAverageEfficiency(studentId);
        double valleyEfficiency = getValleyAverageEfficiency(studentId);

        if (peakEfficiency > 0 && valleyEfficiency > 0) {
            double diff = peakEfficiency - valleyEfficiency;
            if (diff > 30) {
                recommendations.add("您的学习效率波动较大，建议尝试番茄工作法来提高专注度");
            } else if (diff > 15) {
                recommendations.add("您的学习效率有一定波动，建议保持规律的作息时间");
            } else {
                recommendations.add("您的学习效率相对稳定，继续保持良好的学习习惯");
            }
        }

        // 通用建议
        recommendations.add("建议每次学习25-50分钟后休息5-10分钟，使用番茄工作法可以帮助提高专注度");
        recommendations.add("保持规律的作息时间，充足的睡眠有助于提高学习效率");

        return recommendations;
    }

    @Override
    public StudyPeakAnalysis getLatestAnalysis(Long studentId, String period) {
        return studyPeakAnalysisMapper.findLatestByStudentIdAndPeriod(studentId, period);
    }
}
