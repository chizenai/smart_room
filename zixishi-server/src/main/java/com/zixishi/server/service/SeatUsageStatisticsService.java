package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.SeatUsageStatistics;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface SeatUsageStatisticsService extends IService<SeatUsageStatistics> {

    /**
     * 统计座位使用情况
     * @param seatId 座位ID
     * @param date 日期
     */
    void calculateAndSaveStatistics(Long seatId, LocalDate date);

    /**
     * 批量统计所有座位的使用情况
     * @param date 日期
     */
    void calculateAllSeatsStatistics(LocalDate date);

    /**
     * 获取座位的历史使用统计
     * @param seatId 座位ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计列表
     */
    List<SeatUsageStatistics> getSeatHistoryStatistics(Long seatId, LocalDate startDate, LocalDate endDate);

    /**
     * 获取自习室的历史使用统计
     * @param roomId 自习室ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计列表
     */
    List<SeatUsageStatistics> getRoomHistoryStatistics(Long roomId, LocalDate startDate, LocalDate endDate);

    /**
     * 分析座位使用规律
     * @param seatId 座位ID
     * @return 分析结果
     */
    Map<String, Object> analyzeSeatUsagePattern(Long seatId);

    /**
     * 分析自习室使用规律
     * @param roomId 自习室ID
     * @return 分析结果
     */
    Map<String, Object> analyzeRoomUsagePattern(Long roomId);

    /**
     * 获取平均使用率
     * @param seatId 座位ID
     * @param dayOfWeek 星期几（1-7）
     * @param hour 小时
     * @return 平均使用率
     */
    double getAverageUsageRate(Long seatId, int dayOfWeek, int hour);

    /**
     * 获取高峰时段
     * @param seatId 座位ID
     * @return 高峰时段小时列表
     */
    List<Integer> getPeakUsageHours(Long seatId);

    /**
     * 获取低谷时段
     * @param seatId 座位ID
     * @return 低谷时段小时列表
     */
    List<Integer> getValleyUsageHours(Long seatId);

    /**
     * 分析周末与工作日的使用差异
     * @param seatId 座位ID
     * @return 分析结果
     */
    Map<String, Object> analyzeWeekdayWeekendDifference(Long seatId);
}
