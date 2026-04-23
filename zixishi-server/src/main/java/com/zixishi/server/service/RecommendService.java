package com.zixishi.server.service;

import com.zixishi.server.entity.Reservation;
import com.zixishi.server.entity.UserPreference;
import com.zixishi.server.vo.RecommendSeatVO;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

public interface RecommendService {

    /**
     * 基于用户偏好和历史行为推荐座位（使用混合推荐算法）
     * @param studentId 学生ID
     * @param date 预约日期
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 推荐的座位列表
     */
    List<RecommendSeatVO> recommendSeats(Long studentId, LocalDate date, LocalTime startTime, LocalTime endTime);

    /**
     * 基于协同过滤算法推荐座位
     * @param studentId 学生ID
     * @param date 预约日期
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param limit 推荐数量
     * @return 推荐的座位列表（带分数）
     */
    Map<Long, Double> getCollaborativeRecommendations(Long studentId, LocalDate date, LocalTime startTime, LocalTime endTime, int limit);

    /**
     * 基于内容推荐算法推荐座位
     * @param studentId 学生ID
     * @param date 预约日期
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param limit 推荐数量
     * @return 推荐的座位列表（带分数）
     */
    Map<Long, Double> getContentBasedRecommendations(Long studentId, LocalDate date, LocalTime startTime, LocalTime endTime, int limit);

    /**
     * 基于规则推荐算法推荐座位
     * @param studentId 学生ID
     * @param date 预约日期
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param limit 推荐数量
     * @return 推荐的座位列表（带分数）
     */
    Map<Long, Double> getRuleBasedRecommendations(Long studentId, LocalDate date, LocalTime startTime, LocalTime endTime, int limit);

    /**
     * 生成个性化推荐理由
     * @param studentId 学生ID
     * @param seatId 座位ID
     * @param recommendType 推荐类型
     * @return 推荐理由
     */
    String generatePersonalizedReason(Long studentId, Long seatId, String recommendType);

    /**
     * 获取用户偏好
     * @param studentId 学生ID
     * @return 用户偏好
     */
    UserPreference getUserPreference(Long studentId);

    /**
     * 保存用户偏好
     * @param userPreference 用户偏好
     * @return 是否保存成功
     */
    boolean saveUserPreference(UserPreference userPreference);

    /**
     * 分析用户历史行为，更新用户偏好
     * @param studentId 学生ID
     */
    void analyzeUserBehavior(Long studentId);

    /**
     * 获取用户历史预约记录
     * @param studentId 学生ID
     * @param limit 记录数量限制
     * @return 历史预约记录列表
     */
    List<Reservation> getUserHistoryReservations(Long studentId, int limit);

    /**
     * 检查座位在指定时间段是否可用
     * @param seatId 座位ID
     * @param date 日期
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 是否可用
     */
    boolean isSeatAvailable(Long seatId, LocalDate date, LocalTime startTime, LocalTime endTime);

    /**
     * 记录推荐日志
     * @param studentId 学生ID
     * @param recommendItems 推荐的项目
     * @param algorithmType 算法类型
     * @param contextInfo 上下文信息
     */
    void logRecommendation(Long studentId, List<Long> recommendItems, String algorithmType, String contextInfo);

    /**
     * 更新用户相似度（定时任务调用）
     * @param studentId 学生ID
     */
    void updateUserSimilarities(Long studentId);
}