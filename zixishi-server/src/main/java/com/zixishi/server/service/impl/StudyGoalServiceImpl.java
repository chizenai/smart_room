package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.*;
import com.zixishi.server.enums.PointsSource;
import com.zixishi.server.exception.BusinessException;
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
public class StudyGoalServiceImpl extends ServiceImpl<StudyGoalMapper, StudyGoal> implements StudyGoalService {

    private final StudyGoalMapper studyGoalMapper;
    private final GoalAchievementMapper goalAchievementMapper;
    private final StudyRecordMapper studyRecordMapper;
    private final PointsTransactionService pointsTransactionService;

    @Override
    public List<StudyGoal> getActiveGoals(Long studentId) {
        return studyGoalMapper.findActiveGoalsByStudentId(studentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StudyGoal createGoal(StudyGoal goal) {
        if (goal.getStartDate() == null) {
            goal.setStartDate(LocalDate.now());
        }
        if (goal.getIsActive() == null) {
            goal.setIsActive(1);
        }
        if (goal.getStatus() == null) {
            goal.setStatus(1);
        }
        if (goal.getCurrentValue() == null) {
            goal.setCurrentValue(0);
        }
        if (goal.getUnit() == null) {
            goal.setUnit("minutes");
        }
        
        goal.setCreateTime(LocalDateTime.now());
        goal.setUpdateTime(LocalDateTime.now());
        
        this.save(goal);
        log.info("创建学习目标：学生ID={}, 目标类型={}, 目标值={}", 
                goal.getStudentId(), goal.getGoalType(), goal.getTargetValue());
        return goal;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateGoal(Long id, StudyGoal goal) {
        StudyGoal existingGoal = this.getById(id);
        if (existingGoal == null) {
            throw new BusinessException("GOAL_NOT_FOUND", "学习目标不存在");
        }
        
        existingGoal.setTargetValue(goal.getTargetValue());
        existingGoal.setDescription(goal.getDescription());
        existingGoal.setEndDate(goal.getEndDate());
        existingGoal.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(existingGoal);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteGoal(Long id) {
        StudyGoal goal = this.getById(id);
        if (goal == null) {
            throw new BusinessException("GOAL_NOT_FOUND", "学习目标不存在");
        }
        
        goal.setIsActive(0);
        goal.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(goal);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGoalProgress(Long studentId) {
        LocalDate today = LocalDate.now();
        List<StudyGoal> goals = studyGoalMapper.findGoalsByStudentAndDate(studentId, today);
        
        for (StudyGoal goal : goals) {
            int currentValue = calculateCurrentValue(goal, studentId);
            
            goal.setCurrentValue(currentValue);
            goal.setUpdateTime(LocalDateTime.now());
            
            if (currentValue >= goal.getTargetValue() && goal.getStatus() == 1) {
                goal.setStatus(2);
                recordGoalAchievement(goal, studentId, currentValue, true);
                log.info("学习目标达成：学生ID={}, 目标ID={}, 目标类型={}", 
                        studentId, goal.getId(), goal.getGoalType());
            } else if (today.isAfter(goal.getEndDate()) && goal.getStatus() == 1) {
                goal.setStatus(3);
                recordGoalAchievement(goal, studentId, currentValue, false);
            }
            
            this.updateById(goal);
        }
    }

    private int calculateCurrentValue(StudyGoal goal, Long studentId) {
        String goalType = goal.getGoalType();
        LocalDate startDate = goal.getStartDate();
        LocalDate endDate = goal.getEndDate();
        
        switch (goalType) {
            case "DAILY_MINUTES":
                Map<String, Object> dailyStats = studyRecordMapper.getStudyStats(
                        studentId, LocalDate.now().toString(), LocalDate.now().toString());
                return dailyStats != null && dailyStats.get("totalMinutes") != null 
                        ? ((Number) dailyStats.get("totalMinutes")).intValue() : 0;
                
            case "WEEKLY_MINUTES":
            case "MONTHLY_MINUTES":
                Map<String, Object> periodStats = studyRecordMapper.getStudyStats(
                        studentId, startDate.toString(), endDate.toString());
                return periodStats != null && periodStats.get("totalMinutes") != null 
                        ? ((Number) periodStats.get("totalMinutes")).intValue() : 0;
                
            case "WEEKLY_DAYS":
                List<Map<String, Object>> dailyRecords = studyRecordMapper.getDailyStudyRecords(
                        studentId, startDate.toString(), endDate.toString());
                return dailyRecords != null ? (int) dailyRecords.stream()
                        .filter(r -> r.get("totalMinutes") != null && 
                                ((Number) r.get("totalMinutes")).intValue() > 0)
                        .count() : 0;
                
            default:
                return 0;
        }
    }

    private void recordGoalAchievement(StudyGoal goal, Long studentId, int currentValue, boolean isAchieved) {
        GoalAchievement achievement = new GoalAchievement();
        achievement.setGoalId(goal.getId());
        achievement.setStudentId(studentId);
        achievement.setAchievementDate(LocalDate.now());
        achievement.setAchievementValue(currentValue);
        achievement.setIsAchieved(isAchieved ? 1 : 0);
        achievement.setBonusPointsAwarded(0);
        
        int bonusPoints = calculateBonusPoints(goal, isAchieved);
        achievement.setBonusPointsValue(bonusPoints);
        achievement.setCreateTime(LocalDateTime.now());
        
        goalAchievementMapper.insert(achievement);
        
        if (isAchieved && bonusPoints > 0) {
            awardBonusPoints(achievement.getId(), studentId, bonusPoints, goal);
        }
    }

    private int calculateBonusPoints(StudyGoal goal, boolean isAchieved) {
        if (!isAchieved) return 0;
        
        String goalType = goal.getGoalType();
        switch (goalType) {
            case "DAILY_MINUTES":
                return PointsSource.GOAL_ACHIEVEMENT.getPoints();
            case "WEEKLY_MINUTES":
            case "WEEKLY_DAYS":
                return PointsSource.WEEKLY_GOAL_COMPLETE.getPoints();
            case "MONTHLY_MINUTES":
                return PointsSource.MONTHLY_GOAL_COMPLETE.getPoints();
            default:
                return PointsSource.GOAL_ACHIEVEMENT.getPoints();
        }
    }

    private void awardBonusPoints(Long achievementId, Long studentId, int points, StudyGoal goal) {
        try {
            PointsSource source = getPointsSource(goal.getGoalType());
            pointsTransactionService.addPoints(studentId, source, achievementId);
            
            GoalAchievement achievement = goalAchievementMapper.selectById(achievementId);
            if (achievement != null) {
                achievement.setBonusPointsAwarded(1);
                goalAchievementMapper.updateById(achievement);
            }
            
            log.info("学习目标达成奖励积分：学生ID={}, 成就ID={}, 积分={}", studentId, achievementId, points);
        } catch (Exception e) {
            log.error("奖励积分失败：学生ID={}, 成就ID={}", studentId, achievementId, e);
        }
    }

    private PointsSource getPointsSource(String goalType) {
        switch (goalType) {
            case "WEEKLY_MINUTES":
            case "WEEKLY_DAYS":
                return PointsSource.WEEKLY_GOAL_COMPLETE;
            case "MONTHLY_MINUTES":
                return PointsSource.MONTHLY_GOAL_COMPLETE;
            default:
                return PointsSource.GOAL_ACHIEVEMENT;
        }
    }

    @Override
    public Map<String, Object> getGoalDetails(Long studentId) {
        List<Map<String, Object>> goalDetails = studyGoalMapper.findGoalDetailsByStudentId(studentId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("goals", goalDetails);
        
        int activeCount = 0;
        int completedCount = 0;
        int expiredCount = 0;
        
        for (Map<String, Object> detail : goalDetails) {
            Number statusNum = (Number) detail.get("status");
            Integer status = statusNum != null ? statusNum.intValue() : null;
            if (status != null) {
                switch (status) {
                    case 1: activeCount++; break;
                    case 2: completedCount++; break;
                    case 3: expiredCount++; break;
                }
            }
        }
        
        result.put("activeCount", activeCount);
        result.put("completedCount", completedCount);
        result.put("expiredCount", expiredCount);
        
        return result;
    }

    @Override
    public Map<String, Object> getGoalProgress(Long goalId) {
        StudyGoal goal = this.getById(goalId);
        if (goal == null) {
            throw new BusinessException("GOAL_NOT_FOUND", "学习目标不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("goal", goal);
        
        int currentValue = goal.getCurrentValue() != null ? goal.getCurrentValue() : 0;
        int targetValue = goal.getTargetValue() != null ? goal.getTargetValue() : 0;
        double progress = targetValue > 0 ? (double) currentValue / targetValue * 100 : 0;
        
        result.put("progress", Math.min(100, Math.round(progress * 10) / 10.0));
        result.put("remainingValue", Math.max(0, targetValue - currentValue));
        result.put("isCompleted", currentValue >= targetValue);
        
        List<GoalAchievement> achievements = goalAchievementMapper.findByGoalId(goalId);
        result.put("achievements", achievements);
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int checkAndUpdateAllGoalsProgress() {
        LocalDate today = LocalDate.now();
        
        List<StudyGoal> activeGoals = studyGoalMapper.findAllActiveGoals(today);
        
        int updatedCount = 0;
        for (StudyGoal goal : activeGoals) {
            try {
                int currentValue = calculateCurrentValue(goal, goal.getStudentId());
                
                goal.setCurrentValue(currentValue);
                goal.setUpdateTime(LocalDateTime.now());
                
                if (currentValue >= goal.getTargetValue() && goal.getStatus() == 1) {
                    goal.setStatus(2);
                    recordGoalAchievement(goal, goal.getStudentId(), currentValue, true);
                    log.info("学习目标自动达成：学生ID={}, 目标ID={}, 目标类型={}", 
                            goal.getStudentId(), goal.getId(), goal.getGoalType());
                } else if (today.isAfter(goal.getEndDate()) && goal.getStatus() == 1) {
                    goal.setStatus(3);
                    recordGoalAchievement(goal, goal.getStudentId(), currentValue, false);
                    log.info("学习目标过期：学生ID={}, 目标ID={}, 目标类型={}", 
                            goal.getStudentId(), goal.getId(), goal.getGoalType());
                }
                
                this.updateById(goal);
                updatedCount++;
                
            } catch (Exception e) {
                log.error("更新目标进度失败：目标ID={}", goal.getId(), e);
            }
        }
        
        return updatedCount;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int weeklyGoalSettlement() {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(7);
        
        List<StudyGoal> weekGoals = studyGoalMapper.findGoalsByTypeAndDateRange(
                "WEEKLY_DAYS", weekStart, today);
        weekGoals.addAll(studyGoalMapper.findGoalsByTypeAndDateRange(
                "WEEKLY_MINUTES", weekStart, today));
        
        int completedCount = 0;
        for (StudyGoal goal : weekGoals) {
            try {
                int currentValue = calculateCurrentValue(goal, goal.getStudentId());
                goal.setCurrentValue(currentValue);
                goal.setUpdateTime(LocalDateTime.now());
                
                if (currentValue >= goal.getTargetValue() && goal.getStatus() == 1) {
                    goal.setStatus(2);
                    recordGoalAchievement(goal, goal.getStudentId(), currentValue, true);
                    completedCount++;
                    log.info("周目标达成结算：学生ID={}, 目标ID={}", 
                            goal.getStudentId(), goal.getId());
                } else if (today.isAfter(goal.getEndDate()) && goal.getStatus() == 1) {
                    goal.setStatus(3);
                    recordGoalAchievement(goal, goal.getStudentId(), currentValue, false);
                }
                
                this.updateById(goal);
                
            } catch (Exception e) {
                log.error("周目标结算失败：目标ID={}", goal.getId(), e);
            }
        }
        
        return completedCount;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int monthlyGoalSettlement() {
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.minusDays(30);
        
        List<StudyGoal> monthGoals = studyGoalMapper.findGoalsByTypeAndDateRange(
                "MONTHLY_MINUTES", monthStart, today);
        
        int completedCount = 0;
        for (StudyGoal goal : monthGoals) {
            try {
                int currentValue = calculateCurrentValue(goal, goal.getStudentId());
                goal.setCurrentValue(currentValue);
                goal.setUpdateTime(LocalDateTime.now());
                
                if (currentValue >= goal.getTargetValue() && goal.getStatus() == 1) {
                    goal.setStatus(2);
                    recordGoalAchievement(goal, goal.getStudentId(), currentValue, true);
                    completedCount++;
                    log.info("月目标达成结算：学生ID={}, 目标ID={}", 
                            goal.getStudentId(), goal.getId());
                } else if (today.isAfter(goal.getEndDate()) && goal.getStatus() == 1) {
                    goal.setStatus(3);
                    recordGoalAchievement(goal, goal.getStudentId(), currentValue, false);
                }
                
                this.updateById(goal);
                
            } catch (Exception e) {
                log.error("月目标结算失败：目标ID={}", goal.getId(), e);
            }
        }
        
        return completedCount;
    }
}
