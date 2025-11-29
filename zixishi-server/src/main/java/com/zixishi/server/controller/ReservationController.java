package com.zixishi.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zixishi.server.common.R;
import com.zixishi.server.entity.Reservation;
import com.zixishi.server.entity.Seat;
import com.zixishi.server.service.ReservationService;
import com.zixishi.server.service.SeatService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
                // 更新座位状态为占用（2）
                Seat seat = new Seat();
                seat.setId(reservation.getSeatId());
                seat.setStatus(2);
                seatService.updateById(seat);
            }
        } catch (Exception e) {
            // 发生异常，回滚事务
            success = false;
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
                // 更新预约状态为取消
                reservation.setStatus(2); // 取消状态
                reservation.setCancelTime(LocalDateTime.now());
                success = reservationService.updateById(reservation);
                if (success) {
                    // 更新座位状态为空闲（1）
                    Seat seat = new Seat();
                    seat.setId(reservation.getSeatId());
                    seat.setStatus(1);
                    seatService.updateById(seat);
                }
            }
        } catch (Exception e) {
            // 发生异常，回滚事务
            success = false;
        }
        return R.ok(success);
    }

    // 学生签到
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
                // 更新预约状态为已完成
                reservation.setStatus(3); // 已完成状态
                reservation.setCheckoutTime(LocalDateTime.now());
                success = reservationService.updateById(reservation);
                if (success) {
                    // 更新座位状态为空闲（1）
                    Seat seat = new Seat();
                    seat.setId(reservation.getSeatId());
                    seat.setStatus(1);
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