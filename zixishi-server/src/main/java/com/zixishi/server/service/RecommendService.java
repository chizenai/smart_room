package com.zixishi.server.service;

import com.zixishi.server.entity.Reservation;
import com.zixishi.server.entity.Seat;
import com.zixishi.server.entity.UserPreference;
import com.zixishi.server.vo.RecommendSeatVO;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface RecommendService {

    /**
     * 基于用户偏好和历史行为推荐座位
     * @param studentId 学生ID
     * @param date 预约日期
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 推荐的座位列表
     */
    List<RecommendSeatVO> recommendSeats(Long studentId, LocalDate date, LocalTime startTime, LocalTime endTime);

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
}