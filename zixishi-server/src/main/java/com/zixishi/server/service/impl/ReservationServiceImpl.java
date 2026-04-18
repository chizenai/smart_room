package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.Reservation;
import com.zixishi.server.entity.Seat;
import com.zixishi.server.entity.Student;
import com.zixishi.server.enums.PointsSource;
import com.zixishi.server.enums.ReservationStatus;
import com.zixishi.server.enums.SeatStatus;
import com.zixishi.server.exception.BusinessException;
import com.zixishi.server.mapper.ReservationMapper;
import com.zixishi.server.mapper.SeatMapper;
import com.zixishi.server.mapper.StudentMapper;
import com.zixishi.server.service.PointsTransactionService;
import com.zixishi.server.service.ReservationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationServiceImpl extends ServiceImpl<ReservationMapper, Reservation> implements ReservationService {

    private final SeatMapper seatMapper;
    private final StudentMapper studentMapper;
    private final PointsTransactionService pointsTransactionService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean checkIn(Long reservationId, Long studentId) {
        // 1. 查询预约记录
        Reservation reservation = getById(reservationId);
        if (reservation == null) {
            throw new BusinessException("RESERVATION_NOT_FOUND", "预约记录不存在");
        }

        // 2. 验证预约所属学生
        if (!reservation.getStudentId().equals(studentId)) {
            throw new BusinessException("PERMISSION_DENIED", "无权操作他人的预约");
        }

        // 3. 验证预约状态
        if (!ReservationStatus.PENDING.getCode().equals(reservation.getStatus())) {
            throw new BusinessException("INVALID_STATUS",
                "当前预约状态为：" + ReservationStatus.fromCode(reservation.getStatus()).getDescription() + "，无法签到");
        }

        // 4. 验证预约日期和时间
        LocalDate today = LocalDate.now();
        if (!today.equals(reservation.getReserveDate())) {
            throw new BusinessException("INVALID_DATE", "只能签到当天的预约");
        }

        // 5. 验证签到时间窗口（预约开始时间前后15分钟内）
        LocalTime now = LocalTime.now();
        LocalTime startTime = reservation.getStartTime();

        // 计算时间差（分钟）
        long minutesDiff = Duration.between(startTime, now).toMinutes();

        // 允许签到的时间窗口：开始时间前15分钟到开始时间后15分钟
        if (minutesDiff < -15 || minutesDiff > 15) {
            if (minutesDiff < -15) {
                throw new BusinessException("TOO_EARLY",
                    String.format("签到时间未到，请在预约开始时间前15分钟内签到。预约开始时间：%s", startTime));
            } else {
                throw new BusinessException("TOO_LATE",
                    String.format("已超过签到时间，请在预约开始时间后15分钟内签到。预约开始时间：%s", startTime));
            }
        }

        // 6. 更新预约状态为已签到
        LambdaUpdateWrapper<Reservation> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Reservation::getId, reservationId)
                    .eq(Reservation::getStatus, ReservationStatus.PENDING.getCode()) // 乐观锁
                    .set(Reservation::getStatus, ReservationStatus.CHECKED_IN.getCode())
                    .set(Reservation::getCheckinTime, LocalDateTime.now());

        boolean updated = update(updateWrapper);
        if (!updated) {
            throw new BusinessException("UPDATE_FAILED", "签到失败，请重试");
        }

        // 7. 更新座位状态为使用中
        LambdaUpdateWrapper<Seat> seatUpdateWrapper = new LambdaUpdateWrapper<>();
        seatUpdateWrapper.eq(Seat::getId, reservation.getSeatId())
                        .set(Seat::getStatus, SeatStatus.IN_USE.getCode());

        seatMapper.update(null, seatUpdateWrapper);

        log.info("用户签到成功：预约ID={}, 学生ID={}, 座位ID={}",
                reservationId, studentId, reservation.getSeatId());

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean checkOut(Long reservationId, Long studentId) {
        Reservation reservation = getById(reservationId);
        if (reservation == null) {
            throw new BusinessException("RESERVATION_NOT_FOUND", "预约记录不存在");
        }

        if (!reservation.getStudentId().equals(studentId)) {
            throw new BusinessException("PERMISSION_DENIED", "无权操作他人的预约");
        }

        if (!ReservationStatus.CHECKED_IN.getCode().equals(reservation.getStatus())) {
            throw new BusinessException("INVALID_STATUS",
                "当前预约状态为：" + ReservationStatus.fromCode(reservation.getStatus()).getDescription() + "，无法签退");
        }

        LambdaUpdateWrapper<Reservation> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Reservation::getId, reservationId)
                    .eq(Reservation::getStatus, ReservationStatus.CHECKED_IN.getCode())
                    .set(Reservation::getStatus, ReservationStatus.FINISHED.getCode())
                    .set(Reservation::getCheckoutTime, LocalDateTime.now());

        boolean updated = update(updateWrapper);
        if (!updated) {
            throw new BusinessException("UPDATE_FAILED", "签退失败，请重试");
        }

        LambdaUpdateWrapper<Seat> seatUpdateWrapper = new LambdaUpdateWrapper<>();
        seatUpdateWrapper.eq(Seat::getId, reservation.getSeatId())
                        .set(Seat::getStatus, SeatStatus.AVAILABLE.getCode());

        seatMapper.update(null, seatUpdateWrapper);

        pointsTransactionService.addPoints(studentId, PointsSource.RESERVATION_COMPLETE, reservationId);

        log.info("用户签退成功：预约ID={}, 学生ID={}, 座位ID={}, 获得积分={}",
                reservationId, studentId, reservation.getSeatId(), PointsSource.RESERVATION_COMPLETE.getPoints());

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int releaseOverdueReservations() {
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        LocalTime currentTime = now.toLocalTime();

        // 查询需要释放的预约：状态为待签到，且预约开始时间已过15分钟
        LambdaQueryWrapper<Reservation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Reservation::getStatus, ReservationStatus.PENDING.getCode())
                   .eq(Reservation::getReserveDate, today)
                   .le(Reservation::getStartTime, currentTime.minusMinutes(15));

        List<Reservation> overdueReservations = list(queryWrapper);

        if (overdueReservations.isEmpty()) {
            return 0;
        }

        int releasedCount = 0;
        for (Reservation reservation : overdueReservations) {
            try {
                // 1. 更新预约状态为违约
                LambdaUpdateWrapper<Reservation> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(Reservation::getId, reservation.getId())
                            .set(Reservation::getStatus, ReservationStatus.VIOLATION.getCode())
                            .set(Reservation::getUpdateTime, now);

                update(updateWrapper);

                // 2. 释放座位状态
                LambdaUpdateWrapper<Seat> seatUpdateWrapper = new LambdaUpdateWrapper<>();
                seatUpdateWrapper.eq(Seat::getId, reservation.getSeatId())
                                .set(Seat::getStatus, SeatStatus.AVAILABLE.getCode())
                                .set(Seat::getUpdateTime, now);

                seatMapper.update(null, seatUpdateWrapper);

                // 3. 扣除学生信用分
                deductCreditScore(reservation.getStudentId(), 10, "预约超时未签到");

                releasedCount++;

                log.warn("预约超时自动释放：预约ID={}, 学生ID={}, 座位ID={}, 预约时间={}",
                        reservation.getId(), reservation.getStudentId(),
                        reservation.getSeatId(), reservation.getStartTime());

            } catch (Exception e) {
                log.error("释放超时预约失败：预约ID={}", reservation.getId(), e);
            }
        }

        log.info("定时任务释放超时预约完成：共处理{}个预约", releasedCount);
        return releasedCount;
    }

    /**
     * 扣除学生信用分
     * @param studentId 学生ID
     * @param points 扣除分数
     * @param reason 扣分原因
     */
    private void deductCreditScore(Long studentId, Integer points, String reason) {
        try {
            Student student = studentMapper.selectById(studentId);
            if (student == null) {
                log.error("学生不存在：studentId={}", studentId);
                return;
            }

            // 如果信用分为null，初始化为100分
            Integer currentScore = student.getCreditScore() != null ? student.getCreditScore() : 100;
            Integer newScore = Math.max(0, currentScore - points); // 最低为0分

            // 更新学生信用分
            LambdaUpdateWrapper<Student> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Student::getId, studentId)
                        .set(Student::getCreditScore, newScore)
                        .set(Student::getUpdateTime, LocalDateTime.now());

            int updated = studentMapper.update(null, updateWrapper);

            if (updated > 0) {
                log.warn("信用分扣减：学生ID={}, 扣除{}分, 原分数={}, 新分数={}, 原因={}",
                        studentId, points, currentScore, newScore, reason);

                // 检查是否需要限制预约
                checkAndUpdateReservationRestriction(studentId, newScore);
            }

        } catch (Exception e) {
            log.error("扣减信用分失败：studentId={}, points={}", studentId, points, e);
        }
    }

    /**
     * 检查并更新预约限制
     * @param studentId 学生ID
     * @param creditScore 当前信用分
     */
    private void checkAndUpdateReservationRestriction(Long studentId, Integer creditScore) {
        try {
            // 信用分低于60分时限制预约7天
            if (creditScore < 60) {
                LocalDateTime now = LocalDateTime.now();
                LocalDateTime banEndTime = now.plusDays(7);

                LambdaUpdateWrapper<Student> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(Student::getId, studentId)
                            .set(Student::getBanStartTime, now)
                            .set(Student::getBanEndTime, banEndTime)
                            .set(Student::getUpdateTime, now);

                studentMapper.update(null, updateWrapper);

                log.warn("学生预约权限已被限制：studentId={}, creditScore={}, 限制结束时间={}",
                        studentId, creditScore, banEndTime);
            }
        } catch (Exception e) {
            log.error("更新预约限制失败：studentId={}, creditScore={}", studentId, creditScore, e);
        }
    }
}
