package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.GoalAchievement;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface GoalAchievementService extends IService<GoalAchievement> {
    
    List<GoalAchievement> getByGoalId(Long goalId);
    
    List<Map<String, Object>> getAchievementHistory(Long studentId, LocalDate startDate, LocalDate endDate);
    
    Map<String, Object> getAchievementSummary(Long studentId, LocalDate startDate, LocalDate endDate);
    
    boolean recordAchievement(GoalAchievement achievement);
    
    void awardBonusPoints(Long achievementId);
}
