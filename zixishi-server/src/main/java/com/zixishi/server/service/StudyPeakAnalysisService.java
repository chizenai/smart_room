package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.StudyPeakAnalysis;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StudyPeakAnalysisService extends IService<StudyPeakAnalysis> {

    /**
     * 分析学习效率高峰期和低谷期
     * @param studentId 学生ID
     * @param period 分析周期：DAILY, WEEKLY, MONTHLY
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 高峰低谷分析结果
     */
    StudyPeakAnalysis analyzePeakAndValley(Long studentId, String period, LocalDate startDate, LocalDate endDate);

    /**
     * 获取高峰时段
     * @param studentId 学生ID
     * @return 高峰时段小时列表
     */
    List<Integer> getPeakHours(Long studentId);

    /**
     * 获取低谷时段
     * @param studentId 学生ID
     * @return 低谷时段小时列表
     */
    List<Integer> getValleyHours(Long studentId);

    /**
     * 计算效率方差（表示学习稳定性）
     * @param studentId 学生ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 效率方差
     */
    double calculateEfficiencyVariance(Long studentId, LocalDate startDate, LocalDate endDate);

    /**
     * 获取高峰时段的平均效率
     * @param studentId 学生ID
     * @return 平均效率
     */
    double getPeakAverageEfficiency(Long studentId);

    /**
     * 获取低谷时段的平均效率
     * @param studentId 学生ID
     * @return 平均效率
     */
    double getValleyAverageEfficiency(Long studentId);

    /**
     * 基于高峰低谷生成学习建议
     * @param studentId 学生ID
     * @return 建议列表
     */
    List<String> generatePeakValleyRecommendations(Long studentId);

    /**
     * 获取最新的高峰低谷分析
     * @param studentId 学生ID
     * @param period 分析周期
     * @return 分析结果
     */
    StudyPeakAnalysis getLatestAnalysis(Long studentId, String period);
}
