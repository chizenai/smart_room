package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.AchievementConfig;
import com.zixishi.server.entity.UserAchievement;

import java.util.List;
import java.util.Map;

public interface AchievementService extends IService<UserAchievement> {

    List<Map<String, Object>> getAchievementList(Long studentId);

    List<Map<String, Object>> getUnlockedAchievements(Long studentId);

    List<Map<String, Object>> getLockedAchievements(Long studentId);

    List<Map<String, Object>> getAchievementCategories(Long studentId);

    Map<String, Object> getAchievementProgress(Long achievementId, Long studentId);

    Map<String, Object> claimAchievementReward(Long achievementId, Long studentId);

    Map<String, Object> getAchievementStatistics(Long studentId);
}
