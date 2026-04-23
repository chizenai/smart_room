package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.Reservation;
import com.zixishi.server.entity.Seat;
import com.zixishi.server.entity.StudyTimePreference;
import com.zixishi.server.entity.UserSimilarity;
import com.zixishi.server.mapper.ReservationMapper;
import com.zixishi.server.mapper.SeatMapper;
import com.zixishi.server.mapper.StudyTimePreferenceMapper;
import com.zixishi.server.mapper.UserSimilarityMapper;
import com.zixishi.server.service.UserSimilarityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserSimilarityServiceImpl extends ServiceImpl<UserSimilarityMapper, UserSimilarity> implements UserSimilarityService {

    private final UserSimilarityMapper userSimilarityMapper;
    private final ReservationMapper reservationMapper;
    private final SeatMapper seatMapper;
    private final StudyTimePreferenceMapper studyTimePreferenceMapper;

    @Override
    public double calculateSimilarity(Long userId1, Long userId2) {
        double totalScore = 0.0;
        int dimensionCount = 0;

        // 1. 座位偏好相似度（基于共同预约的座位）
        double seatSimilarity = calculateSeatPreferenceSimilarity(userId1, userId2);
        if (seatSimilarity >= 0) {
            totalScore += seatSimilarity * 0.35;
            dimensionCount++;
        }

        // 2. 时间偏好相似度
        double timeSimilarity = calculateTimePreferenceSimilarity(userId1, userId2);
        if (timeSimilarity >= 0) {
            totalScore += timeSimilarity * 0.30;
            dimensionCount++;
        }

        // 3. 区域偏好相似度
        double areaSimilarity = calculateAreaPreferenceSimilarity(userId1, userId2);
        if (areaSimilarity >= 0) {
            totalScore += areaSimilarity * 0.25;
            dimensionCount++;
        }

        // 4. 效率模式相似度
        double efficiencySimilarity = calculateEfficiencySimilarity(userId1, userId2);
        if (efficiencySimilarity >= 0) {
            totalScore += efficiencySimilarity * 0.10;
            dimensionCount++;
        }

        // 如果没有任何维度数据，返回0
        if (dimensionCount == 0) {
            return 0.0;
        }

        // 归一化（因为我们使用的是加权和，不是平均值）
        return Math.min(1.0, Math.max(0.0, totalScore));
    }

    /**
     * 计算座位偏好相似度（基于共同预约的座位）
     */
    private double calculateSeatPreferenceSimilarity(Long userId1, Long userId2) {
        // 获取用户1的历史预约座位
        List<Long> user1Seats = getUserHistorySeats(userId1);
        // 获取用户2的历史预约座位
        List<Long> user2Seats = getUserHistorySeats(userId2);

        if (user1Seats.isEmpty() || user2Seats.isEmpty()) {
            return -1.0; // 没有数据
        }

        // 计算交集
        Set<Long> user1Set = new HashSet<>(user1Seats);
        Set<Long> user2Set = new HashSet<>(user2Seats);
        
        long commonCount = user1Set.stream().filter(user2Set::contains).count();
        long unionCount = user1Set.size() + user2Set.size() - commonCount;

        if (unionCount == 0) {
            return 0.0;
        }

        // Jaccard相似度
        return (double) commonCount / unionCount;
    }

    /**
     * 计算时间偏好相似度
     */
    private double calculateTimePreferenceSimilarity(Long userId1, Long userId2) {
        List<StudyTimePreference> user1Prefs = studyTimePreferenceMapper.findByStudentId(userId1);
        List<StudyTimePreference> user2Prefs = studyTimePreferenceMapper.findByStudentId(userId2);

        if (user1Prefs.isEmpty() || user2Prefs.isEmpty()) {
            return -1.0;
        }

        // 转换为小时到总分钟数的映射
        Map<Integer, Integer> user1TimeMap = user1Prefs.stream()
                .collect(Collectors.toMap(
                        StudyTimePreference::getHourOfDay,
                        StudyTimePreference::getTotalMinutes,
                        Integer::sum
                ));

        Map<Integer, Integer> user2TimeMap = user2Prefs.stream()
                .collect(Collectors.toMap(
                        StudyTimePreference::getHourOfDay,
                        StudyTimePreference::getTotalMinutes,
                        Integer::sum
                ));

        // 计算余弦相似度
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        Set<Integer> allHours = new HashSet<>();
        allHours.addAll(user1TimeMap.keySet());
        allHours.addAll(user2TimeMap.keySet());

        for (Integer hour : allHours) {
            int val1 = user1TimeMap.getOrDefault(hour, 0);
            int val2 = user2TimeMap.getOrDefault(hour, 0);
            
            dotProduct += val1 * val2;
            norm1 += val1 * val1;
            norm2 += val2 * val2;
        }

        if (norm1 == 0 || norm2 == 0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /**
     * 计算区域偏好相似度
     */
    private double calculateAreaPreferenceSimilarity(Long userId1, Long userId2) {
        Map<String, Integer> user1Areas = getUserAreaPreferences(userId1);
        Map<String, Integer> user2Areas = getUserAreaPreferences(userId2);

        if (user1Areas.isEmpty() || user2Areas.isEmpty()) {
            return -1.0;
        }

        // 计算余弦相似度
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        Set<String> allAreas = new HashSet<>();
        allAreas.addAll(user1Areas.keySet());
        allAreas.addAll(user2Areas.keySet());

        for (String area : allAreas) {
            int val1 = user1Areas.getOrDefault(area, 0);
            int val2 = user2Areas.getOrDefault(area, 0);
            
            dotProduct += val1 * val2;
            norm1 += val1 * val1;
            norm2 += val2 * val2;
        }

        if (norm1 == 0 || norm2 == 0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /**
     * 计算效率模式相似度
     */
    private double calculateEfficiencySimilarity(Long userId1, Long userId2) {
        List<StudyTimePreference> user1Prefs = studyTimePreferenceMapper.findByStudentId(userId1);
        List<StudyTimePreference> user2Prefs = studyTimePreferenceMapper.findByStudentId(userId2);

        if (user1Prefs.isEmpty() || user2Prefs.isEmpty()) {
            return -1.0;
        }

        // 转换为小时到效率的映射
        Map<Integer, Double> user1EfficiencyMap = user1Prefs.stream()
                .collect(Collectors.toMap(
                        StudyTimePreference::getHourOfDay,
                        p -> p.getAvgEfficiencyScore() != null ? p.getAvgEfficiencyScore() : 0.0,
                        Double::sum
                ));

        Map<Integer, Double> user2EfficiencyMap = user2Prefs.stream()
                .collect(Collectors.toMap(
                        StudyTimePreference::getHourOfDay,
                        p -> p.getAvgEfficiencyScore() != null ? p.getAvgEfficiencyScore() : 0.0,
                        Double::sum
                ));

        // 计算余弦相似度
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        Set<Integer> allHours = new HashSet<>();
        allHours.addAll(user1EfficiencyMap.keySet());
        allHours.addAll(user2EfficiencyMap.keySet());

        for (Integer hour : allHours) {
            double val1 = user1EfficiencyMap.getOrDefault(hour, 0.0);
            double val2 = user2EfficiencyMap.getOrDefault(hour, 0.0);
            
            dotProduct += val1 * val2;
            norm1 += val1 * val1;
            norm2 += val2 * val2;
        }

        if (norm1 == 0 || norm2 == 0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /**
     * 获取用户历史预约的座位
     */
    private List<Long> getUserHistorySeats(Long userId) {
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getStudentId, userId)
                .orderByDesc(Reservation::getCreateTime)
                .last("LIMIT 50");
        List<Reservation> reservations = reservationMapper.selectList(wrapper);
        
        return reservations.stream()
                .map(Reservation::getSeatId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 获取用户的区域偏好统计
     */
    private Map<String, Integer> getUserAreaPreferences(Long userId) {
        List<Long> seatIds = getUserHistorySeats(userId);
        Map<String, Integer> areaCount = new HashMap<>();

        for (Long seatId : seatIds) {
            Seat seat = seatMapper.selectById(seatId);
            if (seat != null && seat.getAreaLabel() != null) {
                areaCount.merge(seat.getAreaLabel(), 1, Integer::sum);
            }
        }

        return areaCount;
    }

    @Override
    public List<UserSimilarity> getSimilarUsers(Long userId, double threshold, int limit) {
        return userSimilarityMapper.findSimilarUsers(userId, threshold).stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void calculateAndSaveSimilarities(Long userId) {
        // 获取所有其他用户（这里简化处理，实际应该只获取活跃用户）
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(Reservation::getStudentId, userId)
                .groupBy(Reservation::getStudentId);
        List<Reservation> otherReservations = reservationMapper.selectList(wrapper);
        
        Set<Long> otherUserIds = otherReservations.stream()
                .map(Reservation::getStudentId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 计算与每个其他用户的相似度
        for (Long otherUserId : otherUserIds) {
            if (userId.equals(otherUserId)) {
                continue;
            }

            double similarity = calculateSimilarity(userId, otherUserId);
            
            // 保存相似度（确保userId1 < userId2以避免重复）
            Long user1 = Math.min(userId, otherUserId);
            Long user2 = Math.max(userId, otherUserId);

            UserSimilarity existing = userSimilarityMapper.findByUserPair(user1, user2);
            
            if (existing == null) {
                UserSimilarity newSimilarity = new UserSimilarity();
                newSimilarity.setUserId1(user1);
                newSimilarity.setUserId2(user2);
                newSimilarity.setSimilarityScore(similarity);
                newSimilarity.setSimilarityType("COLLABORATIVE");
                newSimilarity.setLastCalculateTime(LocalDateTime.now());
                this.save(newSimilarity);
            } else {
                existing.setSimilarityScore(similarity);
                existing.setLastCalculateTime(LocalDateTime.now());
                this.updateById(existing);
            }
        }

        log.info("完成用户 {} 的相似度计算，共计算 {} 个用户", userId, otherUserIds.size());
    }

    @Override
    public List<Long> getCollaborativeRecommendSeats(Long userId, int limit) {
        // 1. 获取相似用户
        List<UserSimilarity> similarUsers = getSimilarUsers(userId, 0.3, 20);
        
        if (similarUsers.isEmpty()) {
            return new ArrayList<>();
        }

        // 2. 获取用户自己的历史座位（用于排除已经预约过的）
        Set<Long> userSeats = new HashSet<>(getUserHistorySeats(userId));

        // 3. 收集相似用户喜欢的座位
        Map<Long, Double> seatScores = new HashMap<>();

        for (UserSimilarity similarity : similarUsers) {
            Long similarUserId = similarity.getUserId1().equals(userId) ? 
                    similarity.getUserId2() : similarity.getUserId1();
            
            List<Long> similarUserSeats = getUserHistorySeats(similarUserId);
            
            for (Long seatId : similarUserSeats) {
                if (!userSeats.contains(seatId)) {
                    double weight = similarity.getSimilarityScore() != null ? 
                            similarity.getSimilarityScore() : 0.5;
                    seatScores.merge(seatId, weight, Double::sum);
                }
            }
        }

        // 4. 按分数排序返回
        return seatScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
}
