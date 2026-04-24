package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.PointsTaskConfig;
import com.zixishi.server.entity.PointsTaskRecord;
import com.zixishi.server.entity.PointsTransaction;
import com.zixishi.server.enums.PointsSource;
import com.zixishi.server.enums.PointsType;
import com.zixishi.server.exception.BusinessException;
import com.zixishi.server.mapper.PointsTaskConfigMapper;
import com.zixishi.server.mapper.PointsTaskRecordMapper;
import com.zixishi.server.mapper.PointsTransactionMapper;
import com.zixishi.server.mapper.StudentMapper;
import com.zixishi.server.service.PointsTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PointsTaskServiceImpl extends ServiceImpl<PointsTaskRecordMapper, PointsTaskRecord> implements PointsTaskService {

    private final PointsTaskConfigMapper taskConfigMapper;
    private final PointsTaskRecordMapper taskRecordMapper;
    private final PointsTransactionMapper transactionMapper;
    private final StudentMapper studentMapper;

    @Override
    public List<Map<String, Object>> getTaskList(Long studentId, String taskType) {
        List<PointsTaskConfig> configs;
        if (taskType != null && !taskType.isEmpty()) {
            configs = taskConfigMapper.findActiveByType(taskType);
        } else {
            configs = taskConfigMapper.selectList(
                new LambdaQueryWrapper<PointsTaskConfig>()
                    .eq(PointsTaskConfig::getIsActive, 1)
                    .orderByAsc(PointsTaskConfig::getSortOrder)
            );
        }

        return buildTaskResponse(studentId, configs);
    }

    @Override
    public List<Map<String, Object>> getDailyTasks(Long studentId) {
        List<PointsTaskConfig> configs = taskConfigMapper.findActiveByType("DAILY");
        return buildTaskResponse(studentId, configs);
    }

    @Override
    public List<Map<String, Object>> getAchievementTasks(Long studentId) {
        List<PointsTaskConfig> configs = taskConfigMapper.findActiveByType("ACHIEVEMENT");
        return buildTaskResponse(studentId, configs);
    }

    private List<Map<String, Object>> buildTaskResponse(Long studentId, List<PointsTaskConfig> configs) {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (PointsTaskConfig config : configs) {
            Map<String, Object> taskMap = new HashMap<>();
            taskMap.put("taskId", config.getId());
            taskMap.put("taskCode", config.getTaskCode());
            taskMap.put("taskName", config.getTaskName());
            taskMap.put("taskDescription", config.getTaskDescription());
            taskMap.put("taskType", config.getTaskType());
            taskMap.put("taskCategory", config.getTaskCategory());
            taskMap.put("points", config.getPoints());
            taskMap.put("targetCount", config.getTargetCount());
            taskMap.put("icon", config.getIcon());
            taskMap.put("sortOrder", config.getSortOrder());

            PointsTaskRecord record = findOrCreateRecord(studentId, config, today);
            taskMap.put("currentCount", record.getCurrentCount() != null ? record.getCurrentCount() : 0);
            taskMap.put("isCompleted", record.getIsCompleted() != null && record.getIsCompleted() == 1);
            taskMap.put("isClaimed", record.getIsClaimed() != null && record.getIsClaimed() == 1);
            taskMap.put("completeTime", record.getCompleteTime());
            taskMap.put("claimTime", record.getClaimTime());
            taskMap.put("pointsEarned", record.getPointsEarned() != null ? record.getPointsEarned() : 0);

            result.add(taskMap);
        }

        return result;
    }

    private PointsTaskRecord findOrCreateRecord(Long studentId, PointsTaskConfig config, LocalDate date) {
        LocalDate periodDate = determinePeriodDate(config, date);
        
        PointsTaskRecord record = taskRecordMapper.findByStudentTaskAndDate(
            studentId, config.getId(), periodDate
        );

        if (record == null) {
            record = new PointsTaskRecord();
            record.setStudentId(studentId);
            record.setTaskId(config.getId());
            record.setTaskCode(config.getTaskCode());
            record.setTaskType(config.getTaskType());
            record.setCurrentCount(0);
            record.setTargetCount(config.getTargetCount());
            record.setIsCompleted(0);
            record.setIsClaimed(0);
            record.setPeriodDate(periodDate);
            record.setCreateTime(LocalDateTime.now());
            record.setUpdateTime(LocalDateTime.now());
            taskRecordMapper.insert(record);
        }

        return record;
    }

    private LocalDate determinePeriodDate(PointsTaskConfig config, LocalDate date) {
        String resetType = config.getResetType();
        if (resetType == null) {
            return null;
        }
        switch (resetType) {
            case "DAILY":
                return date;
            case "WEEKLY":
                return date.minusDays(date.getDayOfWeek().getValue() - 1);
            case "MONTHLY":
                return date.withDayOfMonth(1);
            default:
                return date;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> claimTaskReward(Long taskId, Long studentId) {
        PointsTaskConfig config = taskConfigMapper.selectById(taskId);
        if (config == null) {
            throw new BusinessException("TASK_NOT_FOUND", "任务不存在");
        }

        LocalDate today = LocalDate.now();
        PointsTaskRecord record = findOrCreateRecord(studentId, config, today);

        if (record.getIsCompleted() == null || record.getIsCompleted() == 0) {
            throw new BusinessException("TASK_NOT_COMPLETED", "任务尚未完成");
        }

        if (record.getIsClaimed() != null && record.getIsClaimed() == 1) {
            throw new BusinessException("REWARD_ALREADY_CLAIMED", "奖励已领取");
        }

        int points = config.getPoints();
        record.setIsClaimed(1);
        record.setClaimTime(LocalDateTime.now());
        record.setPointsEarned(points);
        record.setUpdateTime(LocalDateTime.now());
        taskRecordMapper.updateById(record);

        addPointsTransaction(studentId, points, "完成任务：" + config.getTaskName());

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("points", points);
        result.put("message", "领取成功，获得 " + points + " 积分");

        log.info("任务奖励领取成功：学生ID={}, 任务ID={}, 积分={}", studentId, taskId, points);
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
        transaction.setSource("TASK");
        transaction.setCreateTime(LocalDateTime.now());
        transactionMapper.insert(transaction);

        student.setStudyPoints(newBalance);
        studentMapper.updateById(student);
    }

    @Override
    public Map<String, Object> getTaskProgress(Long taskId, Long studentId) {
        PointsTaskConfig config = taskConfigMapper.selectById(taskId);
        if (config == null) {
            throw new BusinessException("TASK_NOT_FOUND", "任务不存在");
        }

        LocalDate today = LocalDate.now();
        PointsTaskRecord record = findOrCreateRecord(studentId, config, today);

        Map<String, Object> result = new HashMap<>();
        result.put("taskId", taskId);
        result.put("taskCode", config.getTaskCode());
        result.put("currentCount", record.getCurrentCount() != null ? record.getCurrentCount() : 0);
        result.put("targetCount", config.getTargetCount());
        result.put("isCompleted", record.getIsCompleted() != null && record.getIsCompleted() == 1);
        result.put("isClaimed", record.getIsClaimed() != null && record.getIsClaimed() == 1);
        result.put("progressPercentage", calculateProgressPercentage(record, config));

        return result;
    }

    private int calculateProgressPercentage(PointsTaskRecord record, PointsTaskConfig config) {
        int current = record.getCurrentCount() != null ? record.getCurrentCount() : 0;
        int target = config.getTargetCount() != null ? config.getTargetCount() : 1;
        if (target == 0) return 0;
        return Math.min((current * 100) / target, 100);
    }

    @Override
    public Map<String, Object> getTaskStatistics(Long studentId) {
        LocalDate today = LocalDate.now();
        
        List<PointsTaskConfig> dailyConfigs = taskConfigMapper.findActiveByType("DAILY");
        List<PointsTaskConfig> achievementConfigs = taskConfigMapper.findActiveByType("ACHIEVEMENT");

        int dailyCompleted = 0;
        int dailyTotal = dailyConfigs.size();
        int dailyClaimedPoints = 0;

        for (PointsTaskConfig config : dailyConfigs) {
            PointsTaskRecord record = findOrCreateRecord(studentId, config, today);
            if (record.getIsCompleted() != null && record.getIsCompleted() == 1) {
                dailyCompleted++;
            }
            if (record.getIsClaimed() != null && record.getIsClaimed() == 1 && record.getPointsEarned() != null) {
                dailyClaimedPoints += record.getPointsEarned();
            }
        }

        int achievementUnlocked = 0;
        int achievementTotal = achievementConfigs.size();

        for (PointsTaskConfig config : achievementConfigs) {
            PointsTaskRecord record = findOrCreateRecord(studentId, config, today);
            if (record.getIsCompleted() != null && record.getIsCompleted() == 1) {
                achievementUnlocked++;
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("todayTasks", Map.of("completed", dailyCompleted, "total", dailyTotal));
        result.put("todayPoints", dailyClaimedPoints);
        result.put("achievements", Map.of("unlocked", achievementUnlocked, "total", achievementTotal));

        return result;
    }
}
