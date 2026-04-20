package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.StudyGoal;
import java.util.List;
import java.util.Map;

public interface StudyGoalService extends IService<StudyGoal> {
    
    List<StudyGoal> getActiveGoals(Long studentId);
    
    StudyGoal createGoal(StudyGoal goal);
    
    boolean updateGoal(Long id, StudyGoal goal);
    
    boolean deleteGoal(Long id);
    
    void updateGoalProgress(Long studentId);
    
    Map<String, Object> getGoalDetails(Long studentId);
    
    Map<String, Object> getGoalProgress(Long goalId);
    
    int checkAndUpdateAllGoalsProgress();
    
    int weeklyGoalSettlement();
    
    int monthlyGoalSettlement();
}
