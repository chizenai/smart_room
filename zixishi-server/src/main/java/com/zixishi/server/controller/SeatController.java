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
@RequestMapping("/api/seat")
public class SeatController {

    @Resource
    private SeatService seatService;
    
    @Resource
    private ReservationService reservationService;

    // 根据自习室ID获取座位列表
    @GetMapping("/list/{roomId}")
    public R<List<Seat>> getSeatListByRoomId(@PathVariable Long roomId) {
        List<Seat> seatList = seatService.lambdaQuery()
                .eq(Seat::getRoomId, roomId)
                .list();
        
        // 动态更新座位状态
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        
        for (Seat seat : seatList) {
            // 查询该座位当前是否有有效的预约
            Reservation currentReservation = reservationService.lambdaQuery()
                    .eq(Reservation::getSeatId, seat.getId())
                    .eq(Reservation::getReserveDate, today)
                    .in(Reservation::getStatus, 0, 1) // 待签到或已签到状态
                    .one();
            
            if (currentReservation != null) {
                // 该座位有有效的预约，设置为占用状态
                seat.setStatus(2);
            } else {
                // 该座位没有有效的预约，设置为空闲状态
                seat.setStatus(1);
            }
        }
        
        return R.ok(seatList);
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