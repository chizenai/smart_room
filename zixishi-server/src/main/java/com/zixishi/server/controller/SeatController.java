package com.zixishi.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zixishi.server.common.R;
import com.zixishi.server.entity.Reservation;
import com.zixishi.server.entity.Seat;
import com.zixishi.server.entity.Student;
import com.zixishi.server.mapper.StudentMapper;
import com.zixishi.server.service.ReservationService;
import com.zixishi.server.service.SeatService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seat")
public class SeatController {

    @Resource
    private SeatService seatService;
    
    @Resource
    private ReservationService reservationService;
    
    @Resource
    private StudentMapper studentMapper;

    // 根据自习室ID获取座位列表（支持按时间段过滤）
    @GetMapping("/list/{roomId}")
    public R<List<Map<String, Object>>> getSeatListByRoomId(
            @PathVariable Long roomId,
            @RequestParam(required = false) LocalDate date,
            @RequestParam(required = false) LocalTime startTime,
            @RequestParam(required = false) LocalTime endTime) {
        
        List<Seat> seatList = seatService.lambdaQuery()
                .eq(Seat::getRoomId, roomId)
                .list();
        
        // 如果没有传日期，默认使用今天
        LocalDate queryDate = date != null ? date : LocalDate.now();
        
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        
        for (Seat seat : seatList) {
            Map<String, Object> seatInfo = new java.util.HashMap<>();
            seatInfo.put("id", seat.getId());
            seatInfo.put("roomId", seat.getRoomId());
            seatInfo.put("seatNo", seat.getSeatNo());
            seatInfo.put("rowNo", seat.getRowNo());
            seatInfo.put("colNo", seat.getColNo());
            seatInfo.put("hasSocket", seat.getHasSocket());
            seatInfo.put("isWindow", seat.getIsWindow());
            seatInfo.put("status", seat.getStatus());
            seatInfo.put("reservationId", null);
            seatInfo.put("reservedByStudentId", null);
            seatInfo.put("reservationStartTime", null);
            seatInfo.put("reservationEndTime", null);
            seatInfo.put("hasSpecialSeatMark", false);
            seatInfo.put("specialSeatIcon", null);
            seatInfo.put("specialSeatInitial", null);
            
            // 如果座位本身是维护中(3)或不可用(4)状态，保持原状态不变
            if (seat.getStatus() != null && (seat.getStatus() == 3 || seat.getStatus() == 4)) {
                result.add(seatInfo);
                continue;
            }
            
            // 查询该座位在指定日期是否有有效的预约
            List<Reservation> reservations = reservationService.lambdaQuery()
                    .eq(Reservation::getSeatId, seat.getId())
                    .eq(Reservation::getReserveDate, queryDate)
                    .in(Reservation::getStatus, 0, 1) // 待签到或已签到状态
                    .list();
            
            if (reservations.isEmpty()) {
                // 没有任何预约，座位空闲
                seatInfo.put("status", 0);
            } else if (startTime != null && endTime != null) {
                // 如果指定了时间段，检查该时间段是否有冲突
                Reservation conflictReservation = reservations.stream()
                        .filter(r -> r.getStartTime().isBefore(endTime) && r.getEndTime().isAfter(startTime))
                        .findFirst()
                        .orElse(null);
                
                if (conflictReservation != null) {
                    // 有时间冲突的预约，记录预约信息
                    seatInfo.put("reservationId", conflictReservation.getId());
                    seatInfo.put("reservedByStudentId", conflictReservation.getStudentId());
                    seatInfo.put("reservationStartTime", conflictReservation.getStartTime().toString());
                    seatInfo.put("reservationEndTime", conflictReservation.getEndTime().toString());
                    
                    // 获取预约学生的专属座位标识信息
                    Student reservedStudent = studentMapper.selectById(conflictReservation.getStudentId());
                    if (reservedStudent != null) {
                        boolean hasMark = reservedStudent.getHasSpecialSeatMark() != null && reservedStudent.getHasSpecialSeatMark() == 1;
                        seatInfo.put("hasSpecialSeatMark", hasMark);
                        seatInfo.put("specialSeatIcon", reservedStudent.getSpecialSeatIcon());
                        if (reservedStudent.getName() != null && !reservedStudent.getName().isEmpty()) {
                            seatInfo.put("specialSeatInitial", reservedStudent.getName().substring(0, 1));
                        }
                    }
                    
                    if (conflictReservation.getStatus() == 1) {
                        seatInfo.put("status", 2); // 使用中
                    } else {
                        seatInfo.put("status", 1); // 已预约
                    }
                } else {
                    // 指定时间段内没有冲突，座位可用
                    seatInfo.put("status", 0);
                }
            } else {
                // 没有指定时间段，但有预约，根据预约状态设置
                Reservation latestReservation = reservations.get(0);
                seatInfo.put("reservationId", latestReservation.getId());
                seatInfo.put("reservedByStudentId", latestReservation.getStudentId());
                seatInfo.put("reservationStartTime", latestReservation.getStartTime().toString());
                seatInfo.put("reservationEndTime", latestReservation.getEndTime().toString());
                
                // 获取预约学生的专属座位标识信息
                Student reservedStudent = studentMapper.selectById(latestReservation.getStudentId());
                if (reservedStudent != null) {
                    boolean hasMark = reservedStudent.getHasSpecialSeatMark() != null && reservedStudent.getHasSpecialSeatMark() == 1;
                    seatInfo.put("hasSpecialSeatMark", hasMark);
                    seatInfo.put("specialSeatIcon", reservedStudent.getSpecialSeatIcon());
                    if (reservedStudent.getName() != null && !reservedStudent.getName().isEmpty()) {
                        seatInfo.put("specialSeatInitial", reservedStudent.getName().substring(0, 1));
                    }
                }
                
                if (latestReservation.getStatus() == 1) {
                    seatInfo.put("status", 2); // 使用中
                } else {
                    seatInfo.put("status", 1); // 已预约
                }
            }
            
            result.add(seatInfo);
        }
        
        return R.ok(result);
    }

    // 分页获取座位列表
    @GetMapping("/page")
    public R<Page<Seat>> getSeatPage(@RequestParam Integer pageNum, @RequestParam Integer pageSize, @RequestParam(required = false) Long roomId) {
        Page<Seat> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Seat> queryWrapper = new LambdaQueryWrapper<>();
        if (roomId != null) {
            queryWrapper.eq(Seat::getRoomId, roomId);
        }
        seatService.page(page, queryWrapper);
        return R.ok(page);
    }

    // 根据ID获取座位详情
    @GetMapping("/{id}")
    public R<Seat> getSeatById(@PathVariable Long id) {
        Seat seat = seatService.getById(id);
        return R.ok(seat);
    }

    // 新增座位
    @PostMapping
    public R<Boolean> addSeat(@RequestBody Seat seat) {
        boolean success = seatService.save(seat);
        return R.ok(success);
    }

    // 批量新增座位
    @PostMapping("/batch")
    public R<Boolean> batchAddSeat(@RequestBody List<Seat> seatList) {
        boolean success = seatService.saveBatch(seatList);
        return R.ok(success);
    }

    // 更新座位信息
    @PutMapping
    public R<Boolean> updateSeat(@RequestBody Seat seat) {
        boolean success = seatService.updateById(seat);
        return R.ok(success);
    }

    // 删除座位
    @DeleteMapping("/{id}")
    public R<Boolean> deleteSeat(@PathVariable Long id) {
        boolean success = seatService.removeById(id);
        return R.ok(success);
    }

    // 批量删除座位
    @DeleteMapping("/batch")
    public R<Boolean> batchDeleteSeat(@RequestBody List<Long> ids) {
        boolean success = seatService.removeByIds(ids);
        return R.ok(success);
    }

    // 更新座位状态
    @PutMapping("/status")
    public R<Boolean> updateSeatStatus(@RequestParam Long id, @RequestParam Integer status) {
        Seat seat = new Seat();
        seat.setId(id);
        seat.setStatus(status);
        boolean success = seatService.updateById(seat);
        return R.ok(success);
    }

    // 根据条件筛选座位
    @GetMapping("/filter")
    public R<List<Seat>> filterSeat(@RequestParam Long roomId, 
                                     @RequestParam(required = false) Integer hasSocket, 
                                     @RequestParam(required = false) Integer isWindow, 
                                     @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Seat> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Seat::getRoomId, roomId);
        if (hasSocket != null) {
            queryWrapper.eq(Seat::getHasSocket, hasSocket);
        }
        if (isWindow != null) {
            queryWrapper.eq(Seat::getIsWindow, isWindow);
        }
        if (status != null) {
            queryWrapper.eq(Seat::getStatus, status);
        }
        List<Seat> seatList = seatService.list(queryWrapper);
        return R.ok(seatList);
    }
}