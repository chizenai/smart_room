package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.*;
import com.zixishi.server.mapper.*;
import com.zixishi.server.service.SeatAllocationStrategyService;
import com.zixishi.server.service.SeatDemandForecastService;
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
public class SeatAllocationStrategyServiceImpl extends ServiceImpl<SeatAllocationStrategyMapper, SeatAllocationStrategy> implements SeatAllocationStrategyService {

    private final SeatAllocationStrategyMapper seatAllocationStrategyMapper;
    private final SeatDemandForecastService seatDemandForecastService;
    private final SeatMapper seatMapper;
    private final ReservationMapper reservationMapper;

    // 默认策略参数
    private static final int DEFAULT_LOW_THRESHOLD = 30;
    private static final int DEFAULT_MEDIUM_THRESHOLD = 60;
    private static final int DEFAULT_HIGH_THRESHOLD = 85;
    private static final int DEFAULT_RESERVATION_LIMIT = 1;
    private static final int DEFAULT_ADVANCE_BOOKING_DAYS = 7;
    private static final int DEFAULT_AUTO_RELEASE_MINUTES = 15;

    @Override
    public List<SeatAllocationStrategy> getActiveStrategies() {
        return seatAllocationStrategyMapper.findActiveStrategies();
    }

    @Override
    public List<SeatAllocationStrategy> getStrategiesForRoom(Long roomId) {
        List<SeatAllocationStrategy> roomStrategies = seatAllocationStrategyMapper.findByRoomId(roomId);
        
        if (roomStrategies.isEmpty()) {
            // 如果没有自习室特定策略，返回全局策略
            return getActiveStrategies().stream()
                    .filter(s -> s.getRoomId() == null)
                    .collect(Collectors.toList());
        }
        
        return roomStrategies;
    }

    @Override
    public String determineActionByDemand(Long roomId, LocalDate date, int hour, double predictedDemand) {
        List<SeatAllocationStrategy> strategies = getStrategiesForRoom(roomId);
        
        if (strategies.isEmpty()) {
            // 使用默认逻辑
            if (predictedDemand >= DEFAULT_HIGH_THRESHOLD) {
                return "DYNAMIC_ALLOCATION";
            } else if (predictedDemand >= DEFAULT_MEDIUM_THRESHOLD) {
                return "INCREASE_AVAILABILITY";
            } else {
                return "MAINTAIN_NORMAL";
            }
        }

        // 找到优先级最高的策略
        SeatAllocationStrategy bestStrategy = strategies.stream()
                .max(Comparator.comparing(s -> s.getPriority() != null ? s.getPriority() : 1))
                .orElse(null);

        if (bestStrategy == null) {
            return "MAINTAIN_NORMAL";
        }

        int lowThreshold = bestStrategy.getDemandThresholdLow() != null ? bestStrategy.getDemandThresholdLow() : DEFAULT_LOW_THRESHOLD;
        int mediumThreshold = bestStrategy.getDemandThresholdMedium() != null ? bestStrategy.getDemandThresholdMedium() : DEFAULT_MEDIUM_THRESHOLD;
        int highThreshold = bestStrategy.getDemandThresholdHigh() != null ? bestStrategy.getDemandThresholdHigh() : DEFAULT_HIGH_THRESHOLD;

        if (predictedDemand >= highThreshold) {
            return bestStrategy.getHighDemandAction() != null ? bestStrategy.getHighDemandAction() : "DYNAMIC_ALLOCATION";
        } else if (predictedDemand >= mediumThreshold) {
            return bestStrategy.getMediumDemandAction() != null ? bestStrategy.getMediumDemandAction() : "INCREASE_AVAILABILITY";
        } else if (predictedDemand >= lowThreshold) {
            return bestStrategy.getLowDemandAction() != null ? bestStrategy.getLowDemandAction() : "MAINTAIN_NORMAL";
        } else {
            return bestStrategy.getLowDemandAction() != null ? bestStrategy.getLowDemandAction() : "MAINTAIN_NORMAL";
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> applyAllocationStrategy(Long roomId, LocalDate date, int hour) {
        Map<String, Object> result = new HashMap<>();

        // 获取预测需求
        List<SeatDemandForecast> forecasts = seatDemandForecastService.getRoomForecastByDate(roomId, date);
        
        if (forecasts.isEmpty()) {
            result.put("status", "NO_FORECAST_DATA");
            result.put("message", "没有找到预测数据，使用默认策略");
            return result;
        }

        // 找到对应小时的预测
        SeatDemandForecast hourForecast = forecasts.stream()
                .filter(f -> f.getForecastHour() != null && f.getForecastHour() == hour)
                .findFirst()
                .orElse(null);

        if (hourForecast == null) {
            result.put("status", "NO_HOUR_FORECAST");
            result.put("message", "没有找到该时段的预测数据");
            return result;
        }

        double predictedDemand = hourForecast.getPredictedDemand() != null ? hourForecast.getPredictedDemand() : 50.0;

        // 确定应执行的动作
        String action = determineActionByDemand(roomId, date, hour, predictedDemand);

        result.put("predictedDemand", predictedDemand);
        result.put("action", action);
        result.put("confidence", hourForecast.getConfidenceScore());

        // 根据动作执行不同的策略
        switch (action) {
            case "DYNAMIC_ALLOCATION":
                result.put("strategy", "动态分配策略");
                result.put("description", "需求高涨，启用动态座位分配");
                result.put("reservationLimit", Math.max(1, getCurrentReservationLimit(roomId, null) - 0));
                result.put("advanceBookingDays", Math.max(1, getAdvanceBookingDays(roomId) - 0));
                result.put("autoReleaseMinutes", Math.max(5, getAutoReleaseMinutes(roomId) - 5));
                break;
                
            case "INCREASE_AVAILABILITY":
                result.put("strategy", "增加可用性策略");
                result.put("description", "需求中等，适当增加座位可用性");
                result.put("reservationLimit", getCurrentReservationLimit(roomId, null));
                result.put("advanceBookingDays", getAdvanceBookingDays(roomId));
                result.put("autoReleaseMinutes", getAutoReleaseMinutes(roomId));
                break;
                
            case "MAINTAIN_NORMAL":
            default:
                result.put("strategy", "正常策略");
                result.put("description", "需求较低，维持正常座位分配");
                result.put("reservationLimit", getCurrentReservationLimit(roomId, null));
                result.put("advanceBookingDays", getAdvanceBookingDays(roomId));
                result.put("autoReleaseMinutes", getAutoReleaseMinutes(roomId));
                break;
        }

        // 记录策略应用
        log.info("应用座位分配策略: roomId={}, date={}, hour={}, action={}, demand={}",
                roomId, date, hour, action, predictedDemand);

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createStrategy(SeatAllocationStrategy strategy) {
        if (strategy.getCreateTime() == null) {
            strategy.setCreateTime(java.time.LocalDateTime.now());
        }
        if (strategy.getUpdateTime() == null) {
            strategy.setUpdateTime(java.time.LocalDateTime.now());
        }
        if (strategy.getIsActive() == null) {
            strategy.setIsActive(1);
        }
        if (strategy.getPriority() == null) {
            strategy.setPriority(1);
        }
        
        return this.save(strategy);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStrategy(SeatAllocationStrategy strategy) {
        strategy.setUpdateTime(java.time.LocalDateTime.now());
        return this.updateById(strategy);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleStrategy(Long strategyId, boolean isActive) {
        SeatAllocationStrategy strategy = this.getById(strategyId);
        if (strategy == null) {
            return false;
        }
        strategy.setIsActive(isActive ? 1 : 0);
        strategy.setUpdateTime(java.time.LocalDateTime.now());
        return this.updateById(strategy);
    }

    @Override
    public int getCurrentReservationLimit(Long roomId, Long studentId) {
        List<SeatAllocationStrategy> strategies = getStrategiesForRoom(roomId);
        
        if (strategies.isEmpty()) {
            return DEFAULT_RESERVATION_LIMIT;
        }

        // 找到优先级最高的策略
        SeatAllocationStrategy bestStrategy = strategies.stream()
                .max(Comparator.comparing(s -> s.getPriority() != null ? s.getPriority() : 1))
                .orElse(null);

        if (bestStrategy == null || bestStrategy.getReservationLimitPerUser() == null) {
            return DEFAULT_RESERVATION_LIMIT;
        }

        return bestStrategy.getReservationLimitPerUser();
    }

    @Override
    public int getAdvanceBookingDays(Long roomId) {
        List<SeatAllocationStrategy> strategies = getStrategiesForRoom(roomId);
        
        if (strategies.isEmpty()) {
            return DEFAULT_ADVANCE_BOOKING_DAYS;
        }

        SeatAllocationStrategy bestStrategy = strategies.stream()
                .max(Comparator.comparing(s -> s.getPriority() != null ? s.getPriority() : 1))
                .orElse(null);

        if (bestStrategy == null || bestStrategy.getAdvanceBookingDays() == null) {
            return DEFAULT_ADVANCE_BOOKING_DAYS;
        }

        return bestStrategy.getAdvanceBookingDays();
    }

    @Override
    public int getAutoReleaseMinutes(Long roomId) {
        List<SeatAllocationStrategy> strategies = getStrategiesForRoom(roomId);
        
        if (strategies.isEmpty()) {
            return DEFAULT_AUTO_RELEASE_MINUTES;
        }

        SeatAllocationStrategy bestStrategy = strategies.stream()
                .max(Comparator.comparing(s -> s.getPriority() != null ? s.getPriority() : 1))
                .orElse(null);

        if (bestStrategy == null || bestStrategy.getAutoReleaseMinutes() == null) {
            return DEFAULT_AUTO_RELEASE_MINUTES;
        }

        return bestStrategy.getAutoReleaseMinutes();
    }

    @Override
    public double evaluateStrategyEffectiveness(Long strategyId) {
        SeatAllocationStrategy strategy = this.getById(strategyId);
        if (strategy == null) {
            return 0.0;
        }

        // 简单的效果评估：基于使用次数和配置的效果评分
        int usageCount = strategy.getUsageCount() != null ? strategy.getUsageCount() : 0;
        double effectScore = strategy.getEffectivenessScore() != null ? strategy.getEffectivenessScore() : 50.0;

        // 如果使用次数超过10次，效果评分更有意义
        if (usageCount >= 10) {
            return effectScore;
        } else {
            // 使用次数不足，降低置信度
            return effectScore * (usageCount / 10.0);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjustStrategyParameters(Long roomId, LocalDate date) {
        // 获取预测需求
        List<SeatDemandForecast> forecasts = seatDemandForecastService.getRoomForecastByDate(roomId, date);
        
        if (forecasts.isEmpty()) {
            return;
        }

        // 计算平均需求
        double avgDemand = forecasts.stream()
                .mapToDouble(f -> f.getPredictedDemand() != null ? f.getPredictedDemand() : 50.0)
                .average()
                .orElse(50.0);

        // 获取当前策略
        List<SeatAllocationStrategy> strategies = getStrategiesForRoom(roomId);
        
        for (SeatAllocationStrategy strategy : strategies) {
            boolean needsUpdate = false;

            // 根据需求调整阈值
            if (avgDemand > 80) {
                // 高需求时期，降低阈值
                if (strategy.getDemandThresholdLow() == null || strategy.getDemandThresholdLow() > 20) {
                    strategy.setDemandThresholdLow(20);
                    needsUpdate = true;
                }
                if (strategy.getDemandThresholdMedium() == null || strategy.getDemandThresholdMedium() > 40) {
                    strategy.setDemandThresholdMedium(40);
                    needsUpdate = true;
                }
                if (strategy.getDemandThresholdHigh() == null || strategy.getDemandThresholdHigh() > 70) {
                    strategy.setDemandThresholdHigh(70);
                    needsUpdate = true;
                }
                
                // 缩短自动释放时间
                if (strategy.getAutoReleaseMinutes() == null || strategy.getAutoReleaseMinutes() > 10) {
                    strategy.setAutoReleaseMinutes(10);
                    needsUpdate = true;
                }
            } else if (avgDemand < 30) {
                // 低需求时期，提高阈值
                if (strategy.getDemandThresholdLow() == null || strategy.getDemandThresholdLow() < 40) {
                    strategy.setDemandThresholdLow(40);
                    needsUpdate = true;
                }
                if (strategy.getDemandThresholdMedium() == null || strategy.getDemandThresholdMedium() < 70) {
                    strategy.setDemandThresholdMedium(70);
                    needsUpdate = true;
                }
                if (strategy.getDemandThresholdHigh() == null || strategy.getDemandThresholdHigh() < 90) {
                    strategy.setDemandThresholdHigh(90);
                    needsUpdate = true;
                }
                
                // 延长自动释放时间
                if (strategy.getAutoReleaseMinutes() == null || strategy.getAutoReleaseMinutes() < 20) {
                    strategy.setAutoReleaseMinutes(20);
                    needsUpdate = true;
                }
            }

            if (needsUpdate) {
                strategy.setUpdateTime(java.time.LocalDateTime.now());
                this.updateById(strategy);
                log.info("调整策略参数: strategyId={}, avgDemand={}", strategy.getId(), avgDemand);
            }
        }
    }

    @Override
    public Map<String, Object> getStrategyUsageStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // 获取所有策略
        List<SeatAllocationStrategy> allStrategies = this.list();

        if (allStrategies.isEmpty()) {
            stats.put("message", "暂无策略数据");
            return stats;
        }

        // 统计活跃策略数量
        long activeCount = allStrategies.stream()
                .filter(s -> s.getIsActive() != null && s.getIsActive() == 1)
                .count();
        stats.put("activeStrategyCount", activeCount);

        // 统计总策略数量
        stats.put("totalStrategyCount", allStrategies.size());

        // 按类型统计
        Map<String, Long> typeCount = allStrategies.stream()
                .filter(s -> s.getStrategyType() != null)
                .collect(Collectors.groupingBy(
                        SeatAllocationStrategy::getStrategyType,
                        Collectors.counting()
                ));
        stats.put("typeDistribution", typeCount);

        // 平均效果评分
        double avgEffectiveness = allStrategies.stream()
                .mapToDouble(s -> s.getEffectivenessScore() != null ? s.getEffectivenessScore() : 0.0)
                .average()
                .orElse(0.0);
        stats.put("averageEffectivenessScore", avgEffectiveness);

        // 总使用次数
        int totalUsage = allStrategies.stream()
                .mapToInt(s -> s.getUsageCount() != null ? s.getUsageCount() : 0)
                .sum();
        stats.put("totalUsageCount", totalUsage);

        return stats;
    }
}
