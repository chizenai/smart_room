package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.StudyPattern;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StudyPatternService extends IService<StudyPattern> {

    /**
     * 分析用户的学习模式
     * @param studentId 学生ID
     * @param patternType 模式类型：DAILY, WEEKLY, MONTHLY
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 学习模式分析结果
     */
    StudyPattern analyzeStudyPattern(Long studentId, String patternType, LocalDate startDate, LocalDate endDate);

    /**
     * 获取用户的学习模式历史
     * @param studentId 学生ID
     * @param limit 记录数量
     * @return 学习模式列表
     */
    List<StudyPattern> getStudyPatternHistory(Long studentId, int limit);

    /**
     * 分析用户的学习习惯
     * @param studentId 学生ID
     * @return 学习习惯分析结果
     */
    Map<String, Object> analyzeStudyHabits(Long studentId);

    /**
     * 计算学习连续天数
     * @param studentId 学生ID
     * @return 连续学习天数
     */
    int calculateStudyStreak(Long studentId);

    /**
     * 获取最活跃的学习时段
     * @param studentId 学生ID
     * @return 最活跃的小时列表
     */
    List<Integer> getMostActiveHours(Long studentId);

    /**
     * 获取最活跃的星期几
     * @param studentId 学生ID
     * @return 最活跃的星期几名称
     */
    String getMostActiveDayOfWeek(Long studentId);

    /**
     * 生成学习模式洞察
     * @param studentId 学生ID
     * @return 洞察列表
     */
    List<String> generatePatternInsights(Long studentId);
}
