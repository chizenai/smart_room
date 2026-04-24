package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zixishi.server.entity.*;
import com.zixishi.server.mapper.*;
import com.zixishi.server.service.*;
import com.zixishi.server.vo.RecommendSeatVO;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendServiceImpl implements RecommendService {

    private final UserPreferenceService userPreferenceService;
    private final ReservationService reservationService;
    private final SeatService seatService;
    private final UserSimilarityService userSimilarityService;
    private final SeatFeatureService seatFeatureService;
    private final RecommendationConfigService recommendationConfigService;
    private final StudyTimePreferenceMapper studyTimePreferenceMapper;
    private final SeatReviewMapper seatReviewMapper;
    private final UserFollowMapper userFollowMapper;
    private final RecommendLogMapper recommendLogMapper;
    private final SeatMapper seatMapper;
    private final ReservationMapper reservationMapper;

    @Override
    public List<RecommendSeatVO> recommendSeats(Long studentId, LocalDate date, LocalTime startTime, LocalTime endTime) {
        // 1. 分析用户行为，更新用户偏好和相似度
        analyzeUserBehavior(studentId);
        
        // 2. 异步更新用户相似度（这里简化为同步）
        updateUserSimilarities(studentId);
        
        // 3. 获取所有座位
        List<Seat> allSeats = seatService.list();
        
        // 4. 获取算法权重配置
        Map<String, Double> algorithmWeights = recommendationConfigService.getAlgorithmWeights();
        double collaborativeWeight = algorithmWeights.getOrDefault("collaborative", 0.4);
        double contentWeight = algorithmWeights.getOrDefault("content", 0.3);
        double ruleWeight = algorithmWeights.getOrDefault("rule", 0.3);
        
        // 5. 获取各算法的推荐结果
        Map<Long, Double> collaborativeScores = getCollaborativeRecommendations(studentId, date, startTime, endTime, 20);
        Map<Long, Double> contentScores = getContentBasedRecommendations(studentId, date, startTime, endTime, 20);
        Map<Long, Double> ruleScores = getRuleBasedRecommendations(studentId, date, startTime, endTime, 20);
        
        // 6. 对每个座位进行评分和推荐
        List<RecommendSeatVO> recommendSeatList = new ArrayList<>();
        for (Seat seat : allSeats) {
            RecommendSeatVO recommendSeatVO = new RecommendSeatVO();
            recommendSeatVO.setSeat(seat);
            
            // 检查座位是否可用
            boolean available = isSeatAvailable(seat.getId(), date, startTime, endTime);
            recommendSeatVO.setAvailable(available);
            
            if (available) {
                // 计算混合推荐分数
                double collaborativeScore = collaborativeScores.getOrDefault(seat.getId(), 0.0);
                double contentScore = contentScores.getOrDefault(seat.getId(), 0.0);
                double ruleScore = ruleScores.getOrDefault(seat.getId(), 0.0);
                
                // 归一化各分数（假设满分100）
                collaborativeScore = Math.min(100.0, collaborativeScore);
                contentScore = Math.min(100.0, contentScore);
                ruleScore = Math.min(100.0, ruleScore);
                
                // 计算加权总分
                double totalScore = collaborativeScore * collaborativeWeight + 
                                    contentScore * contentWeight + 
                                    ruleScore * ruleWeight;
                
                recommendSeatVO.setScore(totalScore);
                
                // 确定主要推荐类型
                String recommendType = determineRecommendType(collaborativeScore, contentScore, ruleScore);
                
                // 生成个性化推荐理由
                String reason = generatePersonalizedReason(studentId, seat.getId(), recommendType);
                recommendSeatVO.setReason(reason);
                
                recommendSeatList.add(recommendSeatVO);
            }
        }
        
        // 7. 记录推荐日志
        List<Long> recommendedSeatIds = recommendSeatList.stream()
                .sorted(Comparator.comparing(RecommendSeatVO::getScore).reversed())
                .limit(10)
                .map(vo -> vo.getSeat().getId())
                .collect(Collectors.toList());
        
        logRecommendation(studentId, recommendedSeatIds, "HYBRID", null);
        
        // 8. 按分数排序，返回推荐座位
        return recommendSeatList.stream()
                .sorted(Comparator.comparing(RecommendSeatVO::getScore).reversed())
                .limit(5)
                .collect(Collectors.toList());
    }

    /**
     * 确定主要推荐类型
     */
    private String determineRecommendType(double collaborativeScore, double contentScore, double ruleScore) {
        if (collaborativeScore >= contentScore && collaborativeScore >= ruleScore) {
            return "COLLABORATIVE";
        } else if (contentScore >= collaborativeScore && contentScore >= ruleScore) {
            return "CONTENT";
        } else {
            return "RULE";
        }
    }

    @Override
    public Map<Long, Double> getCollaborativeRecommendations(Long studentId, LocalDate date, 
                                                              LocalTime startTime, LocalTime endTime, int limit) {
        // 1. 获取相似用户的推荐
        List<Long> collaborativeSeats = userSimilarityService.getCollaborativeRecommendSeats(studentId, limit * 2);
        
        // 2. 结合关注用户的偏好
        Set<Long> followingSeats = getFollowingUsersPreferredSeats(studentId);
        
        // 3. 计算分数
        Map<Long, Double> scores = new HashMap<>();
        
        // 相似用户推荐的座位
        for (int i = 0; i < collaborativeSeats.size(); i++) {
            Long seatId = collaborativeSeats.get(i);
            // 分数递减：第1名100分，第2名95分，依此类推
            double score = 100.0 - (i * 2.5);
            scores.merge(seatId, score, Double::sum);
        }
        
        // 关注用户的偏好座位
        for (Long seatId : followingSeats) {
            scores.merge(seatId, 30.0, Double::sum); // 额外加分
        }
        
        // 4. 只保留可用的座位
        Map<Long, Double> availableScores = new HashMap<>();
        for (Map.Entry<Long, Double> entry : scores.entrySet()) {
            if (isSeatAvailable(entry.getKey(), date, startTime, endTime)) {
                availableScores.put(entry.getKey(), entry.getValue());
            }
        }
        
        // 5. 按分数排序返回前N个
        return availableScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
    }

    /**
     * 获取关注用户的偏好座位
     */
    private Set<Long> getFollowingUsersPreferredSeats(Long studentId) {
        Set<Long> followingIds = new HashSet<>();
        
        // 查询关注的用户
        LambdaQueryWrapper<UserFollow> followWrapper = new LambdaQueryWrapper<>();
        followWrapper.eq(UserFollow::getFollowerId, studentId);
        List<UserFollow> follows = userFollowMapper.selectList(followWrapper);
        
        for (UserFollow follow : follows) {
            followingIds.add(follow.getFollowingId());
        }
        
        // 获取这些用户的历史预约座位
        Set<Long> preferredSeats = new HashSet<>();
        for (Long followingId : followingIds) {
            LambdaQueryWrapper<Reservation> reservationWrapper = new LambdaQueryWrapper<>();
            reservationWrapper.eq(Reservation::getStudentId, followingId)
                    .orderByDesc(Reservation::getCreateTime)
                    .last("LIMIT 5");
            List<Reservation> reservations = reservationMapper.selectList(reservationWrapper);
            
            for (Reservation res : reservations) {
                if (res.getSeatId() != null) {
                    preferredSeats.add(res.getSeatId());
                }
            }
        }
        
        return preferredSeats;
    }

    @Override
    public Map<Long, Double> getContentBasedRecommendations(Long studentId, LocalDate date, 
                                                              LocalTime startTime, LocalTime endTime, int limit) {
        // 1. 获取基于内容的推荐
        List<Long> contentSeats = seatFeatureService.getContentBasedRecommendSeats(studentId, limit * 2);
        
        // 2. 计算分数
        Map<Long, Double> scores = new HashMap<>();
        
        for (int i = 0; i < contentSeats.size(); i++) {
            Long seatId = contentSeats.get(i);
            double score = 100.0 - (i * 2.5);
            scores.put(seatId, score);
        }
        
        // 3. 结合时间偏好
        Map<Long, Double> timePreferenceBonus = calculateTimePreferenceBonus(studentId, startTime, endTime);
        for (Map.Entry<Long, Double> entry : timePreferenceBonus.entrySet()) {
            scores.merge(entry.getKey(), entry.getValue(), Double::sum);
        }
        
        // 4. 结合历史评价
        Map<Long, Double> reviewBonus = calculateReviewBonus(studentId);
        for (Map.Entry<Long, Double> entry : reviewBonus.entrySet()) {
            scores.merge(entry.getKey(), entry.getValue(), Double::sum);
        }
        
        // 5. 只保留可用的座位
        Map<Long, Double> availableScores = new HashMap<>();
        for (Map.Entry<Long, Double> entry : scores.entrySet()) {
            if (isSeatAvailable(entry.getKey(), date, startTime, endTime)) {
                availableScores.put(entry.getKey(), entry.getValue());
            }
        }
        
        // 6. 按分数排序返回前N个
        return availableScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
    }

    /**
     * 计算时间偏好奖励分
     */
    private Map<Long, Double> calculateTimePreferenceBonus(Long studentId, LocalTime startTime, LocalTime endTime) {
        Map<Long, Double> bonus = new HashMap<>();
        
        // 获取用户的时间偏好
        List<StudyTimePreference> timePreferences = studyTimePreferenceMapper.findByStudentId(studentId);
        
        if (timePreferences.isEmpty()) {
            return bonus;
        }
        
        // 计算预约时段的偏好分数
        int startHour = startTime.getHour();
        int endHour = endTime.getHour();
        
        double timePreferenceScore = 0.0;
        int count = 0;
        
        for (int hour = startHour; hour < endHour; hour++) {
            for (StudyTimePreference pref : timePreferences) {
                if (pref.getHourOfDay() != null && pref.getHourOfDay() == hour) {
                    timePreferenceScore += pref.getAvgEfficiencyScore() != null ? pref.getAvgEfficiencyScore() : 0.0;
                    count++;
                }
            }
        }
        
        if (count > 0) {
            double avgScore = timePreferenceScore / count;
            // 如果平均效率高于60分，给予奖励
            if (avgScore > 60) {
                // 获取所有座位，给予时间偏好匹配的奖励
                List<Seat> allSeats = seatMapper.selectList(null);
                for (Seat seat : allSeats) {
                    bonus.put(seat.getId(), (avgScore - 60) * 0.5); // 最多20分奖励
                }
            }
        }
        
        return bonus;
    }

    /**
     * 计算历史评价奖励分
     */
    private Map<Long, Double> calculateReviewBonus(Long studentId) {
        Map<Long, Double> bonus = new HashMap<>();
        
        // 获取用户的历史评价
        LambdaQueryWrapper<SeatReview> reviewWrapper = new LambdaQueryWrapper<>();
        reviewWrapper.eq(SeatReview::getStudentId, studentId)
                .orderByDesc(SeatReview::getCreateTime)
                .last("LIMIT 20");
        List<SeatReview> reviews = seatReviewMapper.selectList(reviewWrapper);
        
        // 分析用户喜欢的座位类型
        Set<String> preferredAreas = new HashSet<>();
        boolean preferSocket = false;
        boolean preferWindow = false;
        int highScoreCount = 0;
        
        for (SeatReview review : reviews) {
            if (review.getOverallScore() != null && review.getOverallScore() >= 7) { // 7分及以上为好评
                highScoreCount++;
                Seat seat = seatMapper.selectById(review.getSeatId());
                if (seat != null) {
                    if (seat.getAreaLabel() != null) {
                        preferredAreas.add(seat.getAreaLabel());
                    }
                    if (seat.getHasSocket() != null && seat.getHasSocket() == 1) {
                        preferSocket = true;
                    }
                    if (seat.getIsWindow() != null && seat.getIsWindow() == 1) {
                        preferWindow = true;
                    }
                }
            }
        }
        
        // 如果有足够的好评数据，给予奖励
        if (highScoreCount >= 3) {
            List<Seat> allSeats = seatMapper.selectList(null);
            for (Seat seat : allSeats) {
                double seatBonus = 0.0;
                
                // 区域偏好匹配
                if (preferredAreas.contains(seat.getAreaLabel())) {
                    seatBonus += 15.0;
                }
                
                // 插座偏好匹配
                if (preferSocket && seat.getHasSocket() != null && seat.getHasSocket() == 1) {
                    seatBonus += 10.0;
                }
                
                // 靠窗偏好匹配
                if (preferWindow && seat.getIsWindow() != null && seat.getIsWindow() == 1) {
                    seatBonus += 10.0;
                }
                
                if (seatBonus > 0) {
                    bonus.put(seat.getId(), seatBonus);
                }
            }
        }
        
        return bonus;
    }

    @Override
    public Map<Long, Double> getRuleBasedRecommendations(Long studentId, LocalDate date, 
                                                           LocalTime startTime, LocalTime endTime, int limit) {
        Map<Long, Double> scores = new HashMap<>();
        
        // 1. 获取用户偏好
        UserPreference userPreference = getUserPreference(studentId);
        
        // 2. 获取所有座位
        List<Seat> allSeats = seatService.list();
        
        // 3. 基于规则计算每个座位的分数
        for (Seat seat : allSeats) {
            if (!isSeatAvailable(seat.getId(), date, startTime, endTime)) {
                continue;
            }
            
            double score = 0.0;
            
            // 规则1：用户偏好匹配
            if (userPreference != null) {
                // 插座偏好
                if (userPreference.getPreferSocket() != null && seat.getHasSocket() != null) {
                    if (seat.getHasSocket().equals(userPreference.getPreferSocket())) {
                        score += 25.0;
                    }
                }
                
                // 靠窗偏好
                if (userPreference.getPreferWindow() != null && seat.getIsWindow() != null) {
                    if (seat.getIsWindow().equals(userPreference.getPreferWindow())) {
                        score += 25.0;
                    }
                }
            }
            
            // 规则2：历史行为匹配
            List<Reservation> historyReservations = getUserHistoryReservations(studentId, 5);
            if (!historyReservations.isEmpty()) {
                long areaCount = historyReservations.stream()
                        .map(Reservation::getSeatId)
                        .map(seatService::getById)
                        .filter(hSeat -> hSeat != null && hSeat.getAreaLabel() != null && hSeat.getAreaLabel().equals(seat.getAreaLabel()))
                        .count();
                
                score += areaCount * 6.0; // 每个匹配的区域加6分
            }
            
            // 规则3：座位状态和可用性
            if (seat.getStatus() != null && seat.getStatus() == 0) {
                score += 20.0; // 可用座位加20分
            }
            
            // 规则4：座位评价
            LambdaQueryWrapper<SeatReview> reviewWrapper = new LambdaQueryWrapper<>();
            reviewWrapper.eq(SeatReview::getSeatId, seat.getId());
            List<SeatReview> reviews = seatReviewMapper.selectList(reviewWrapper);
            
            if (!reviews.isEmpty()) {
                double avgScore = reviews.stream()
                        .mapToDouble(r -> r.getOverallScore() != null ? r.getOverallScore() : 5.0)
                        .average()
                        .orElse(5.0);
                score += (avgScore / 10.0) * 10.0; // 归一化到0-10分
            } else {
                score += 5.0; // 默认中等评分
            }
            
            scores.put(seat.getId(), score);
        }
        
        // 4. 按分数排序返回前N个
        return scores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
    }

    @Override
    public String generatePersonalizedReason(Long studentId, Long seatId, String recommendType) {
        List<String> reasons = new ArrayList<>();
        Seat seat = seatService.getById(seatId);
        UserPreference userPreference = getUserPreference(studentId);
        
        if (seat == null) {
            return "位置良好";
        }
        
        // 基于推荐类型生成理由
        switch (recommendType) {
            case "COLLABORATIVE":
                reasons.add("与您学习习惯相似的同学也喜欢这个座位");
                // 检查是否有关注用户的因素
                Set<Long> followingSeats = getFollowingUsersPreferredSeats(studentId);
                if (followingSeats.contains(seatId)) {
                    reasons.add("您关注的同学也偏好类似座位");
                }
                break;
                
            case "CONTENT":
                reasons.add("这个座位的特征与您的偏好高度匹配");
                break;
                
            case "RULE":
            default:
                // 使用传统理由
                break;
        }
        
        // 添加座位特征理由
        if (userPreference != null) {
            if (userPreference.getPreferSocket() != null && seat.getHasSocket() != null 
                    && seat.getHasSocket().equals(userPreference.getPreferSocket())) {
                reasons.add(seat.getHasSocket() == 1 ? "带插座" : "不带插座");
            }
            
            if (userPreference.getPreferWindow() != null && seat.getIsWindow() != null 
                    && seat.getIsWindow().equals(userPreference.getPreferWindow())) {
                reasons.add(seat.getIsWindow() == 1 ? "靠窗" : "不靠窗");
            }
        }
        
        // 添加历史行为理由
        List<Reservation> historyReservations = getUserHistoryReservations(studentId, 10);
        if (!historyReservations.isEmpty()) {
            long sameAreaCount = historyReservations.stream()
                    .map(Reservation::getSeatId)
                    .map(seatService::getById)
                    .filter(hSeat -> hSeat != null && hSeat.getAreaLabel() != null && hSeat.getAreaLabel().equals(seat.getAreaLabel()))
                    .count();
            
            if (sameAreaCount > 0) {
                reasons.add(String.format("您常在%s区域学习", seat.getAreaLabel()));
            }
        }
        
        // 添加时间偏好理由
        List<StudyTimePreference> timePreferences = studyTimePreferenceMapper.findByStudentId(studentId);
        if (!timePreferences.isEmpty()) {
            LocalTime now = LocalTime.now();
            int currentHour = now.getHour();
            
            Optional<StudyTimePreference> currentPref = timePreferences.stream()
                    .filter(p -> p.getHourOfDay() != null && p.getHourOfDay() == currentHour)
                    .findFirst();
            
            if (currentPref.isPresent() && currentPref.get().getAvgEfficiencyScore() != null 
                    && currentPref.get().getAvgEfficiencyScore() > 60) {
                reasons.add("这个时段是您的高效学习时段");
            }
        }
        
        // 如果没有理由，添加默认理由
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

    @Override
    public UserPreference getUserPreference(Long studentId) {
        return userPreferenceService.lambdaQuery()
                .eq(UserPreference::getStudentId, studentId)
                .one();
    }

    @Override
    public boolean saveUserPreference(UserPreference userPreference) {
        UserPreference existingPreference = getUserPreference(userPreference.getStudentId());
        if (existingPreference != null) {
            userPreference.setId(existingPreference.getId());
        }
        return userPreferenceService.saveOrUpdate(userPreference);
    }

    @Override
    public void analyzeUserBehavior(Long studentId) {
        List<Reservation> historyReservations = getUserHistoryReservations(studentId, 20);
        if (historyReservations.isEmpty()) {
            return;
        }
        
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
        
        // 统计时间偏好
        Map<Integer, Long> hourCount = historyReservations.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getStartTime() != null ? r.getStartTime().getHour() : 9,
                        Collectors.counting()
                ));
        
        if (!hourCount.isEmpty()) {
            int preferHour = hourCount.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse(9);
            userPreference.setPreferTimeSlot(String.valueOf(preferHour));
        }
        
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
        List<Reservation> reservations = reservationService.lambdaQuery()
                .eq(Reservation::getSeatId, seatId)
                .eq(Reservation::getReserveDate, date)
                .in(Reservation::getStatus, 0, 1)
                .list();
        
        for (Reservation reservation : reservations) {
            LocalTime resStartTime = reservation.getStartTime();
            LocalTime resEndTime = reservation.getEndTime();
            
            if (resStartTime != null && resEndTime != null) {
                if (resStartTime.isBefore(endTime) && resEndTime.isAfter(startTime)) {
                    return false;
                }
            }
        }
        
        return true;
    }

    @Override
    public void logRecommendation(Long studentId, List<Long> recommendItems, String algorithmType, String contextInfo) {
        try {
            RecommendLog log = new RecommendLog();
            log.setStudentId(studentId);
            log.setRecommendType("SEAT");
            log.setAlgorithmType(algorithmType);
            log.setRecommendItems(new ObjectMapper().writeValueAsString(recommendItems));
            log.setRecommendDate(LocalDate.now());
            log.setRecommendHour(LocalTime.now().getHour());
            log.setContextInfo(contextInfo);
            log.setIsClicked(0);
            log.setIsBooked(0);
            log.setCreateTime(LocalDateTime.now());
            
            recommendLogMapper.insert(log);
        } catch (Exception e) {
            log.error("记录推荐日志失败: studentId={}", studentId, e);
        }
    }

    @Override
    public void updateUserSimilarities(Long studentId) {
        userSimilarityService.calculateAndSaveSimilarities(studentId);
    }
}
