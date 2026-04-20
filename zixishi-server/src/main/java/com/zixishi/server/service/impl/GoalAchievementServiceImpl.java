package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.GoalAchievement;
import com.zixishi.server.mapper.GoalAchievementMapper;
import com.zixishi.server.service.GoalAchievementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoalAchievementServiceImpl extends ServiceImpl<GoalAchievementMapper, GoalAchievement> implements GoalAchievementService {

    private final GoalAchievementMapper goalAchievementMapper;

    @Override
    public List<GoalAchievement> getByGoalId(Long goalId) {
        return goalAchievementMapper.findByGoalId(goalId);
    }

    @Override
    public List<Map<String, Object>> getAchievementHistory(Long studentId, LocalDate startDate, LocalDate endDate) {
        return goalAchievementMapper.findAchievementHistory(studentId, startDate, endDate);
    }

    @Override
    public Map<String, Object> getAchievementSummary(Long studentId, LocalDate startDate, LocalDate endDate) {
        return goalAchievementMapper.getAchievementSummary(studentId, startDate, endDate);
    }

    @Override
    public boolean recordAchievement(GoalAchievement achievement) {
        return this.save(achievement);
    }

    @Override
    public void awardBonusPoints(Long achievementId) {
        // 已在StudyGoalServiceImpl中实现，这里保留接口兼容
        log.info("奖励积分操作已在StudyGoalServiceImpl中处理，成就ID={}", achievementId);
    }
}
