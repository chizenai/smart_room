package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudyAdviceServiceImpl extends ServiceImpl<StudyAdviceMapper, StudyAdvice> implements StudyAdviceService {

    private final StudyAdviceMapper studyAdviceMapper;
    private final StudyPatternService studyPatternService;
    private final StudyPeakAnalysisService studyPeakAnalysisService;
    private final StudyGoalMapper studyGoalMapper;
    private final StudyRecordMapper studyRecordMapper;
    private final StudyEfficiencyMapper studyEfficiencyMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<StudyAdvice> generatePersonalizedAdvice(Long studentId) {
        List<StudyAdvice> adviceList = new ArrayList<>();

        // 1. 基于学习模式生成建议
        StudyAdvice patternAdvice = generateAdviceFromPattern(studentId);
        if (patternAdvice != null) {
            adviceList.add(patternAdvice);
            this.save(patternAdvice);
        }

        // 2. 基于效率分析生成建议
        StudyAdvice efficiencyAdvice = generateAdviceFromEfficiency(studentId);
        if (efficiencyAdvice != null) {
            adviceList.add(efficiencyAdvice);
            this.save(efficiencyAdvice);
        }

        // 3. 基于目标生成建议
        StudyAdvice goalAdvice = generateAdviceFromGoals(studentId);
        if (goalAdvice != null) {
            adviceList.add(goalAdvice);
            this.save(goalAdvice);
        }

        return adviceList;
    }

    @Override
    public List<StudyAdvice> getUnreadAdvice(Long studentId) {
        return studyAdviceMapper.findUnreadByStudentId(studentId);
    }

    @Override
    public List<StudyAdvice> getRecentAdvice(Long studentId, int limit) {
        return studyAdviceMapper.findRecentByStudentId(studentId, limit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markAsRead(Long adviceId) {
        StudyAdvice advice = this.getById(adviceId);
        if (advice == null) {
            return false;
        }
        advice.setIsRead(1);
        advice.setReadTime(LocalDateTime.now());
        return this.updateById(advice);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markAsImplemented(Long adviceId) {
        StudyAdvice advice = this.getById(adviceId);
        if (advice == null) {
            return false;
        }
        advice.setIsImplemented(1);
        advice.setImplementTime(LocalDateTime.now());
        return this.updateById(advice);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitFeedback(Long adviceId, Integer rating, String feedback) {
        StudyAdvice advice = this.getById(adviceId);
        if (advice == null) {
            return false;
        }
        if (rating != null && rating >= 1 && rating <= 5) {
            advice.setEffectRating(rating);
        }
        if (feedback != null && !feedback.isEmpty()) {
            advice.setEffectFeedback(feedback);
        }
        return this.updateById(advice);
    }

    @Override
    public StudyAdvice generateAdviceFromPattern(Long studentId) {
        StudyAdvice advice = new StudyAdvice();
        advice.setStudentId(studentId);
        advice.setAdviceType("HABIT_CULTIVATION");
        advice.setPriority(2);
        advice.setCreateTime(LocalDateTime.now());
        advice.setUpdateTime(LocalDateTime.now());
        advice.setIsRead(0);
        advice.setIsImplemented(0);

        // 分析学习模式
        Map<String, Object> habits = studyPatternService.analyzeStudyHabits(studentId);
        int streak = studyPatternService.calculateStudyStreak(studentId);

        List<String> actionItems = new ArrayList<>();
        StringBuilder content = new StringBuilder();

        if (streak >= 14) {
            advice.setTitle("保持学习节奏");
            content.append("恭喜！您已经连续学习").append(streak).append("天，这是一个非常棒的成就！");
            actionItems.add("继续保持当前的学习节奏");
            actionItems.add("可以尝试挑战更高难度的学习内容");
            actionItems.add("记录您的学习心得，分享给其他同学");
            advice.setExpectedBenefit("持续保持学习热情，进一步提升学习效果");
        } else if (streak >= 7) {
            advice.setTitle("继续保持学习习惯");
            content.append("您已经连续学习").append(streak).append("天，继续保持这个良好的习惯！");
            actionItems.add("每天在固定时间开始学习");
            actionItems.add("设置学习提醒，确保不中断");
            actionItems.add("尝试将学习时长增加10-15分钟");
            advice.setExpectedBenefit("形成稳定的学习习惯，提升学习自律性");
        } else if (streak > 0) {
            advice.setTitle("建立学习习惯");
            content.append("您已经连续学习").append(streak).append("天，建议继续保持，争取形成稳定的学习习惯。");
            actionItems.add("制定每天的学习计划");
            actionItems.add("选择一个固定的学习时间");
            actionItems.add("从小目标开始，每天学习30分钟");
            advice.setExpectedBenefit("建立稳定的学习习惯，提高学习持续性");
        } else {
            advice.setTitle("开始学习之旅");
            content.append("您最近没有学习记录，建议从今天开始您的学习之旅！");
            actionItems.add("选择一个您感兴趣的学习主题");
            actionItems.add("设置一个小目标，比如每天学习20分钟");
            actionItems.add("找到一个适合您的学习环境");
            advice.setExpectedBenefit("开始建立学习习惯，逐步提升学习效率");
        }

        // 添加时间建议
        List<Integer> activeHours = studyPatternService.getMostActiveHours(studentId);
        if (!activeHours.isEmpty()) {
            String timeStr = activeHours.stream()
                    .map(h -> String.format("%02d:00", h))
                    .collect(Collectors.joining("、"));
            actionItems.add(String.format("您通常在%s时段学习效率最高，可以充分利用这些时段", timeStr));
        }

        advice.setContent(content.toString());
        
        try {
            advice.setActionItems(new ObjectMapper().writeValueAsString(actionItems));
        } catch (Exception e) {
            log.error("序列化行动项失败", e);
        }

        // 准备据数据
        Map<String, Object> evidence = new HashMap<>();
        evidence.put("currentStreak", streak);
        evidence.put("mostActiveHours", activeHours);
        
        try {
            advice.setEvidenceData(new ObjectMapper().writeValueAsString(evidence));
        } catch (Exception e) {
            log.error("序列化依据数据失败", e);
        }

        return advice;
    }

    @Override
    public StudyAdvice generateAdviceFromEfficiency(Long studentId) {
        StudyAdvice advice = new StudyAdvice();
        advice.setStudentId(studentId);
        advice.setAdviceType("EFFICIENCY_IMPROVEMENT");
        advice.setPriority(2);
        advice.setCreateTime(LocalDateTime.now());
        advice.setUpdateTime(LocalDateTime.now());
        advice.setIsRead(0);
        advice.setIsImplemented(0);

        // 获取高峰低谷分析
        List<Integer> peakHours = studyPeakAnalysisService.getPeakHours(studentId);
        List<Integer> valleyHours = studyPeakAnalysisService.getValleyHours(studentId);
        double peakEfficiency = studyPeakAnalysisService.getPeakAverageEfficiency(studentId);
        double valleyEfficiency = studyPeakAnalysisService.getValleyAverageEfficiency(studentId);

        List<String> actionItems = new ArrayList<>();
        StringBuilder content = new StringBuilder();

        if (!peakHours.isEmpty() && !valleyHours.isEmpty()) {
            advice.setTitle("优化学习时间安排");
            
            String peakTimeStr = peakHours.stream()
                    .sorted()
                    .map(h -> String.format("%02d:00", h))
                    .collect(Collectors.joining("、"));
            String valleyTimeStr = valleyHours.stream()
                    .sorted()
                    .map(h -> String.format("%02d:00", h))
                    .collect(Collectors.joining("、"));

            content.append("根据您的学习效率分析，您在").append(peakTimeStr)
                    .append("时段的学习效率最高（平均效率：").append(String.format("%.1f", peakEfficiency))
                    .append("），而在").append(valleyTimeStr)
                    .append("时段的学习效率较低（平均效率：").append(String.format("%.1f", valleyEfficiency)).append("）。");

            actionItems.add(String.format("将重要的、需要高度专注的学习任务安排在%s时段", peakTimeStr));
            actionItems.add(String.format("在%s时段安排休息或简单的复习任务", valleyTimeStr));
            actionItems.add("尝试使用番茄工作法：25分钟专注学习 + 5分钟休息");
            actionItems.add("在低谷时段可以尝试散步、听音乐等方式恢复精力");

            advice.setExpectedBenefit("通过合理安排学习时间，提升整体学习效率");
        } else {
            // 通用效率建议
            advice.setTitle("提升学习效率");
            content.append("为了帮助您提升学习效率，这里有一些通用建议：");

            actionItems.add("选择一个安静、舒适的学习环境");
            actionItems.add("学习前准备好所有需要的材料，减少中断");
            actionItems.add("使用番茄工作法，保持专注");
            actionItems.add("定期休息，避免疲劳学习");
            actionItems.add("保持充足的睡眠和适量的运动");

            advice.setExpectedBenefit("建立良好的学习习惯，逐步提升学习效率");
        }

        advice.setContent(content.toString());

        try {
            advice.setActionItems(new ObjectMapper().writeValueAsString(actionItems));
        } catch (Exception e) {
            log.error("序列化行动项失败", e);
        }

        // 准备据数据
        Map<String, Object> evidence = new HashMap<>();
        evidence.put("peakHours", peakHours);
        evidence.put("valleyHours", valleyHours);
        evidence.put("peakEfficiency", peakEfficiency);
        evidence.put("valleyEfficiency", valleyEfficiency);

        try {
            advice.setEvidenceData(new ObjectMapper().writeValueAsString(evidence));
        } catch (Exception e) {
            log.error("序列化依据数据失败", e);
        }

        return advice;
    }

    @Override
    public StudyAdvice generateAdviceFromGoals(Long studentId) {
        StudyAdvice advice = new StudyAdvice();
        advice.setStudentId(studentId);
        advice.setAdviceType("GOAL_GUIDANCE");
        advice.setPriority(3);
        advice.setCreateTime(LocalDateTime.now());
        advice.setUpdateTime(LocalDateTime.now());
        advice.setIsRead(0);
        advice.setIsImplemented(0);

        // 查询学习目标
        LambdaQueryWrapper<StudyGoal> goalWrapper = new LambdaQueryWrapper<>();
        goalWrapper.eq(StudyGoal::getStudentId, studentId)
                .eq(StudyGoal::getIsActive, 1)
                .orderByDesc(StudyGoal::getStartDate);
        List<StudyGoal> goals = studyGoalMapper.selectList(goalWrapper);

        if (goals.isEmpty()) {
            advice.setTitle("设置学习目标");
            advice.setContent("您还没有设置学习目标，建议为自己设定一些学习目标，这将帮助您更好地规划学习。");
            
            List<String> actionItems = new ArrayList<>();
            actionItems.add("思考您的学习需求和期望");
            actionItems.add("设定一个明确的、可衡量的学习目标");
            actionItems.add("将大目标分解为小的、可实现的里程碑");
            actionItems.add("定期检查目标完成情况");

            try {
                advice.setActionItems(new ObjectMapper().writeValueAsString(actionItems));
            } catch (Exception e) {
                log.error("序列化行动项失败", e);
            }

            advice.setExpectedBenefit("通过设置目标，明确学习方向，提升学习动力");
            return advice;
        }

        // 分析目标完成情况
        StudyGoal latestGoal = goals.get(0);
        int targetValue = latestGoal.getTargetValue() != null ? latestGoal.getTargetValue() : 0;
        int currentValue = latestGoal.getCurrentValue() != null ? latestGoal.getCurrentValue() : 0;
        
        double progress = targetValue > 0 ? (double) currentValue / targetValue * 100 : 0;

        List<String> actionItems = new ArrayList<>();
        StringBuilder content = new StringBuilder();

        if (progress >= 100) {
            advice.setTitle("恭喜完成目标！");
            content.append("恭喜您完成了学习目标：")
                    .append(latestGoal.getDescription() != null ? latestGoal.getDescription() : "")
                    .append("。目标值：").append(targetValue)
                    .append("，实际完成：").append(currentValue).append("。");

            actionItems.add("庆祝您的成就，奖励一下自己");
            actionItems.add("回顾学习过程，总结经验");
            actionItems.add("设置新的学习目标，继续前进");
            actionItems.add("分享您的学习心得，激励他人");

            advice.setExpectedBenefit("保持学习动力，继续提升自我");
        } else if (progress >= 50) {
            advice.setTitle("继续向目标前进");
            content.append("您的学习目标完成进度：")
                    .append(String.format("%.1f", progress)).append("%")
                    .append("。目标值：").append(targetValue)
                    .append("，当前完成：").append(currentValue).append("。");

            actionItems.add("保持当前的学习节奏");
            actionItems.add("检查进度是否符合预期，必要时调整计划");
            actionItems.add("将剩余目标分解为更小的任务");
            actionItems.add("保持专注，避免拖延");

            advice.setExpectedBenefit("按计划完成学习目标");
        } else {
            advice.setTitle("加快目标进度");
            content.append("您的学习目标完成进度：")
                    .append(String.format("%.1f", progress)).append("%")
                    .append("。建议加快进度以确保按时完成目标。");

            actionItems.add("检查目标设定是否合理，必要时调整");
            actionItems.add("增加每天的学习时间");
            actionItems.add("优先处理与目标相关的学习任务");
            actionItems.add("寻求帮助或寻找学习伙伴");
            actionItems.add("设置中间检查点，定期评估进度");

            advice.setExpectedBenefit("提升学习进度，确保按时完成目标");
        }

        advice.setContent(content.toString());

        try {
            advice.setActionItems(new ObjectMapper().writeValueAsString(actionItems));
        } catch (Exception e) {
            log.error("序列化行动项失败", e);
        }

        // 准备据数据
        Map<String, Object> evidence = new HashMap<>();
        evidence.put("goalType", latestGoal.getGoalType());
        evidence.put("targetValue", targetValue);
        evidence.put("currentValue", currentValue);
        evidence.put("progressPercentage", progress);

        try {
            advice.setEvidenceData(new ObjectMapper().writeValueAsString(evidence));
        } catch (Exception e) {
            log.error("序列化依据数据失败", e);
        }

        return advice;
    }

    @Override
    public Map<String, Object> getAdviceStatistics(Long studentId) {
        Map<String, Object> statistics = new HashMap<>();

        // 未读建议数量
        List<StudyAdvice> unread = getUnreadAdvice(studentId);
        statistics.put("unreadCount", unread.size());

        // 按类型统计
        LambdaQueryWrapper<StudyAdvice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyAdvice::getStudentId, studentId);
        List<StudyAdvice> allAdvice = this.list(wrapper);

        Map<String, Long> typeCount = allAdvice.stream()
                .collect(Collectors.groupingBy(
                        StudyAdvice::getAdviceType,
                        Collectors.counting()
                ));
        statistics.put("typeDistribution", typeCount);

        // 已执行的建议数量
        long implementedCount = allAdvice.stream()
                .filter(a -> a.getIsImplemented() != null && a.getIsImplemented() == 1)
                .count();
        statistics.put("implementedCount", implementedCount);

        // 平均效果评分
        Double avgRating = allAdvice.stream()
                .filter(a -> a.getEffectRating() != null)
                .mapToInt(StudyAdvice::getEffectRating)
                .average()
                .orElse(0.0);
        statistics.put("averageEffectRating", avgRating);

        return statistics;
    }
}
