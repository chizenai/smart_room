package com.zixishi.server.task;

import com.zixishi.server.service.StudyGoalService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class StudyGoalCheckTask {

    private final StudyGoalService studyGoalService;

    @Scheduled(cron = "0 0 2 * * ?")
    public void checkDailyGoals() {
        try {
            log.info("开始执行每日学习目标检查任务...");
            
            int updatedCount = studyGoalService.checkAndUpdateAllGoalsProgress();
            
            log.info("每日学习目标检查任务完成，更新了 {} 个目标的进度", updatedCount);
            
        } catch (Exception e) {
            log.error("执行每日学习目标检查任务时发生异常", e);
        }
    }

    @Scheduled(cron = "0 0 1 * * MON")
    public void checkWeeklyGoals() {
        try {
            log.info("开始执行每周学习目标结算任务...");
            
            int completedCount = studyGoalService.weeklyGoalSettlement();
            
            log.info("每周学习目标结算任务完成，完成 {} 个周目标", completedCount);
            
        } catch (Exception e) {
            log.error("执行每周学习目标结算任务时发生异常", e);
        }
    }

    @Scheduled(cron = "0 0 1 1 * ?")
    public void checkMonthlyGoals() {
        try {
            log.info("开始执行每月学习目标结算任务...");
            
            int completedCount = studyGoalService.monthlyGoalSettlement();
            
            log.info("每月学习目标结算任务完成，完成 {} 个月目标", completedCount);
            
        } catch (Exception e) {
            log.error("执行每月学习目标结算任务时发生异常", e);
        }
    }
}
