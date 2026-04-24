package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.PointsTaskConfig;
import com.zixishi.server.entity.PointsTaskRecord;

import java.util.List;
import java.util.Map;

public interface PointsTaskService extends IService<PointsTaskRecord> {

    List<Map<String, Object>> getTaskList(Long studentId, String taskType);

    List<Map<String, Object>> getDailyTasks(Long studentId);

    List<Map<String, Object>> getAchievementTasks(Long studentId);

    Map<String, Object> claimTaskReward(Long taskId, Long studentId);

    Map<String, Object> getTaskProgress(Long taskId, Long studentId);

    Map<String, Object> getTaskStatistics(Long studentId);
}
