package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.entity.Notification;
import com.zixishi.server.entity.SeatQueue;
import com.zixishi.server.service.NotificationService;
import com.zixishi.server.service.SeatQueueService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/queue")
public class SeatQueueController {

    @Resource
    private SeatQueueService seatQueueService;
    
    @Resource
    private NotificationService notificationService;

    // 加入排队
    @PostMapping
    public R<Boolean> joinQueue(@RequestBody SeatQueue queue) {
        // 检查是否已在排队
        SeatQueue existing = seatQueueService.lambdaQuery()
                .eq(SeatQueue::getStudentId, queue.getStudentId())
                .eq(SeatQueue::getSeatId, queue.getSeatId())
                .eq(SeatQueue::getQueueDate, queue.getQueueDate())
                .eq(SeatQueue::getStatus, 0)
                .one();
        if (existing != null) {
            return R.error("您已在该座位的排队队列中");
        }
        
        // 计算排队位置
        long position = seatQueueService.lambdaQuery()
                .eq(SeatQueue::getSeatId, queue.getSeatId())
                .eq(SeatQueue::getQueueDate, queue.getQueueDate())
                .eq(SeatQueue::getStatus, 0)
                .count();
        
        queue.setQueuePosition((int) position + 1);
        queue.setStatus(0);
        queue.setCreateTime(LocalDateTime.now());
        boolean success = seatQueueService.save(queue);
        return R.ok(success);
    }

    // 取消排队
    @DeleteMapping("/{id}")
    public R<Boolean> cancelQueue(@PathVariable Long id) {
        boolean success = seatQueueService.removeById(id);
        return R.ok(success);
    }

    // 获取学生的排队列表
    @GetMapping("/student/{studentId}")
    public R<List<SeatQueue>> getQueuesByStudentId(@PathVariable Long studentId) {
        List<SeatQueue> list = seatQueueService.lambdaQuery()
                .eq(SeatQueue::getStudentId, studentId)
                .eq(SeatQueue::getStatus, 0)
                .orderByAsc(SeatQueue::getCreateTime)
                .list();
        return R.ok(list);
    }

    // 获取座位的排队列表
    @GetMapping("/seat/{seatId}/{date}")
    public R<List<SeatQueue>> getQueuesBySeatId(@PathVariable Long seatId, @PathVariable String date) {
        List<SeatQueue> list = seatQueueService.lambdaQuery()
                .eq(SeatQueue::getSeatId, seatId)
                .eq(SeatQueue::getQueueDate, date)
                .eq(SeatQueue::getStatus, 0)
                .orderByAsc(SeatQueue::getQueuePosition)
                .list();
        return R.ok(list);
    }

    // 通知排队中的第一个学生（座位空出时调用）
    @PostMapping("/notify/{seatId}/{date}")
    public R<Boolean> notifyFirstInQueue(@PathVariable Long seatId, @PathVariable String date) {
        SeatQueue first = seatQueueService.lambdaQuery()
                .eq(SeatQueue::getSeatId, seatId)
                .eq(SeatQueue::getQueueDate, date)
                .eq(SeatQueue::getStatus, 0)
                .orderByAsc(SeatQueue::getQueuePosition)
                .last("LIMIT 1")
                .one();
        
        if (first == null) {
            return R.ok(false);
        }
        
        // 更新排队状态
        first.setStatus(1);
        first.setNotifyTime(LocalDateTime.now());
        seatQueueService.updateById(first);
        
        // 发送通知
        Notification notification = new Notification();
        notification.setStudentId(first.getStudentId());
        notification.setTitle("座位空出通知");
        notification.setContent("您排队的座位已空出，请尽快预约！座位将保留15分钟。");
        notification.setType(1);
        notification.setRelatedId(seatId);
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());
        notificationService.save(notification);
        
        return R.ok(true);
    }
}
