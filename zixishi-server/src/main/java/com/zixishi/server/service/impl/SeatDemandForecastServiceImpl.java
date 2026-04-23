package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zixishi.server.entity.*;
import com.zixishi.server.mapper.*;
import com.zixishi.server.service.SeatDemandForecastService;
import com.zixishi.server.service.SeatUsageStatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeatDemandForecastServiceImpl extends ServiceImpl<SeatDemandForecastMapper, SeatDemandForecast> implements SeatDemandForecastService {

    private final SeatDemandForecastMapper seatDemandForecastMapper;
    private final SeatUsageStatisticsMapper seatUsageStatisticsMapper;
    private final SeatMapper seatMapper;
    private final RoomMapper roomMapper;
    private final SeatUsageStatisticsService seatUsageStatisticsService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SeatDemandForecast forecastSeatDemand(Long seatId, LocalDate date) {
        Seat seat = seatMapper.selectById(seatId);
        if (seat == null) {
            return null;
        }

        int dayOfWeek = date.getDayOfWeek().getValue();
        boolean isWeekend = dayOfWeek >= 6;

        // 对每个小时进行预测
        for (int hour = 8; hour <= 22; hour++) {
            SeatDemandForecast forecast = new SeatDemandForecast();
            forecast.setForecastType("SEAT");
            forecast.setTargetId(seatId);
            forecast.setForecastDate(date);
            forecast.setForecastHour(hour);
            forecast.setDayOfWeek(dayOfWeek);
            forecast.setIsWeekend(isWeekend ? 1 : 0);
            forecast.setCreateTime(java.time.LocalDateTime.now());
            forecast.setUpdateTime(java.time.LocalDateTime.now());

            // 使用多种方法预测
            double tsForecast = forecastByTimeSeries(seatId, date, hour);
            double regForecast = forecastByRegression(seatId, date, hour);
            double ruleForecast = forecastByRules(seatId, date, hour);

            // 加权平均
            double finalForecast = tsForecast * 0.4 + regForecast * 0.3 + ruleForecast * 0.3;
            forecast.setPredictedDemand(Math.min(100.0, Math.max(0.0, finalForecast)));

            // 计算置信度（基于历史数据量）
            List<SeatUsageStatistics> historicalData = getHistoricalData(seatId, dayOfWeek, hour);
            int dataPoints = historicalData.size();
            double confidence = Math.min(1.0, dataPoints / 10.0) * 100;
            forecast.setConfidenceScore(confidence);

            forecast.setForecastModel("HYBRID");
            forecast.setHistoricalDataPoints(dataPoints);

            // 分析趋势
            String trend = analyzeTrend(historicalData);
            forecast.setTrendDirection(trend);

            // 季节性模式
            forecast.setSeasonalPattern(isWeekend ? "WEEKEND" : "WEEKDAY");

            this.save(forecast);
        }

        return getLatestForecast(seatId, date);
    }

    private SeatDemandForecast getLatestForecast(Long seatId, LocalDate date) {
        LambdaQueryWrapper<SeatDemandForecast> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SeatDemandForecast::getTargetId, seatId)
                .eq(SeatDemandForecast::getForecastType, "SEAT")
                .eq(SeatDemandForecast::getForecastDate, date)
                .orderByDesc(SeatDemandForecast::getCreateTime)
                .last("LIMIT 1");
        return this.getOne(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<SeatDemandForecast> forecastRoomDemand(Long roomId, LocalDate date) {
        Room room = roomMapper.selectById(roomId);
        if (room == null) {
            return new ArrayList<>();
        }

        // 获取该自习室的所有座位
        LambdaQueryWrapper<Seat> seatWrapper = new LambdaQueryWrapper<>();
        seatWrapper.eq(Seat::getRoomId, roomId);
        List<Seat> seats = seatMapper.selectList(seatWrapper);

        if (seats == null || seats.isEmpty()) {
            return new ArrayList<>();
        }

        // 预测每个座位的需求
        for (Seat seat : seats) {
            forecastSeatDemand(seat.getId(), date);
        }

        // 对每个小时计算自习室的总需求
        int dayOfWeek = date.getDayOfWeek().getValue();
        boolean isWeekend = dayOfWeek >= 6;

        for (int hour = 8; hour <= 22; hour++) {
            int finalHour = hour;
            List<SeatDemandForecast> seatForecasts = seats.stream()
                    .map(seat -> getSeatForecastByDate(seat.getId(), date))
                    .flatMap(List::stream)
                    .filter(f -> f.getForecastHour() != null && f.getForecastHour() == finalHour)
                    .collect(Collectors.toList());

            if (!seatForecasts.isEmpty()) {
                double avgDemand = seatForecasts.stream()
                        .mapToDouble(f -> f.getPredictedDemand() != null ? f.getPredictedDemand() : 0.0)
                        .average()
                        .orElse(0.0);

                double avgConfidence = seatForecasts.stream()
                        .mapToDouble(f -> f.getConfidenceScore() != null ? f.getConfidenceScore() : 0.0)
                        .average()
                        .orElse(0.0);

                SeatDemandForecast roomForecast = new SeatDemandForecast();
                roomForecast.setForecastType("ROOM");
                roomForecast.setTargetId(roomId);
                roomForecast.setForecastDate(date);
                roomForecast.setForecastHour(hour);
                roomForecast.setDayOfWeek(dayOfWeek);
                roomForecast.setIsWeekend(isWeekend ? 1 : 0);
                roomForecast.setPredictedDemand(avgDemand);
                roomForecast.setConfidenceScore(avgConfidence);
                roomForecast.setForecastModel("HYBRID");
                roomForecast.setHistoricalDataPoints(seatForecasts.size());
                roomForecast.setSeasonalPattern(isWeekend ? "WEEKEND" : "WEEKDAY");
                roomForecast.setCreateTime(java.time.LocalDateTime.now());
                roomForecast.setUpdateTime(java.time.LocalDateTime.now());

                this.save(roomForecast);
            }
        }

        return getRoomForecastByDate(roomId, date);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void forecastAllSeatsDemand(LocalDate date) {
        List<Seat> allSeats = seatMapper.selectList(null);
        
        if (allSeats == null || allSeats.isEmpty()) {
            log.info("没有找到座位，跳过预测");
            return;
        }

        int count = 0;
        for (Seat seat : allSeats) {
            forecastSeatDemand(seat.getId(), date);
            count++;
        }

        log.info("完成所有座位的需求预测，共处理 {} 个座位", count);
    }

    @Override
    public List<SeatDemandForecast> getSeatForecastByDate(Long seatId, LocalDate date) {
        return seatDemandForecastMapper.findSeatForecastByDate(seatId, date);
    }

    @Override
    public List<SeatDemandForecast> getRoomForecastByDate(Long roomId, LocalDate date) {
        return seatDemandForecastMapper.findRoomForecastByDate(roomId, date);
    }

    @Override
    public double forecastByTimeSeries(Long seatId, LocalDate date, int hour) {
        int dayOfWeek = date.getDayOfWeek().getValue();
        
        // 获取相同星期几的历史数据
        List<SeatUsageStatistics> historicalData = getHistoricalData(seatId, dayOfWeek, hour);
        
        if (historicalData.isEmpty()) {
            // 如果没有历史数据，使用最近的数据
            LambdaQueryWrapper<SeatUsageStatistics> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SeatUsageStatistics::getSeatId, seatId)
                    .eq(SeatUsageStatistics::getStatisticHour, hour)
                    .orderByDesc(SeatUsageStatistics::getStatisticDate)
                    .last("LIMIT 5");
            historicalData = seatUsageStatisticsMapper.selectList(wrapper);
        }

        if (historicalData.isEmpty()) {
            return 50.0; // 默认中等需求
        }

        // 简单的移动平均
        List<Double> usageScores = historicalData.stream()
                .map(s -> s.getUsageScore() != null ? s.getUsageScore() : 0.0)
                .collect(Collectors.toList());

        if (usageScores.isEmpty()) {
            return 50.0;
        }

        // 加权移动平均：越近的数据权重越高
        double weightedSum = 0.0;
        double weightSum = 0.0;
        
        for (int i = 0; i < usageScores.size(); i++) {
            double weight = Math.pow(0.8, usageScores.size() - 1 - i); // 指数衰减权重
            weightedSum += usageScores.get(i) * weight;
            weightSum += weight;
        }

        return weightSum > 0 ? weightedSum / weightSum : 50.0;
    }

    @Override
    public double forecastByRegression(Long seatId, LocalDate date, int hour) {
        int dayOfWeek = date.getDayOfWeek().getValue();
        
        // 获取历史数据
        List<SeatUsageStatistics> historicalData = getHistoricalData(seatId, dayOfWeek, hour);
        
        if (historicalData.size() < 3) {
            return 50.0; // 数据不足，返回默认值
        }

        // 简单的线性回归：基于日期趋势
        // 这里简化处理，使用加权平均并考虑趋势
        
        List<Double> usageScores = historicalData.stream()
                .sorted(Comparator.comparing(SeatUsageStatistics::getStatisticDate))
                .map(s -> s.getUsageScore() != null ? s.getUsageScore() : 0.0)
                .collect(Collectors.toList());

        if (usageScores.size() < 2) {
            return 50.0;
        }

        // 计算趋势斜率
        int n = usageScores.size();
        double sumX = 0.0, sumY = 0.0, sumXY = 0.0, sumX2 = 0.0;
        
        for (int i = 0; i < n; i++) {
            sumX += i;
            sumY += usageScores.get(i);
            sumXY += i * usageScores.get(i);
            sumX2 += i * i;
        }

        double slope = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);
        double intercept = (sumY - slope * sumX) / n;

        // 预测下一个值
        double prediction = slope * n + intercept;
        
        // 限制在合理范围内
        return Math.min(100.0, Math.max(0.0, prediction));
    }

    @Override
    public double forecastByRules(Long seatId, LocalDate date, int hour) {
        // 基于规则的预测
        double baseDemand = 50.0;

        // 1. 时段规则
        if (hour >= 8 && hour < 12) {
            baseDemand = 40.0; // 上午需求较低
        } else if (hour >= 14 && hour < 17) {
            baseDemand = 50.0; // 下午需求中等
        } else if (hour >= 19 && hour < 22) {
            baseDemand = 70.0; // 晚上需求较高
        }

        // 2. 周末规则
        int dayOfWeek = date.getDayOfWeek().getValue();
        if (dayOfWeek >= 6) {
            baseDemand += 15.0; // 周末需求增加
        }

        // 3. 高峰时段调整
        if (hour == 9 || hour == 10 || hour == 19 || hour == 20) {
            baseDemand += 10.0;
        }

        // 4. 结合历史平均
        double avgUsage = seatUsageStatisticsService.getAverageUsageRate(seatId, dayOfWeek, hour);
        if (avgUsage > 0) {
            baseDemand = baseDemand * 0.6 + avgUsage * 0.4;
        }

        return Math.min(100.0, Math.max(0.0, baseDemand));
    }

    @Override
    public List<SeatDemandForecast> getHighDemandForecasts(LocalDate date, int limit) {
        return seatDemandForecastMapper.findTopDemandByDate(date, limit);
    }

    @Override
    public Map<String, Object> analyzeForecastTrend(Long seatId, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> trend = new HashMap<>();

        List<SeatDemandForecast> forecasts = seatDemandForecastMapper.findByTargetAndDateRange(
                seatId, "SEAT", startDate, endDate);

        if (forecasts.isEmpty()) {
            trend.put("message", "暂无足够的预测数据");
            return trend;
        }

        // 按日期分组
        Map<LocalDate, List<SeatDemandForecast>> byDate = forecasts.stream()
                .collect(Collectors.groupingBy(SeatDemandForecast::getForecastDate));

        // 计算每天的平均需求
        List<Map.Entry<LocalDate, Double>> dailyAvg = byDate.entrySet().stream()
                .map(entry -> {
                    double avg = entry.getValue().stream()
                            .mapToDouble(f -> f.getPredictedDemand() != null ? f.getPredictedDemand() : 0.0)
                            .average()
                            .orElse(0.0);
                    return new AbstractMap.SimpleEntry<>(entry.getKey(), avg);
                })
                .sorted(Map.Entry.comparingByKey())
                .collect(Collectors.toList());

        trend.put("dailyAverageDemand", dailyAvg);

        // 分析趋势方向
        if (dailyAvg.size() >= 2) {
            double first = dailyAvg.get(0).getValue();
            double last = dailyAvg.get(dailyAvg.size() - 1).getValue();
            
            if (last > first * 1.1) {
                trend.put("trend", "上升");
            } else if (last < first * 0.9) {
                trend.put("trend", "下降");
            } else {
                trend.put("trend", "稳定");
            }
        }

        // 高峰时段分析
        Map<Integer, Double> hourAvg = forecasts.stream()
                .filter(f -> f.getForecastHour() != null)
                .collect(Collectors.groupingBy(
                        SeatDemandForecast::getForecastHour,
                        Collectors.averagingDouble(f -> f.getPredictedDemand() != null ? f.getPredictedDemand() : 0.0)
                ));

        List<Map.Entry<Integer, Double>> sortedHours = hourAvg.entrySet().stream()
                .sorted(Map.Entry.<Integer, Double>comparingByValue().reversed())
                .limit(3)
                .collect(Collectors.toList());

        trend.put("peakHours", sortedHours.stream().map(Map.Entry::getKey).collect(Collectors.toList()));

        return trend;
    }

    @Override
    public double evaluatePredictionAccuracy(Long seatId, LocalDate date) {
        // 获取该日期的预测
        List<SeatDemandForecast> forecasts = getSeatForecastByDate(seatId, date);
        
        if (forecasts.isEmpty()) {
            return -1.0; // 没有预测数据
        }

        // 获取实际统计数据
        LambdaQueryWrapper<SeatUsageStatistics> statsWrapper = new LambdaQueryWrapper<>();
        statsWrapper.eq(SeatUsageStatistics::getSeatId, seatId)
                .eq(SeatUsageStatistics::getStatisticDate, date);
        List<SeatUsageStatistics> actualStats = seatUsageStatisticsMapper.selectList(statsWrapper);

        if (actualStats.isEmpty()) {
            return -1.0; // 没有实际数据
        }

        // 计算每个小时的预测误差
        Map<Integer, Double> actualByHour = actualStats.stream()
                .filter(s -> s.getStatisticHour() != null)
                .collect(Collectors.toMap(
                        SeatUsageStatistics::getStatisticHour,
                        s -> s.getUsageScore() != null ? s.getUsageScore() : 0.0,
                        Double::sum
                ));

        Map<Integer, Double> predictedByHour = forecasts.stream()
                .filter(f -> f.getForecastHour() != null)
                .collect(Collectors.toMap(
                        SeatDemandForecast::getForecastHour,
                        f -> f.getPredictedDemand() != null ? f.getPredictedDemand() : 0.0,
                        Double::sum
                ));

        // 计算平均绝对百分比误差
        double totalError = 0.0;
        int count = 0;

        for (Map.Entry<Integer, Double> entry : actualByHour.entrySet()) {
            int hour = entry.getKey();
            double actual = entry.getValue();
            double predicted = predictedByHour.getOrDefault(hour, 0.0);

            if (actual > 0) {
                double percentageError = Math.abs(actual - predicted) / actual * 100;
                totalError += percentageError;
                count++;
            }
        }

        if (count == 0) {
            return -1.0;
        }

        // 准确率 = 100 - 平均误差
        double avgError = totalError / count;
        return Math.max(0.0, 100.0 - avgError);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateActualDemand(Long forecastId, double actualDemand) {
        SeatDemandForecast forecast = this.getById(forecastId);
        if (forecast == null) {
            return;
        }

        forecast.setActualDemand(actualDemand);
        
        // 计算预测误差
        if (forecast.getPredictedDemand() != null && forecast.getPredictedDemand() > 0) {
            double error = Math.abs(actualDemand - forecast.getPredictedDemand()) / forecast.getPredictedDemand() * 100;
            forecast.setPredictionError(error);
        }

        this.updateById(forecast);
    }

    /**
     * 获取历史数据
     */
    private List<SeatUsageStatistics> getHistoricalData(Long seatId, int dayOfWeek, int hour) {
        // 获取过去4周相同星期几相同时段的数据
        LambdaQueryWrapper<SeatUsageStatistics> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SeatUsageStatistics::getSeatId, seatId)
                .eq(SeatUsageStatistics::getDayOfWeek, dayOfWeek)
                .eq(SeatUsageStatistics::getStatisticHour, hour)
                .orderByDesc(SeatUsageStatistics::getStatisticDate)
                .last("LIMIT 4"); // 过去4周
        
        return seatUsageStatisticsMapper.selectList(wrapper);
    }

    /**
     * 分析趋势
     */
    private String analyzeTrend(List<SeatUsageStatistics> data) {
        if (data.size() < 3) {
            return "STABLE";
        }

        List<Double> sortedByDate = data.stream()
                .sorted(Comparator.comparing(SeatUsageStatistics::getStatisticDate))
                .map(s -> s.getUsageScore() != null ? s.getUsageScore() : 0.0)
                .collect(Collectors.toList());

        if (sortedByDate.size() < 2) {
            return "STABLE";
        }

        double firstHalfAvg = sortedByDate.subList(0, sortedByDate.size() / 2).stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);

        double secondHalfAvg = sortedByDate.subList(sortedByDate.size() / 2, sortedByDate.size()).stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);

        if (secondHalfAvg > firstHalfAvg * 1.1) {
            return "INCREASING";
        } else if (secondHalfAvg < firstHalfAvg * 0.9) {
            return "DECLINING";
        } else {
            return "STABLE";
        }
    }
}
