package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.StudyAdvice;

import java.util.List;

public interface StudyAdviceService extends IService<StudyAdvice> {

    /**
     * 生成个性化学习建议
     * @param studentId 学生ID
     * @return 生成的学习建议列表
     */
    List<StudyAdvice> generatePersonalizedAdvice(Long studentId);

    /**
     * 获取未读的学习建议
     * @param studentId 学生ID
     * @return 未读建议列表
     */
    List<StudyAdvice> getUnreadAdvice(Long studentId);

    /**
     * 获取最近的学习建议
     * @param studentId 学生ID
     * @param limit 数量限制
     * @return 建议列表
     */
    List<StudyAdvice> getRecentAdvice(Long studentId, int limit);

    /**
     * 标记建议为已读
     * @param adviceId 建议ID
     * @return 是否成功
     */
    boolean markAsRead(Long adviceId);

    /**
     * 标记建议为已执行
     * @param adviceId 建议ID
     * @return 是否成功
     */
    boolean markAsImplemented(Long adviceId);

    /**
     * 提交建议反馈
     * @param adviceId 建议ID
     * @param rating 效果评分（1-5）
     * @param feedback 反馈内容
     * @return 是否成功
     */
    boolean submitFeedback(Long adviceId, Integer rating, String feedback);

    /**
     * 基于学习模式生成建议
     * @param studentId 学生ID
     * @return 建议
     */
    StudyAdvice generateAdviceFromPattern(Long studentId);

    /**
     * 基于效率分析生成建议
     * @param studentId 学生ID
     * @return 建议
     */
    StudyAdvice generateAdviceFromEfficiency(Long studentId);

    /**
     * 基于目标生成建议
     * @param studentId 学生ID
     * @return 建议
     */
    StudyAdvice generateAdviceFromGoals(Long studentId);

    /**
     * 获取所有建议类型的统计
     * @param studentId 学生ID
     * @return 统计结果
     */
    java.util.Map<String, Object> getAdviceStatistics(Long studentId);
}
