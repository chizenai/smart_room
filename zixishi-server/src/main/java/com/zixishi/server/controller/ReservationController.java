package com.zixishi.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zixishi.server.common.R;
import com.zixishi.server.entity.Reservation;
import com.zixishi.server.entity.Seat;
import com.zixishi.server.service.ReservationService;
import com.zixishi.server.service.SeatService;
import com.zixishi.server.exception.BusinessException;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/reservation")
public class ReservationController {

    @Resource
    private ReservationService reservationService;

    @Resource
    private SeatService seatService;

    // 创建预约
    @PostMapping
    public R<Boolean> createReservation(@RequestBody Reservation reservation) {
        // 检查该学生在同一时间段内是否已经有预约
        LocalDate reserveDate = reservation.getReserveDate();
        LocalTime startTime = reservation.getStartTime();
        LocalTime endTime = reservation.getEndTime();

        // 检查1：查询该学生在同一日期是否有未完成的预约
        Reservation existingReservation = reservationService.lambdaQuery()
                .eq(Reservation::getStudentId, reservation.getStudentId())
                .eq(Reservation::getReserveDate, reserveDate)
                .in(Reservation::getStatus, 0, 1) // 待签到或已签到状态
                .one();

        if (existingReservation != null) {
            return R.error("该学生在同一日期已有预约，每天只能预约一次");
        }

        // 检查2：查询该座位在同一日期是否有时间重叠的预约
        List<Reservation> overlappingReservations = reservationService.lambdaQuery()
                .eq(Reservation::getSeatId, reservation.getSeatId())
                .eq(Reservation::getReserveDate, reserveDate)
                .in(Reservation::getStatus, 0, 1) // 待签到或已签到状态
                .and(wrapper -> wrapper
                        // 新预约的开始时间在已有预约的时间范围内
                        .or(w -> w.between(Reservation::getStartTime, startTime, endTime))
                        // 新预约的结束时间在已有预约的时间范围内
                        .or(w -> w.between(Reservation::getEndTime, startTime, endTime))
                        // 新预约完全包含已有预约
                        .or(w -> w.le(Reservation::getStartTime, startTime).ge(Reservation::getEndTime, endTime))
                )
                .list();

        if (!overlappingReservations.isEmpty()) {
            return R.error("该座位在所选时间段内已被预约，请选择其他时间段");
        }

        // 检查3：验证座位是否为空闲状态
        Seat seat = seatService.getById(reservation.getSeatId());
        if (seat == null) {
            return R.error("座位不存在");
        }
        if (seat.getStatus() != null && seat.getStatus() != 0) {
            return R.error("该座位已被占用或已预约，无法预约");
        }

        // 检查4：验证时间有效性
        if (startTime == null || endTime == null || startTime.compareTo(endTime) >= 0) {
            return R.error("预约时间无效，结束时间必须晚于开始时间");
        }

        // 生成预约编号
        String reservationNo = "RES" + System.currentTimeMillis();
        reservation.setReservationNo(reservationNo);
        // 设置预约状态为待签到
        reservation.setStatus(0);

        // 开始事务
        boolean success = false;
        try {
            // 保存预约记录
            success = reservationService.save(reservation);
            if (success) {
                // 更新座位状态为已预约
                Seat seatUpdate = new Seat();
                seatUpdate.setId(reservation.getSeatId());
                seatUpdate.setStatus(1); // 已预约状态
                seatService.updateById(seatUpdate);
            }
        } catch (Exception e) {
            // 发生异常，回滚事务
            success = false;
            return R.error("预约失败：" + e.getMessage());
        }

        return R.ok(success);
    }

    // 取消预约
    @PutMapping("/cancel/{id}")
    public R<Boolean> cancelReservation(@PathVariable Long id) {
        // 开始事务
        boolean success = false;
        try {
            // 获取预约记录
            Reservation reservation = reservationService.getById(id);
            if (reservation != null) {
                // 检查预约状态，只有待签到或已签到状态才能取消
                if (reservation.getStatus() != 0 && reservation.getStatus() != 1) {
                    return R.error("只能取消待签到或已签到的预约");
                }

                // 更新预约状态为取消
                reservation.setStatus(3); // 取消状态
                reservation.setCancelTime(LocalDateTime.now());
                success = reservationService.updateById(reservation);
                if (success) {
                    // 更新座位状态为空闲（0）
                    Seat seat = new Seat();
                    seat.setId(reservation.getSeatId());
                    seat.setStatus(0); // 空闲状态
                    seatService.updateById(seat);
                }
            } else {
                return R.error("预约不存在");
            }
        } catch (Exception e) {
            // 发生异常，回滚事务
            success = false;
            return R.error("取消预约失败：" + e.getMessage());
        }
        return R.ok(success);
    }

    // 新的签到接口 - 支持身份验证和时间检查
    @PostMapping("/{id}/check-in")
    public R<Boolean> checkIn(@PathVariable Long id, @RequestParam Long studentId) {
        try {
            boolean success = reservationService.checkIn(id, studentId);
            return R.ok(success);
        } catch (BusinessException e) {
            return R.error(e.getMessage());
        } catch (Exception e) {
            return R.error("签到失败：" + e.getMessage());
        }
    }

    // 保持原有的简单签到接口以防兼容性问题
    @PutMapping("/checkin/{id}")
    public R<Boolean> checkin(@PathVariable Long id) {
        Reservation reservation = new Reservation();
        reservation.setId(id);
        reservation.setStatus(1); // 已签到状态
        reservation.setCheckinTime(LocalDateTime.now());
        boolean success = reservationService.updateById(reservation);
        return R.ok(success);
    }

    // 学生签退
    @PutMapping("/checkout/{id}")
    public R<Boolean> checkout(@PathVariable Long id) {
        // 开始事务
        boolean success = false;
        try {
            // 获取预约记录
            Reservation reservation = reservationService.getById(id);
            if (reservation != null) {
                // 更新预约状态为已结束
                reservation.setStatus(2); // 已结束状态
                reservation.setCheckoutTime(LocalDateTime.now());
                success = reservationService.updateById(reservation);
                if (success) {
                    // 更新座位状态为可用（0）
                    Seat seat = new Seat();
                    seat.setId(reservation.getSeatId());
                    seat.setStatus(0);
                    seatService.updateById(seat);
                }
            }
        } catch (Exception e) {
            // 发生异常，回滚事务
            success = false;
        }
        return R.ok(success);
    }

    // 根据学生ID查询预约记录
    @GetMapping("/student/{studentId}")
    public R<List<Reservation>> getReservationByStudentId(@PathVariable Long studentId) {
        List<Reservation> reservationList = reservationService.lambdaQuery()
                .eq(Reservation::getStudentId, studentId)
                .orderByDesc(Reservation::getCreateTime)
                .list();
        return R.ok(reservationList);
    }

    // 根据学生ID分页查询预约记录
    @GetMapping("/student/page/{studentId}")
    public R<Page<Reservation>> getReservationPageByStudentId(@PathVariable Long studentId,
                                                              @RequestParam Integer pageNum,
                                                              @RequestParam Integer pageSize) {
        Page<Reservation> page = new Page<>(pageNum, pageSize);
        reservationService.lambdaQuery()
                .eq(Reservation::getStudentId, studentId)
                .orderByDesc(Reservation::getCreateTime)
                .page(page);
        return R.ok(page);
    }

    // 根据座位ID和日期查询预约情况
    @GetMapping("/seat/{seatId}/{date}")
    public R<List<Reservation>> getReservationBySeatIdAndDate(@PathVariable Long seatId, @PathVariable LocalDate date) {
        List<Reservation> reservationList = reservationService.lambdaQuery()
                .eq(Reservation::getSeatId, seatId)
                .eq(Reservation::getReserveDate, date)
                .list();
        return R.ok(reservationList);
    }

    // 分页查询所有预约记录（管理员用）
    @GetMapping("/page")
    public R<Page<Reservation>> getReservationPage(@RequestParam Integer pageNum,
                                                  @RequestParam Integer pageSize,
                                                  @RequestParam(required = false) Long studentId,
                                                  @RequestParam(required = false) Long roomId) {
        Page<Reservation> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Reservation> queryWrapper = new LambdaQueryWrapper<>();
        if (studentId != null) {
            queryWrapper.eq(Reservation::getStudentId, studentId);
        }
        if (roomId != null) {
            queryWrapper.eq(Reservation::getRoomId, roomId);
        }
        queryWrapper.orderByDesc(Reservation::getCreateTime);
        reservationService.page(page, queryWrapper);
        return R.ok(page);
    }

    // 根据ID获取预约详情
    @GetMapping("/{id}")
    public R<Reservation> getReservationById(@PathVariable Long id) {
        Reservation reservation = reservationService.getById(id);
        return R.ok(reservation);
    }

    // 查询学生当前有效的预约
    @GetMapping("/current/{studentId}")
    public R<Reservation> getCurrentReservation(@PathVariable Long studentId) {
        LocalDate today = LocalDate.now();
        Reservation reservation = reservationService.lambdaQuery()
                .eq(Reservation::getStudentId, studentId)
                .eq(Reservation::getReserveDate, today)
                .in(Reservation::getStatus, 0, 1) // 待签到或已签到状态
                .orderByDesc(Reservation::getCreateTime)
                .one();
        return R.ok(reservation);
    }
}