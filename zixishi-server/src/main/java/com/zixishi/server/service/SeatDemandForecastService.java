package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.SeatDemandForecast;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface SeatDemandForecastService extends IService<SeatDemandForecast> {

    /**
     * 预测座位需求
     * @param seatId 座位ID
     * @param date 预测日期
     * @return 预测结果
     */
    SeatDemandForecast forecastSeatDemand(Long seatId, LocalDate date);

    /**
     * 预测自习室需求
     * @param roomId 自习室ID
     * @param date 预测日期
     * @return 预测结果列表
     */
    List<SeatDemandForecast> forecastRoomDemand(Long roomId, LocalDate date);

    /**
     * 批量预测所有座位需求
     * @param date 预测日期
     */
    void forecastAllSeatsDemand(LocalDate date);

    /**
     * 获取座位的预测需求
     * @param seatId 座位ID
     * @param date 日期
     * @return 预测结果列表（按小时）
     */
    List<SeatDemandForecast> getSeatForecastByDate(Long seatId, LocalDate date);

    /**
     * 获取自习室的预测需求
     * @param roomId 自习室ID
     * @param date 日期
     * @return 预测结果列表（按小时）
     */
    List<SeatDemandForecast> getRoomForecastByDate(Long roomId, LocalDate date);

    /**
     * 基于时间序列预测
     * @param seatId 座位ID
     * @param date 预测日期
     * @param hour 预测小时
     * @return 预测需求量
     */
    double forecastByTimeSeries(Long seatId, LocalDate date, int hour);

    /**
     * 基于回归模型预测
     * @param seatId 座位ID
     * @param date 预测日期
     * @param hour 预测小时
     * @return 预测需求量
     */
    double forecastByRegression(Long seatId, LocalDate date, int hour);

    /**
     * 基于规则预测
     * @param seatId 座位ID
     * @param date 预测日期
     * @param hour 预测小时
     * @return 预测需求量
     */
    double forecastByRules(Long seatId, LocalDate date, int hour);

    /**
     * 获取高需求预测
     * @param date 日期
     * @param limit 数量限制
     * @return 高需求预测列表
     */
    List<SeatDemandForecast> getHighDemandForecasts(LocalDate date, int limit);

    /**
     * 分析预测趋势
     * @param seatId 座位ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 趋势分析结果
     */
    Map<String, Object> analyzeForecastTrend(Long seatId, LocalDate startDate, LocalDate endDate);

    /**
     * 评估预测准确率
     * @param seatId 座位ID
     * @param date 日期
     * @return 准确率
     */
    double evaluatePredictionAccuracy(Long seatId, LocalDate date);

    /**
     * 更新实际需求量（用于事后评估）
     * @param forecastId 预测ID
     * @param actualDemand 实际需求量
     */
    void updateActualDemand(Long forecastId, double actualDemand);
}
