package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.Reservation;

import java.time.LocalDateTime;

public interface ReservationService extends IService<Reservation> {

    /**
     * 用户签到
     * @param reservationId 预约ID
     * @param studentId 学生ID
     * @return 签到结果
     */
    boolean checkIn(Long reservationId, Long studentId);

    /**
     * 用户签退
     * @param reservationId 预约ID
     * @param studentId 学生ID
     * @return 签退结果
     */
    boolean checkOut(Long reservationId, Long studentId);

    /**
     * 自动释放超时未签到的预约
     * @return 释放的预约数量
     */
    int releaseOverdueReservations();
}
