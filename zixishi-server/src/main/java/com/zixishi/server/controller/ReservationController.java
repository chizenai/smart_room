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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservation")
public class ReservationController {

    @Resource
    private ReservationService reservationService;

    @Resource
    private SeatService seatService;

    // 创建预约
    @PostMapping
    @Transactional(rollbackFor = Exception.class)
    public R<Map<String, Object>> createReservation(@RequestBody Reservation reservation) {
        // 检查该学生在同一时间段内是否已经有预约
        LocalDate reserveDate = reservation.getReserveDate();
        LocalTime startTime = reservation.getStartTime();
        LocalTime endTime = reservation.getEndTime();

        // 检查0：验证时间有效性（提前检查）
        if (startTime == null || endTime == null || startTime.compareTo(endTime) >= 0) {
            return R.error("预约时间无效，结束时间必须晚于开始时间");
        }

        // 检查1：查询该学生是否有正在进行中的预约（待签到或已签到状态）
        // 学生可以在一天内预约多次，但必须等上一个预约结束后才能预约下一次
        Reservation activeReservation = reservationService.lambdaQuery()
                .eq(Reservation::getStudentId, reservation.getStudentId())
                .in(Reservation::getStatus, 0, 1) // 待签到或已签到状态
                .one();

        if (activeReservation != null) {
            String statusText = activeReservation.getStatus() == 0 ? "待签到" : "使用中";
            return R.error("您有一个" + statusText + "的预约尚未结束，请先完成或取消当前预约后再预约新座位");
        }

        // 检查2：查询该座位在同一日期是否有时间重叠的预约
        // 正确的时间重叠检查：A.start < B.end AND A.end > B.start
        List<Reservation> overlappingReservations = reservationService.lambdaQuery()
                .eq(Reservation::getSeatId, reservation.getSeatId())
                .eq(Reservation::getReserveDate, reserveDate)
                .in(Reservation::getStatus, 0, 1) // 待签到或已签到状态
                .lt(Reservation::getStartTime, endTime)
                .gt(Reservation::getEndTime, startTime)
                .list();

        if (!overlappingReservations.isEmpty()) {
            return R.error("该座位在所选时间段内已被预约，请选择其他时间段");
        }

        // 检查3：验证座位是否存在
        Seat seat = seatService.getById(reservation.getSeatId());
        if (seat == null) {
            return R.error("座位不存在");
        }

        // 生成预约编号
        String reservationNo = "RES" + System.currentTimeMillis();
        reservation.setReservationNo(reservationNo);
        // 设置预约状态为待签到
        reservation.setStatus(0);

        // 保存预约记录
        boolean success = reservationService.save(reservation);
        // 注意：不再直接更新座位状态，因为座位状态是根据预约记录动态计算的

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("success", success);
        result.put("reservationId", reservation.getId());
        result.put("reservationNo", reservation.getReservationNo());
        return R.ok(result);
    }

    // 取消预约
    @PutMapping("/cancel/{id}")
    @Transactional(rollbackFor = Exception.class)
    public R<Boolean> cancelReservation(@PathVariable Long id) {
        // 获取预约记录
        Reservation reservation = reservationService.getById(id);
        if (reservation == null) {
            return R.error("预约不存在");
        }
        
        // 检查预约状态，只有待签到或已签到状态才能取消
        if (reservation.getStatus() != 0 && reservation.getStatus() != 1) {
            return R.error("只能取消待签到或已签到的预约");
        }

        // 更新预约状态为取消
        reservation.setStatus(3); // 取消状态
        reservation.setCancelTime(LocalDateTime.now());
        boolean success = reservationService.updateById(reservation);
        // 注意：不再直接更新座位状态，因为座位状态是根据预约记录动态计算的
        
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

    @PostMapping("/{id}/check-out")
    public R<Boolean> checkOut(@PathVariable Long id, @RequestParam Long studentId) {
        try {
            boolean success = reservationService.checkOut(id, studentId);
            return R.ok(success);
        } catch (BusinessException e) {
            return R.error(e.getMessage());
        } catch (Exception e) {
            return R.error("签退失败：" + e.getMessage());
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
    @Transactional(rollbackFor = Exception.class)
    public R<Boolean> checkout(@PathVariable Long id) {
        // 获取预约记录
        Reservation reservation = reservationService.getById(id);
        if (reservation == null) {
            return R.error("预约不存在");
        }
        
        // 检查预约状态，只有已签到状态才能签退
        if (reservation.getStatus() != 1) {
            return R.error("只有已签到的预约才能签退");
        }
        
        // 更新预约状态为已结束
        reservation.setStatus(2); // 已结束状态
        reservation.setCheckoutTime(LocalDateTime.now());
        boolean success = reservationService.updateById(reservation);
        // 注意：不再直接更新座位状态，因为座位状态是根据预约记录动态计算的
        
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