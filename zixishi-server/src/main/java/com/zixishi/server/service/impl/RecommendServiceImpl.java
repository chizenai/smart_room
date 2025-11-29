package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zixishi.server.entity.Reservation;
import com.zixishi.server.entity.Seat;
import com.zixishi.server.entity.UserPreference;
import com.zixishi.server.service.ReservationService;
import com.zixishi.server.service.SeatService;
import com.zixishi.server.service.RecommendService;
import com.zixishi.server.service.UserPreferenceService;
import com.zixishi.server.vo.RecommendSeatVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecommendServiceImpl implements RecommendService {

    @Resource
    private UserPreferenceService userPreferenceService;

    @Resource
    private ReservationService reservationService;

    @Resource
    private SeatService seatService;

    @Override
    public List<RecommendSeatVO> recommendSeats(Long studentId, LocalDate date, LocalTime startTime, LocalTime endTime) {
        // 1. 获取用户偏好
        UserPreference userPreference = getUserPreference(studentId);
        
        // 2. 分析用户历史行为，更新用户偏好
        analyzeUserBehavior(studentId);
        
        // 3. 获取所有座位
        List<Seat> allSeats = seatService.list();
        
        // 4. 对每个座位进行评分和推荐
        List<RecommendSeatVO> recommendSeatList = new ArrayList<>();
        for (Seat seat : allSeats) {
            RecommendSeatVO recommendSeatVO = new RecommendSeatVO();
            recommendSeatVO.setSeat(seat);
            
            // 检查座位是否可用
            boolean available = isSeatAvailable(seat.getId(), date, startTime, endTime);
            recommendSeatVO.setAvailable(available);
            
            if (available) {
                // 计算推荐分数
                double score = calculateSeatScore(seat, userPreference, studentId, date, startTime, endTime);
                recommendSeatVO.setScore(score);
                
                // 设置推荐理由
                String reason = generateRecommendReason(seat, userPreference);
                recommendSeatVO.setReason(reason);
                
                recommendSeatList.add(recommendSeatVO);
            }
        }
        
        // 5. 按分数排序，返回前3个推荐座位
        return recommendSeatList.stream()
                .sorted(Comparator.comparing(RecommendSeatVO::getScore).reversed())
                .limit(3)
                .collect(Collectors.toList());
    }

    @Override
    public UserPreference getUserPreference(Long studentId) {
        return userPreferenceService.lambdaQuery()
                .eq(UserPreference::getStudentId, studentId)
                .one();
    }

    @Override
    public boolean saveUserPreference(UserPreference userPreference) {
        // 先查询是否已存在该学生的偏好记录
        UserPreference existingPreference = getUserPreference(userPreference.getStudentId());
        if (existingPreference != null) {
            // 如果存在，设置id，确保更新现有记录
            userPreference.setId(existingPreference.getId());
        }
        return userPreferenceService.saveOrUpdate(userPreference);
    }

    @Override
    public void analyzeUserBehavior(Long studentId) {
        // 获取用户最近10条预约记录
        List<Reservation> historyReservations = getUserHistoryReservations(studentId, 10);
        if (historyReservations.isEmpty()) {
            return;
        }
        
        // 分析用户偏好
        UserPreference userPreference = getUserPreference(studentId);
        if (userPreference == null) {
            userPreference = new UserPreference();
            userPreference.setStudentId(studentId);
        }
        
        // 统计插座偏好
        long socketCount = historyReservations.stream()
                .map(Reservation::getSeatId)
                .map(seatService::getById)
                .filter(seat -> seat != null && seat.getHasSocket() != null && seat.getHasSocket() == 1)
                .count();
        
        // 统计靠窗偏好
        long windowCount = historyReservations.stream()
                .map(Reservation::getSeatId)
                .map(seatService::getById)
                .filter(seat -> seat != null && seat.getIsWindow() != null && seat.getIsWindow() == 1)
                .count();
        
        // 更新用户偏好
        if (socketCount > historyReservations.size() * 0.7) {
            userPreference.setPreferSocket(1);
        } else if (socketCount < historyReservations.size() * 0.3) {
            userPreference.setPreferSocket(0);
        }
        
        if (windowCount > historyReservations.size() * 0.7) {
            userPreference.setPreferWindow(1);
        } else if (windowCount < historyReservations.size() * 0.3) {
            userPreference.setPreferWindow(0);
        }
        
        // 保存更新后的用户偏好
        saveUserPreference(userPreference);
    }

    @Override
    public List<Reservation> getUserHistoryReservations(Long studentId, int limit) {
        return reservationService.lambdaQuery()
                .eq(Reservation::getStudentId, studentId)
                .orderByDesc(Reservation::getCreateTime)
                .last("LIMIT " + limit)
                .list();
    }

    @Override
    public boolean isSeatAvailable(Long seatId, LocalDate date, LocalTime startTime, LocalTime endTime) {
        // 查询该座位在指定日期和时间段的预约记录
        List<Reservation> reservations = reservationService.lambdaQuery()
                .eq(Reservation::getSeatId, seatId)
                .eq(Reservation::getReserveDate, date)
                .in(Reservation::getStatus, 0, 1) // 待签到或已签到状态
                .list();
        
        // 检查是否有时间冲突
        for (Reservation reservation : reservations) {
            // 预约的开始时间早于查询的结束时间，且预约的结束时间晚于查询的开始时间
            if (reservation.getStartTime().isBefore(endTime) && reservation.getEndTime().isAfter(startTime)) {
                return false;
            }
        }
        
        return true;
    }

    /**
     * 计算座位推荐分数
     */
    private double calculateSeatScore(Seat seat, UserPreference userPreference, Long studentId, LocalDate date, LocalTime startTime, LocalTime endTime) {
        double score = 0.0;
        
        // 1. 用户偏好匹配度（权重：0.5）
        if (userPreference != null) {
            // 插座偏好匹配
            if (userPreference.getPreferSocket() != null) {
                if (seat.getHasSocket() != null && seat.getHasSocket().equals(userPreference.getPreferSocket())) {
                    score += 25.0;
                }
            }
            
            // 靠窗偏好匹配
            if (userPreference.getPreferWindow() != null) {
                if (seat.getIsWindow() != null && seat.getIsWindow().equals(userPreference.getPreferWindow())) {
                    score += 25.0;
                }
            }
        }
        
        // 2. 历史行为匹配度（权重：0.3）
        List<Reservation> historyReservations = getUserHistoryReservations(studentId, 5);
        if (!historyReservations.isEmpty()) {
            // 统计该座位所在区域的历史预约次数
            long areaCount = historyReservations.stream()
                    .map(Reservation::getSeatId)
                    .map(seatService::getById)
                    .filter(hSeat -> hSeat != null && hSeat.getAreaLabel() != null && hSeat.getAreaLabel().equals(seat.getAreaLabel()))
                    .count();
            
            score += areaCount * 6.0; // 每个匹配的区域加6分
        }
        
        // 3. 座位状态（权重：0.2）
        if (seat.getStatus() != null && seat.getStatus() == 1) {
            score += 20.0; // 可用座位加20分
        }
        
        return score;
    }

    /**
     * 生成推荐理由
     */
    private String generateRecommendReason(Seat seat, UserPreference userPreference) {
        List<String> reasons = new ArrayList<>();
        
        if (userPreference != null) {
            // 插座偏好匹配
            if (userPreference.getPreferSocket() != null && seat.getHasSocket() != null && seat.getHasSocket().equals(userPreference.getPreferSocket())) {
                reasons.add(seat.getHasSocket() == 1 ? "带插座" : "不带插座");
            }
            
            // 靠窗偏好匹配
            if (userPreference.getPreferWindow() != null && seat.getIsWindow() != null && seat.getIsWindow().equals(userPreference.getPreferWindow())) {
                reasons.add(seat.getIsWindow() == 1 ? "靠窗" : "不靠窗");
            }
        }
        
        // 默认推荐理由
        if (reasons.isEmpty()) {
            if (seat.getHasSocket() != null && seat.getHasSocket() == 1) {
                reasons.add("带插座");
            }
            if (seat.getIsWindow() != null && seat.getIsWindow() == 1) {
                reasons.add("靠窗");
            }
            if (reasons.isEmpty()) {
                reasons.add("位置良好");
            }
        }
        
        return String.join("，", reasons);
    }
}