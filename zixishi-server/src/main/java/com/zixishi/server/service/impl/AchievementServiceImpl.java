package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.*;
import com.zixishi.server.enums.PointsType;
import com.zixishi.server.exception.BusinessException;
import com.zixishi.server.mapper.*;
import com.zixishi.server.service.AchievementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AchievementServiceImpl extends ServiceImpl<UserAchievementMapper, UserAchievement> implements AchievementService {

    private final AchievementConfigMapper achievementConfigMapper;
    private final UserAchievementMapper userAchievementMapper;
    private final StudentMapper studentMapper;
    private final PointsTransactionMapper transactionMapper;
    private final StudyRecordMapper studyRecordMapper;
    private final DailyCheckinMapper dailyCheckinMapper;
    private final StudyPostMapper studyPostMapper;
    private final UserFollowMapper userFollowMapper;
    private final StudyGroupMapper studyGroupMapper;

    @Override
    public List<Map<String, Object>> getAchievementList(Long studentId) {
        List<AchievementConfig> configs = achievementConfigMapper.findActiveAll();
        return buildAchievementResponse(studentId, configs);
    }

    @Override
    public List<Map<String, Object>> getUnlockedAchievements(Long studentId) {
        List<UserAchievement> userAchievements = userAchievementMapper.findUnlockedByStudentId(studentId);
        List<Long> unlockedIds = new ArrayList<>();
        for (UserAchievement ua : userAchievements) {
            unlockedIds.add(ua.getAchievementId());
        }

        if (unlockedIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<AchievementConfig> configs = achievementConfigMapper.selectList(
            new LambdaQueryWrapper<AchievementConfig>()
                .in(AchievementConfig::getId, unlockedIds)
                .eq(AchievementConfig::getIsActive, 1)
                .orderByAsc(AchievementConfig::getSortOrder)
        );

        return buildAchievementResponse(studentId, configs);
    }

    @Override
    public List<Map<String, Object>> getLockedAchievements(Long studentId) {
        List<UserAchievement> userAchievements = userAchievementMapper.findByStudentId(studentId);
        List<Long> unlockedIds = new ArrayList<>();
        for (UserAchievement ua : userAchievements) {
            if (ua.getIsUnlocked() != null && ua.getIsUnlocked() == 1) {
                unlockedIds.add(ua.getAchievementId());
            }
        }

        LambdaQueryWrapper<AchievementConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AchievementConfig::getIsActive, 1);
        if (!unlockedIds.isEmpty()) {
            wrapper.notIn(AchievementConfig::getId, unlockedIds);
        }
        wrapper.orderByAsc(AchievementConfig::getSortOrder);

        List<AchievementConfig> configs = achievementConfigMapper.selectList(wrapper);
        return buildAchievementResponse(studentId, configs);
    }

    private List<Map<String, Object>> buildAchievementResponse(Long studentId, List<AchievementConfig> configs) {
        List<Map<String, Object>> result = new ArrayList<>();

        for (AchievementConfig config : configs) {
            Map<String, Object> achievementMap = new HashMap<>();
            achievementMap.put("achievementId", config.getId());
            achievementMap.put("achievementCode", config.getAchievementCode());
            achievementMap.put("achievementName", config.getAchievementName());
            achievementMap.put("achievementDescription", config.getAchievementDescription());
            achievementMap.put("achievementCategory", config.getAchievementCategory());
            achievementMap.put("level", config.getLevel());
            achievementMap.put("points", config.getPoints());
            achievementMap.put("icon", config.getIcon());
            achievementMap.put("badgeColor", config.getBadgeColor() != null ? config.getBadgeColor() : "#FFD700");
            achievementMap.put("conditionType", config.getConditionType());
            achievementMap.put("conditionTarget", config.getConditionTarget());
            achievementMap.put("conditionField", config.getConditionField());
            achievementMap.put("parentAchievementId", config.getParentAchievementId());
            achievementMap.put("sortOrder", config.getSortOrder());
            achievementMap.put("isSecret", config.getIsSecret() != null && config.getIsSecret() == 1);

            UserAchievement record = findOrCreateRecord(studentId, config);
            updateAchievementProgress(studentId, config, record);

            achievementMap.put("currentProgress", record.getCurrentProgress() != null ? record.getCurrentProgress() : 0);
            achievementMap.put("targetProgress", record.getTargetProgress() != null ? record.getTargetProgress() : config.getConditionTarget());
            achievementMap.put("isUnlocked", record.getIsUnlocked() != null && record.getIsUnlocked() == 1);
            achievementMap.put("unlockTime", record.getUnlockTime());
            achievementMap.put("isClaimed", record.getIsClaimed() != null && record.getIsClaimed() == 1);
            achievementMap.put("claimTime", record.getClaimTime());
            achievementMap.put("pointsEarned", record.getPointsEarned() != null ? record.getPointsEarned() : 0);

            result.add(achievementMap);
        }

        return result;
    }

    private UserAchievement findOrCreateRecord(Long studentId, AchievementConfig config) {
        UserAchievement record = userAchievementMapper.findByStudentAndAchievement(studentId, config.getId());

        if (record == null) {
            record = new UserAchievement();
            record.setStudentId(studentId);
            record.setAchievementId(config.getId());
            record.setAchievementCode(config.getAchievementCode());
            record.setCurrentProgress(0);
            record.setTargetProgress(config.getConditionTarget());
            record.setIsUnlocked(0);
            record.setIsClaimed(0);
            record.setCreateTime(LocalDateTime.now());
            record.setUpdateTime(LocalDateTime.now());
            userAchievementMapper.insert(record);
        }

        return record;
    }

    private void updateAchievementProgress(Long studentId, AchievementConfig config, UserAchievement record) {
        int currentProgress = calculateCurrentProgress(studentId, config);
        record.setCurrentProgress(currentProgress);

        int target = config.getConditionTarget() != null ? config.getConditionTarget() : 1;
        if (currentProgress >= target && (record.getIsUnlocked() == null || record.getIsUnlocked() == 0)) {
            record.setIsUnlocked(1);
            record.setUnlockTime(LocalDateTime.now());
        }

        record.setUpdateTime(LocalDateTime.now());
        userAchievementMapper.updateById(record);
    }

    private int calculateCurrentProgress(Long studentId, AchievementConfig config) {
        String conditionField = config.getConditionField();
        if (conditionField == null) {
            return 0;
        }

        switch (conditionField) {
            case "study_minutes":
                return calculateStudyMinutes(studentId);
            case "checkin_streak":
                return calculateCheckinStreak(studentId);
            case "post_count":
                return calculatePostCount(studentId);
            case "following_count":
                return calculateFollowingCount(studentId);
            case "group_created_count":
                return calculateGroupCreatedCount(studentId);
            default:
                return 0;
        }
    }

    private int calculateStudyMinutes(Long studentId) {
        LambdaQueryWrapper<StudyRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyRecord::getStudentId, studentId);
        List<StudyRecord> records = studyRecordMapper.selectList(wrapper);
        
        int totalMinutes = 0;
        for (StudyRecord record : records) {
            if (record.getTotalMinutes() != null) {
                totalMinutes += record.getTotalMinutes();
            }
        }
        return totalMinutes;
    }

    private int calculateCheckinStreak(Long studentId) {
        LambdaQueryWrapper<DailyCheckin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DailyCheckin::getStudentId, studentId)
               .orderByDesc(DailyCheckin::getCheckinDate);
        List<DailyCheckin> checkins = dailyCheckinMapper.selectList(wrapper);
        
        if (checkins.isEmpty()) {
            return 0;
        }

        int streak = 0;
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.LocalDate expectedDate = today;

        for (DailyCheckin checkin : checkins) {
            if (checkin.getCheckinDate() != null && checkin.getCheckinDate().equals(expectedDate)) {
                streak++;
                expectedDate = expectedDate.minusDays(1);
            } else if (streak > 0) {
                break;
            }
        }

        return streak;
    }

    private int calculatePostCount(Long studentId) {
        LambdaQueryWrapper<StudyPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyPost::getStudentId, studentId);
        return Math.toIntExact(studyPostMapper.selectCount(wrapper));
    }

    private int calculateFollowingCount(Long studentId) {
        LambdaQueryWrapper<UserFollow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFollow::getFollowerId, studentId);
        return Math.toIntExact(userFollowMapper.selectCount(wrapper));
    }

    private int calculateGroupCreatedCount(Long studentId) {
        LambdaQueryWrapper<StudyGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyGroup::getCreatorId, studentId);
        return Math.toIntExact(studyGroupMapper.selectCount(wrapper));
    }

    @Override
    public List<Map<String, Object>> getAchievementCategories(Long studentId) {
        List<Map<String, Object>> categories = new ArrayList<>();
        
        String[] categoryNames = {"STUDY", "SOCIAL", "COLLECTION"};
        String[] displayNames = {"学习", "社交", "收藏"};
        
        for (int i = 0; i < categoryNames.length; i++) {
            List<AchievementConfig> configs = achievementConfigMapper.findByCategory(categoryNames[i]);
            List<UserAchievement> userAchievements = userAchievementMapper.findByStudentId(studentId);
            
            int total = configs.size();
            int unlocked = 0;
            
            for (UserAchievement ua : userAchievements) {
                if (ua.getIsUnlocked() != null && ua.getIsUnlocked() == 1) {
                    for (AchievementConfig config : configs) {
                        if (config.getId().equals(ua.getAchievementId())) {
                            unlocked++;
                            break;
                        }
                    }
                }
            }
            
            Map<String, Object> category = new HashMap<>();
            category.put("code", categoryNames[i]);
            category.put("name", displayNames[i]);
            category.put("total", total);
            category.put("unlocked", unlocked);
            categories.add(category);
        }
        
        return categories;
    }

    @Override
    public Map<String, Object> getAchievementProgress(Long achievementId, Long studentId) {
        AchievementConfig config = achievementConfigMapper.selectById(achievementId);
        if (config == null) {
            throw new BusinessException("ACHIEVEMENT_NOT_FOUND", "成就不存在");
        }

        UserAchievement record = findOrCreateRecord(studentId, config);
        updateAchievementProgress(studentId, config, record);

        Map<String, Object> result = new HashMap<>();
        result.put("achievementId", achievementId);
        result.put("achievementCode", config.getAchievementCode());
        result.put("currentProgress", record.getCurrentProgress() != null ? record.getCurrentProgress() : 0);
        result.put("targetProgress", config.getConditionTarget());
        result.put("isUnlocked", record.getIsUnlocked() != null && record.getIsUnlocked() == 1);
        result.put("isClaimed", record.getIsClaimed() != null && record.getIsClaimed() == 1);
        result.put("progressPercentage", calculateProgressPercentage(record, config));

        return result;
    }

    private int calculateProgressPercentage(UserAchievement record, AchievementConfig config) {
        int current = record.getCurrentProgress() != null ? record.getCurrentProgress() : 0;
        int target = config.getConditionTarget() != null ? config.getConditionTarget() : 1;
        if (target == 0) return 0;
        return Math.min((current * 100) / target, 100);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> claimAchievementReward(Long achievementId, Long studentId) {
        AchievementConfig config = achievementConfigMapper.selectById(achievementId);
        if (config == null) {
            throw new BusinessException("ACHIEVEMENT_NOT_FOUND", "成就不存在");
        }

        UserAchievement record = userAchievementMapper.findByStudentAndAchievement(studentId, achievementId);
        if (record == null) {
            throw new BusinessException("ACHIEVEMENT_NOT_STARTED", "成就未开始");
        }

        if (record.getIsUnlocked() == null || record.getIsUnlocked() == 0) {
            throw new BusinessException("ACHIEVEMENT_NOT_UNLOCKED", "成就尚未解锁");
        }

        if (record.getIsClaimed() != null && record.getIsClaimed() == 1) {
            throw new BusinessException("REWARD_ALREADY_CLAIMED", "奖励已领取");
        }

        int points = config.getPoints() != null ? config.getPoints() : 0;
        record.setIsClaimed(1);
        record.setClaimTime(LocalDateTime.now());
        record.setPointsEarned(points);
        record.setUpdateTime(LocalDateTime.now());
        userAchievementMapper.updateById(record);

        if (points > 0) {
            addPointsTransaction(studentId, points, "解锁成就：" + config.getAchievementName());
        }

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("points", points);
        result.put("message", "领取成功，获得 " + points + " 积分");

        log.info("成就奖励领取成功：学生ID={}, 成就ID={}, 积分={}", studentId, achievementId, points);
        return result;
    }

    private void addPointsTransaction(Long studentId, int points, String description) {
        var student = studentMapper.selectById(studentId);
        if (student == null) {
            throw new BusinessException("STUDENT_NOT_FOUND", "学生不存在");
        }

        int currentPoints = student.getStudyPoints() != null ? student.getStudyPoints() : 0;
        int newBalance = currentPoints + points;

        PointsTransaction transaction = new PointsTransaction();
        transaction.setStudentId(studentId);
        transaction.setType(PointsType.INCOME.getCode());
        transaction.setPoints(points);
        transaction.setBalance(newBalance);
        transaction.setDescription(description);
        transaction.setSource("ACHIEVEMENT");
        transaction.setCreateTime(LocalDateTime.now());
        transactionMapper.insert(transaction);

        student.setStudyPoints(newBalance);
        studentMapper.updateById(student);
    }

    @Override
    public Map<String, Object> getAchievementStatistics(Long studentId) {
        List<AchievementConfig> allConfigs = achievementConfigMapper.findActiveAll();
        List<UserAchievement> userAchievements = userAchievementMapper.findByStudentId(studentId);

        int total = allConfigs.size();
        int unlocked = 0;
        int claimed = 0;
        int totalPoints = 0;

        for (UserAchievement ua : userAchievements) {
            if (ua.getIsUnlocked() != null && ua.getIsUnlocked() == 1) {
                unlocked++;
            }
            if (ua.getIsClaimed() != null && ua.getIsClaimed() == 1) {
                claimed++;
                if (ua.getPointsEarned() != null) {
                    totalPoints += ua.getPointsEarned();
                }
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("unlocked", unlocked);
        result.put("locked", total - unlocked);
        result.put("claimed", claimed);
        result.put("totalPoints", totalPoints);
        result.put("progressRate", total > 0 ? (unlocked * 100) / total : 0);

        return result;
    }
}
