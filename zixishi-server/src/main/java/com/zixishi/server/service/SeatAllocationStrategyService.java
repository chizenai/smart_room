package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.SeatAllocationStrategy;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface SeatAllocationStrategyService extends IService<SeatAllocationStrategy> {

    /**
     * 获取当前激活的策略
     * @return 策略列表
     */
    List<SeatAllocationStrategy> getActiveStrategies();

    /**
     * 获取适用于特定自习室的策略
     * @param roomId 自习室ID
     * @return 策略列表
     */
    List<SeatAllocationStrategy> getStrategiesForRoom(Long roomId);

    /**
     * 根据预测需求确定应执行的动作
     * @param roomId 自习室ID
     * @param date 日期
     * @param hour 小时
     * @param predictedDemand 预测需求量
     * @return 应执行的动作
     */
    String determineActionByDemand(Long roomId, LocalDate date, int hour, double predictedDemand);

    /**
     * 应用座位分配策略
     * @param roomId 自习室ID
     * @param date 日期
     * @param hour 小时
     * @return 应用结果
     */
    Map<String, Object> applyAllocationStrategy(Long roomId, LocalDate date, int hour);

    /**
     * 创建新的分配策略
     * @param strategy 策略
     * @return 是否成功
     */
    boolean createStrategy(SeatAllocationStrategy strategy);

    /**
     * 更新策略
     * @param strategy 策略
     * @return 是否成功
     */
    boolean updateStrategy(SeatAllocationStrategy strategy);

    /**
     * 激活/停用策略
     * @param strategyId 策略ID
     * @param isActive 是否激活
     * @return 是否成功
     */
    boolean toggleStrategy(Long strategyId, boolean isActive);

    /**
     * 获取当前预约限制
     * @param roomId 自习室ID
     * @param studentId 学生ID
     * @return 限制数量
     */
    int getCurrentReservationLimit(Long roomId, Long studentId);

    /**
     * 获取可提前预订天数
     * @param roomId 自习室ID
     * @return 天数
     */
    int getAdvanceBookingDays(Long roomId);

    /**
     * 获取自动释放超时分钟数
     * @param roomId 自习室ID
     * @return 分钟数
     */
    int getAutoReleaseMinutes(Long roomId);

    /**
     * 评估策略效果
     * @param strategyId 策略ID
     * @return 效果评分
     */
    double evaluateStrategyEffectiveness(Long strategyId);

    /**
     * 根据预测需求动态调整策略参数
     * @param roomId 自习室ID
     * @param date 日期
     */
    void adjustStrategyParameters(Long roomId, LocalDate date);

    /**
     * 获取策略使用统计
     * @return 统计结果
     */
    Map<String, Object> getStrategyUsageStatistics();
}
