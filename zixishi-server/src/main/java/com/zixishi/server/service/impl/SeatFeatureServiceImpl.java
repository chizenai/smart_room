package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.*;
import com.zixishi.server.mapper.*;
import com.zixishi.server.service.SeatFeatureService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeatFeatureServiceImpl extends ServiceImpl<SeatFeatureMapper, SeatFeature> implements SeatFeatureService {

    private final SeatFeatureMapper seatFeatureMapper;
    private final SeatMapper seatMapper;
    private final ReservationMapper reservationMapper;
    private final UserPreferenceMapper userPreferenceMapper;
    private final StudyTimePreferenceMapper studyTimePreferenceMapper;
    private final SeatReviewMapper seatReviewMapper;

    @Override
    public List<SeatFeature> getSeatFeatures(Long seatId) {
        return seatFeatureMapper.findActiveFeaturesBySeatId(seatId);
    }

    @Override
    public Map<String, Object> getSeatFeatureVector(Long seatId) {
        Map<String, Object> featureVector = new HashMap<>();
        
        // 1. 基础座位信息
        Seat seat = seatMapper.selectById(seatId);
        if (seat != null) {
            featureVector.put("hasSocket", seat.getHasSocket() != null ? seat.getHasSocket() : 0);
            featureVector.put("isWindow", seat.getIsWindow() != null ? seat.getIsWindow() : 0);
            featureVector.put("areaLabel", seat.getAreaLabel() != null ? seat.getAreaLabel() : "default");
            featureVector.put("status", seat.getStatus() != null ? seat.getStatus() : 0);
        }

        // 2. 统计特征
        // 获取座位的历史预约统计
        LambdaQueryWrapper<Reservation> reservationWrapper = new LambdaQueryWrapper<>();
        reservationWrapper.eq(Reservation::getSeatId, seatId);
        long reservationCount = reservationMapper.selectCount(reservationWrapper);
        featureVector.put("reservationCount", reservationCount);

        // 3. 评价特征
        LambdaQueryWrapper<SeatReview> reviewWrapper = new LambdaQueryWrapper<>();
        reviewWrapper.eq(SeatReview::getSeatId, seatId);
        List<SeatReview> reviews = seatReviewMapper.selectList(reviewWrapper);
        
        if (!reviews.isEmpty()) {
            double avgOverallScore = reviews.stream()
                    .mapToDouble(r -> r.getOverallScore() != null ? r.getOverallScore() : 0)
                    .average()
                    .orElse(0.0);
            featureVector.put("avgOverallScore", avgOverallScore);
            
            double avgQuietScore = reviews.stream()
                    .mapToDouble(r -> r.getQuietScore() != null ? r.getQuietScore() : 0)
                    .average()
                    .orElse(0.0);
            featureVector.put("avgQuietScore", avgQuietScore);
            
            double avgComfortScore = reviews.stream()
                    .mapToDouble(r -> r.getComfortScore() != null ? r.getComfortScore() : 0)
                    .average()
                    .orElse(0.0);
            featureVector.put("avgComfortScore", avgComfortScore);
            
            double avgLightScore = reviews.stream()
                    .mapToDouble(r -> r.getLightScore() != null ? r.getLightScore() : 0)
                    .average()
                    .orElse(0.0);
            featureVector.put("avgLightScore", avgLightScore);
        } else {
            featureVector.put("avgOverallScore", 5.0); // 默认中等评分
            featureVector.put("avgQuietScore", 5.0);
            featureVector.put("avgComfortScore", 5.0);
            featureVector.put("avgLightScore", 5.0);
        }

        // 4. 动态特征（来自seat_feature表）
        List<SeatFeature> features = getSeatFeatures(seatId);
        for (SeatFeature feature : features) {
            if ("NUMERICAL".equals(feature.getFeatureType())) {
                try {
                    featureVector.put(feature.getFeatureName(), Double.parseDouble(feature.getFeatureValue()));
                } catch (NumberFormatException e) {
                    featureVector.put(feature.getFeatureName(), feature.getFeatureValue());
                }
            } else {
                featureVector.put(feature.getFeatureName(), feature.getFeatureValue());
            }
        }

        return featureVector;
    }

    @Override
    public double calculateSeatSimilarity(Long seatId1, Long seatId2) {
        Map<String, Object> vec1 = getSeatFeatureVector(seatId1);
        Map<String, Object> vec2 = getSeatFeatureVector(seatId2);

        // 计算余弦相似度
        Set<String> allKeys = new HashSet<>();
        allKeys.addAll(vec1.keySet());
        allKeys.addAll(vec2.keySet());

        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (String key : allKeys) {
            Object val1 = vec1.get(key);
            Object val2 = vec2.get(key);

            // 处理数值类型
            if (val1 instanceof Number && val2 instanceof Number) {
                double v1 = ((Number) val1).doubleValue();
                double v2 = ((Number) val2).doubleValue();
                dotProduct += v1 * v2;
                norm1 += v1 * v1;
                norm2 += v2 * v2;
            }
            // 处理布尔/整数类型（1或0）
            else if (val1 instanceof Integer && val2 instanceof Integer) {
                double v1 = ((Integer) val1).doubleValue();
                double v2 = ((Integer) val2).doubleValue();
                dotProduct += v1 * v2;
                norm1 += v1 * v1;
                norm2 += v2 * v2;
            }
            // 处理字符串类型（分类特征）
            else if (val1 instanceof String && val2 instanceof String) {
                // 相同则加1，不同则加0
                if (val1.equals(val2)) {
                    dotProduct += 1.0;
                    norm1 += 1.0;
                    norm2 += 1.0;
                } else {
                    norm1 += 1.0;
                    norm2 += 1.0;
                }
            }
        }

        if (norm1 == 0 || norm2 == 0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    @Override
    public List<Long> getSimilarSeats(Long seatId, int limit) {
        // 获取所有座位
        List<Seat> allSeats = seatMapper.selectList(null);
        
        if (allSeats == null || allSeats.isEmpty()) {
            return new ArrayList<>();
        }

        // 计算与目标座位的相似度
        Map<Long, Double> seatSimilarities = new HashMap<>();
        
        for (Seat seat : allSeats) {
            if (!seat.getId().equals(seatId)) {
                double similarity = calculateSeatSimilarity(seatId, seat.getId());
                seatSimilarities.put(seat.getId(), similarity);
            }
        }

        // 按相似度排序返回
        return seatSimilarities.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    @Override
    public List<Long> getContentBasedRecommendSeats(Long userId, int limit) {
        // 1. 获取用户偏好
        UserPreference userPreference = userPreferenceMapper.selectOne(
                new LambdaQueryWrapper<UserPreference>().eq(UserPreference::getStudentId, userId)
        );

        // 2. 获取用户时间偏好
        List<StudyTimePreference> timePreferences = studyTimePreferenceMapper.findByStudentId(userId);

        // 3. 获取用户历史喜欢的座位
        Set<Long> likedSeats = getUserLikedSeats(userId);

        // 4. 获取所有座位
        List<Seat> allSeats = seatMapper.selectList(null);
        if (allSeats == null || allSeats.isEmpty()) {
            return new ArrayList<>();
        }

        // 5. 计算每个座位的内容推荐分数
        Map<Long, Double> seatScores = new HashMap<>();

        for (Seat seat : allSeats) {
            double score = calculateContentScore(seat, userPreference, timePreferences, likedSeats);
            seatScores.put(seat.getId(), score);
        }

        // 6. 按分数排序返回
        return seatScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * 计算内容推荐分数
     */
    private double calculateContentScore(Seat seat, UserPreference userPreference, 
                                          List<StudyTimePreference> timePreferences,
                                          Set<Long> likedSeats) {
        double score = 0.0;

        // 1. 用户偏好匹配（权重：0.4）
        if (userPreference != null) {
            // 插座偏好
            if (userPreference.getPreferSocket() != null && seat.getHasSocket() != null) {
                if (seat.getHasSocket().equals(userPreference.getPreferSocket())) {
                    score += 20.0;
                }
            }

            // 靠窗偏好
            if (userPreference.getPreferWindow() != null && seat.getIsWindow() != null) {
                if (seat.getIsWindow().equals(userPreference.getPreferWindow())) {
                    score += 20.0;
                }
            }
        }

        // 2. 与喜欢的座位相似度（权重：0.4）
        if (!likedSeats.isEmpty()) {
            double avgSimilarity = likedSeats.stream()
                    .mapToDouble(likedSeatId -> calculateSeatSimilarity(seat.getId(), likedSeatId))
                    .average()
                    .orElse(0.0);
            score += avgSimilarity * 40.0;
        }

        // 3. 座位状态和评分（权重：0.2）
        if (seat.getStatus() != null && seat.getStatus() == 0) {
            score += 10.0; // 可用座位加分
        }

        // 4. 座位评价评分
        LambdaQueryWrapper<SeatReview> reviewWrapper = new LambdaQueryWrapper<>();
        reviewWrapper.eq(SeatReview::getSeatId, seat.getId());
        List<SeatReview> reviews = seatReviewMapper.selectList(reviewWrapper);
        
        if (!reviews.isEmpty()) {
            double avgScore = reviews.stream()
                    .mapToDouble(r -> r.getOverallScore() != null ? r.getOverallScore() : 0)
                    .average()
                    .orElse(0.0);
            score += (avgScore / 10.0) * 10.0; // 归一化到0-10分
        } else {
            score += 5.0; // 默认中等评分
        }

        return score;
    }

    /**
     * 获取用户喜欢的座位（基于历史预约）
     */
    private Set<Long> getUserLikedSeats(Long userId) {
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getStudentId, userId)
                .orderByDesc(Reservation::getCreateTime)
                .last("LIMIT 10");
        List<Reservation> reservations = reservationMapper.selectList(wrapper);
        
        return reservations.stream()
                .map(Reservation::getSeatId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initializeAllSeatFeatures() {
        List<Seat> allSeats = seatMapper.selectList(null);
        
        if (allSeats == null || allSeats.isEmpty()) {
            log.info("没有找到座位，跳过初始化");
            return;
        }

        int count = 0;
        for (Seat seat : allSeats) {
            // 检查是否已有特征
            List<SeatFeature> existing = getSeatFeatures(seat.getId());
            if (!existing.isEmpty()) {
                continue;
            }

            // 创建基础特征
            if (seat.getHasSocket() != null) {
                SeatFeature socketFeature = new SeatFeature();
                socketFeature.setSeatId(seat.getId());
                socketFeature.setFeatureName("hasSocket");
                socketFeature.setFeatureValue(seat.getHasSocket().toString());
                socketFeature.setFeatureType("BOOLEAN");
                socketFeature.setWeight(0.15);
                socketFeature.setIsActive(1);
                this.save(socketFeature);
            }

            if (seat.getIsWindow() != null) {
                SeatFeature windowFeature = new SeatFeature();
                windowFeature.setSeatId(seat.getId());
                windowFeature.setFeatureName("isWindow");
                windowFeature.setFeatureValue(seat.getIsWindow().toString());
                windowFeature.setFeatureType("BOOLEAN");
                windowFeature.setWeight(0.15);
                windowFeature.setIsActive(1);
                this.save(windowFeature);
            }

            if (seat.getAreaLabel() != null) {
                SeatFeature areaFeature = new SeatFeature();
                areaFeature.setSeatId(seat.getId());
                areaFeature.setFeatureName("areaLabel");
                areaFeature.setFeatureValue(seat.getAreaLabel());
                areaFeature.setFeatureType("CATEGORICAL");
                areaFeature.setWeight(0.10);
                areaFeature.setIsActive(1);
                this.save(areaFeature);
            }

            count++;
        }

        log.info("完成座位特征初始化，共初始化 {} 个座位", count);
    }
}
