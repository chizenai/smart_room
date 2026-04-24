package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.*;
import com.zixishi.server.mapper.*;
import com.zixishi.server.service.SeatUsageStatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeatUsageStatisticsServiceImpl extends ServiceImpl<SeatUsageStatisticsMapper, SeatUsageStatistics> implements SeatUsageStatisticsService {

    private final SeatUsageStatisticsMapper seatUsageStatisticsMapper;
    private final ReservationMapper reservationMapper;
    private final SeatMapper seatMapper;
    private final RoomMapper roomMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void calculateAndSaveStatistics(Long seatId, LocalDate date) {
        Seat seat = seatMapper.selectById(seatId);
        if (seat == null) {
            return;
        }

        // 查询该座位在指定日期的所有预约
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getSeatId, seatId)
                .eq(Reservation::getReserveDate, date);
        List<Reservation> reservations = reservationMapper.selectList(wrapper);

        // 按小时统计
        Map<Integer, HourStatistics> hourStats = new HashMap<>();
        for (int hour = 8; hour <= 22; hour++) { // 假设自习室营业时间是8:00-22:00
            hourStats.put(hour, new HourStatistics());
        }

        for (Reservation reservation : reservations) {
            if (reservation.getStartTime() == null || reservation.getEndTime() == null) {
                continue;
            }

            int startHour = reservation.getStartTime().getHour();
            int endHour = reservation.getEndTime().getHour();

            for (int hour = startHour; hour < endHour; hour++) {
                if (!hourStats.containsKey(hour)) {
                    hourStats.put(hour, new HourStatistics());
                }
                HourStatistics stats = hourStats.get(hour);
                stats.reservationCount++;

                // 统计实际使用情况（已签到）
                if (reservation.getStatus() != null && reservation.getStatus() == 1) { // 已签到
                    stats.actualUseCount++;
                    
                    // 计算停留时间
                    if (reservation.getCheckinTime() != null && reservation.getCheckoutTime() != null) {
                        long minutes = java.time.Duration.between(
                                reservation.getCheckinTime(), 
                                reservation.getCheckoutTime()
                        ).toMinutes();
                        stats.totalStayMinutes += minutes;
                        stats.stayCount++;
                    }
                }

                // 统计取消和未签到
                if (reservation.getStatus() != null && reservation.getStatus() == 3) { // 已取消
                    stats.cancelCount++;
                } else if (reservation.getStatus() != null && reservation.getStatus() == 4) { // 违约（未签到）
                    stats.noShowCount++;
                }
            }
        }

        // 保存统计数据
        int dayOfWeek = date.getDayOfWeek().getValue();
        boolean isWeekend = dayOfWeek >= 6;

        for (Map.Entry<Integer, HourStatistics> entry : hourStats.entrySet()) {
            int hour = entry.getKey();
            HourStatistics stats = entry.getValue();

            SeatUsageStatistics statistic = new SeatUsageStatistics();
            statistic.setSeatId(seatId);
            statistic.setRoomId(seat.getRoomId());
            statistic.setStatisticDate(date);
            statistic.setStatisticHour(hour);
            statistic.setDayOfWeek(dayOfWeek);
            statistic.setIsWeekend(isWeekend ? 1 : 0);
            statistic.setReservationCount(stats.reservationCount);
            statistic.setActualUseCount(stats.actualUseCount);
            
            // 计算签到率
            if (stats.reservationCount > 0) {
                statistic.setCheckinRate((double) stats.actualUseCount / stats.reservationCount * 100);
            } else {
                statistic.setCheckinRate(0.0);
            }

            // 计算平均停留时间
            if (stats.stayCount > 0) {
                statistic.setAverageStayMinutes((int)(stats.totalStayMinutes / stats.stayCount));
            } else {
                statistic.setAverageStayMinutes(0);
            }

            statistic.setCancelCount(stats.cancelCount);
            statistic.setNoShowCount(stats.noShowCount);

            // 计算使用率评分（基于预订数量和签到率）
            double usageScore = 0.0;
            if (stats.reservationCount > 0) {
                usageScore = stats.reservationCount * 20 + (stats.checkinRate != null ? stats.checkinRate : 0) * 0.5;
            }
            statistic.setUsageScore(Math.min(100.0, usageScore));

            statistic.setCreateTime(java.time.LocalDateTime.now());

            this.save(statistic);
        }

        log.info("完成座位 {} 在 {} 的使用统计", seatId, date);
    }

    /**
     * 小时统计辅助类
     */
    private static class HourStatistics {
        int reservationCount = 0;
        int actualUseCount = 0;
        int cancelCount = 0;
        int noShowCount = 0;
        int stayCount = 0;
        long totalStayMinutes = 0;
        Double checkinRate = 0.0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void calculateAllSeatsStatistics(LocalDate date) {
        List<Seat> allSeats = seatMapper.selectList(null);
        
        if (allSeats == null || allSeats.isEmpty()) {
            log.info("没有找到座位，跳过统计");
            return;
        }

        int count = 0;
        for (Seat seat : allSeats) {
            calculateAndSaveStatistics(seat.getId(), date);
            count++;
        }

        log.info("完成所有座位的使用统计，共处理 {} 个座位", count);
    }

    @Override
    public List<SeatUsageStatistics> getSeatHistoryStatistics(Long seatId, LocalDate startDate, LocalDate endDate) {
        return seatUsageStatisticsMapper.findBySeatIdAndDateRange(seatId, startDate, endDate);
    }

    @Override
    public List<SeatUsageStatistics> getRoomHistoryStatistics(Long roomId, LocalDate startDate, LocalDate endDate) {
        return seatUsageStatisticsMapper.findByRoomIdAndDateRange(roomId, startDate, endDate);
    }

    @Override
    public Map<String, Object> analyzeSeatUsagePattern(Long seatId) {
        Map<String, Object> pattern = new HashMap<>();

        // 获取最近30天的统计数据
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);

        List<SeatUsageStatistics> stats = getSeatHistoryStatistics(seatId, startDate, endDate);

        if (stats.isEmpty()) {
            pattern.put("message", "暂无足够的统计数据");
            return pattern;
        }

        // 按小时统计平均预订数
        Map<Integer, Double> hourAvgReservation = stats.stream()
                .collect(Collectors.groupingBy(
                        SeatUsageStatistics::getStatisticHour,
                        Collectors.averagingInt(s -> s.getReservationCount() != null ? s.getReservationCount() : 0)
                ));

        // 找出高峰和低谷时段
        List<Integer> peakHours = new ArrayList<>();
        List<Integer> valleyHours = new ArrayList<>();

        double totalAvg = hourAvgReservation.values().stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);

        for (Map.Entry<Integer, Double> entry : hourAvgReservation.entrySet()) {
            if (entry.getValue() > totalAvg * 1.2) {
                peakHours.add(entry.getKey());
            } else if (entry.getValue() < totalAvg * 0.8) {
                valleyHours.add(entry.getKey());
            }
        }

        pattern.put("peakHours", peakHours);
        pattern.put("valleyHours", valleyHours);
        pattern.put("hourlyAverage", hourAvgReservation);

        // 按星期几统计
        Map<Integer, Double> dayAvgReservation = stats.stream()
                .collect(Collectors.groupingBy(
                        SeatUsageStatistics::getDayOfWeek,
                        Collectors.averagingInt(s -> s.getReservationCount() != null ? s.getReservationCount() : 0)
                ));

        pattern.put("dayOfWeekAverage", dayAvgReservation);

        // 周末与工作日对比
        double weekdayAvg = stats.stream()
                .filter(s -> s.getIsWeekend() != null && s.getIsWeekend() == 0)
                .mapToInt(s -> s.getReservationCount() != null ? s.getReservationCount() : 0)
                .average()
                .orElse(0.0);

        double weekendAvg = stats.stream()
                .filter(s -> s.getIsWeekend() != null && s.getIsWeekend() == 1)
                .mapToInt(s -> s.getReservationCount() != null ? s.getReservationCount() : 0)
                .average()
                .orElse(0.0);

        pattern.put("weekdayAverage", weekdayAvg);
        pattern.put("weekendAverage", weekendAvg);

        // 平均签到率
        double avgCheckinRate = stats.stream()
                .mapToDouble(s -> s.getCheckinRate() != null ? s.getCheckinRate() : 0.0)
                .average()
                .orElse(0.0);

        pattern.put("averageCheckinRate", avgCheckinRate);

        return pattern;
    }

    @Override
    public Map<String, Object> analyzeRoomUsagePattern(Long roomId) {
        Map<String, Object> pattern = new HashMap<>();

        // 获取最近30天的统计数据
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);

        List<SeatUsageStatistics> stats = getRoomHistoryStatistics(roomId, startDate, endDate);

        if (stats.isEmpty()) {
            pattern.put("message", "暂无足够的统计数据");
            return pattern;
        }

        // 按日期统计总预订数
        Map<LocalDate, Integer> dailyTotal = stats.stream()
                .collect(Collectors.groupingBy(
                        SeatUsageStatistics::getStatisticDate,
                        Collectors.summingInt(s -> s.getReservationCount() != null ? s.getReservationCount() : 0)
                ));

        pattern.put("dailyTotalReservations", dailyTotal);

        // 按小时统计
        Map<Integer, Double> hourAvg = stats.stream()
                .collect(Collectors.groupingBy(
                        SeatUsageStatistics::getStatisticHour,
                        Collectors.averagingInt(s -> s.getReservationCount() != null ? s.getReservationCount() : 0)
                ));

        // 找出高峰时段
        List<Map.Entry<Integer, Double>> sortedHours = hourAvg.entrySet().stream()
                .sorted(Map.Entry.<Integer, Double>comparingByValue().reversed())
                .limit(3)
                .collect(Collectors.toList());

        List<Integer> peakHours = sortedHours.stream()
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        pattern.put("peakHours", peakHours);
        pattern.put("hourlyDistribution", hourAvg);

        // 平均使用率评分
        double avgUsageScore = stats.stream()
                .mapToDouble(s -> s.getUsageScore() != null ? s.getUsageScore() : 0.0)
                .average()
                .orElse(0.0);

        pattern.put("averageUsageScore", avgUsageScore);

        return pattern;
    }

    @Override
    public double getAverageUsageRate(Long seatId, int dayOfWeek, int hour) {
        java.util.Map<String, Object> result = seatUsageStatisticsMapper.getAverageBySeatAndTime(seatId, dayOfWeek, hour);
        if (result == null || result.isEmpty()) {
            return 0.0;
        }

        Object avgUsage = result.get("avg_usage");
        if (avgUsage instanceof Number) {
            return ((Number) avgUsage).doubleValue();
        }
        return 0.0;
    }

    @Override
    public List<Integer> getPeakUsageHours(Long seatId) {
        Map<String, Object> pattern = analyzeSeatUsagePattern(seatId);
        Object peakHours = pattern.get("peakHours");
        if (peakHours instanceof List) {
            return (List<Integer>) peakHours;
        }
        return new ArrayList<>();
    }

    @Override
    public List<Integer> getValleyUsageHours(Long seatId) {
        Map<String, Object> pattern = analyzeSeatUsagePattern(seatId);
        Object valleyHours = pattern.get("valleyHours");
        if (valleyHours instanceof List) {
            return (List<Integer>) valleyHours;
        }
        return new ArrayList<>();
    }

    @Override
    public Map<String, Object> analyzeWeekdayWeekendDifference(Long seatId) {
        Map<String, Object> result = new HashMap<>();

        // 获取最近30天的统计数据
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);

        List<SeatUsageStatistics> stats = getSeatHistoryStatistics(seatId, startDate, endDate);

        if (stats.isEmpty()) {
            result.put("message", "暂无足够的统计数据");
            return result;
        }

        // 工作日统计
        List<SeatUsageStatistics> weekdayStats = stats.stream()
                .filter(s -> s.getIsWeekend() != null && s.getIsWeekend() == 0)
                .collect(Collectors.toList());

        // 周末统计
        List<SeatUsageStatistics> weekendStats = stats.stream()
                .filter(s -> s.getIsWeekend() != null && s.getIsWeekend() == 1)
                .collect(Collectors.toList());

        // 计算工作日平均
        double weekdayAvgReservation = weekdayStats.stream()
                .mapToInt(s -> s.getReservationCount() != null ? s.getReservationCount() : 0)
                .average()
                .orElse(0.0);

        double weekdayAvgCheckin = weekdayStats.stream()
                .mapToDouble(s -> s.getCheckinRate() != null ? s.getCheckinRate() : 0.0)
                .average()
                .orElse(0.0);

        // 计算周末平均
        double weekendAvgReservation = weekendStats.stream()
                .mapToInt(s -> s.getReservationCount() != null ? s.getReservationCount() : 0)
                .average()
                .orElse(0.0);

        double weekendAvgCheckin = weekendStats.stream()
                .mapToDouble(s -> s.getCheckinRate() != null ? s.getCheckinRate() : 0.0)
                .average()
                .orElse(0.0);

        result.put("weekdayAverageReservation", weekdayAvgReservation);
        result.put("weekdayAverageCheckinRate", weekdayAvgCheckin);
        result.put("weekendAverageReservation", weekendAvgReservation);
        result.put("weekendAverageCheckinRate", weekendAvgCheckin);

        // 计算差异百分比
        if (weekdayAvgReservation > 0) {
            double reservationDiff = (weekendAvgReservation - weekdayAvgReservation) / weekdayAvgReservation * 100;
            result.put("reservationDifferencePercentage", reservationDiff);
        }

        if (weekdayAvgCheckin > 0) {
            double checkinDiff = (weekendAvgCheckin - weekdayAvgCheckin) / weekdayAvgCheckin * 100;
            result.put("checkinRateDifferencePercentage", checkinDiff);
        }

        // 分析趋势
        if (weekendAvgReservation > weekdayAvgReservation * 1.2) {
            result.put("trend", "周末需求高于工作日");
        } else if (weekendAvgReservation < weekdayAvgReservation * 0.8) {
            result.put("trend", "工作日需求高于周末");
        } else {
            result.put("trend", "周末与工作日需求相近");
        }

        return result;
    }
}
