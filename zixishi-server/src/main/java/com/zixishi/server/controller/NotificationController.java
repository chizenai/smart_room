package com.zixishi.server.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zixishi.server.common.R;
import com.zixishi.server.entity.Notification;
import com.zixishi.server.service.NotificationService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    @Resource
    private NotificationService notificationService;

    // 发送通知
    @PostMapping
    public R<Boolean> sendNotification(@RequestBody Notification notification) {
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());
        boolean success = notificationService.save(notification);
        return R.ok(success);
    }

    // 批量发送通知（给多个学生发送相同内容）
    @PostMapping("/batch")
    public R<Boolean> batchSendNotification(@RequestBody List<Notification> notifications) {
        for (Notification notification : notifications) {
            notification.setIsRead(0);
            notification.setCreateTime(LocalDateTime.now());
        }
        boolean success = notificationService.saveBatch(notifications);
        return R.ok(success);
    }

    // 获取学生的消息列表
    @GetMapping("/student/{studentId}")
    public R<List<Notification>> getNotificationsByStudentId(@PathVariable Long studentId) {
        List<Notification> list = notificationService.lambdaQuery()
                .eq(Notification::getStudentId, studentId)
                .orderByDesc(Notification::getCreateTime)
                .list();
        return R.ok(list);
    }

    // 分页获取学生的消息列表
    @GetMapping("/student/page/{studentId}")
    public R<Page<Notification>> getNotificationPageByStudentId(
            @PathVariable Long studentId,
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize) {
        Page<Notification> page = new Page<>(pageNum, pageSize);
        notificationService.lambdaQuery()
                .eq(Notification::getStudentId, studentId)
                .orderByDesc(Notification::getCreateTime)
                .page(page);
        return R.ok(page);
    }

    // 获取学生未读消息数量
    @GetMapping("/unread/count/{studentId}")
    public R<Long> getUnreadCount(@PathVariable Long studentId) {
        long count = notificationService.lambdaQuery()
                .eq(Notification::getStudentId, studentId)
                .eq(Notification::getIsRead, 0)
                .count();
        return R.ok(count);
    }

    // 标记消息为已读
    @PutMapping("/read/{id}")
    public R<Boolean> markAsRead(@PathVariable Long id) {
        Notification notification = new Notification();
        notification.setId(id);
        notification.setIsRead(1);
        notification.setReadTime(LocalDateTime.now());
        boolean success = notificationService.updateById(notification);
        return R.ok(success);
    }

    // 标记所有消息为已读
    @PutMapping("/read/all/{studentId}")
    public R<Boolean> markAllAsRead(@PathVariable Long studentId) {
        boolean success = notificationService.lambdaUpdate()
                .eq(Notification::getStudentId, studentId)
                .eq(Notification::getIsRead, 0)
                .set(Notification::getIsRead, 1)
                .set(Notification::getReadTime, LocalDateTime.now())
                .update();
        return R.ok(success);
    }

    // 删除消息
    @DeleteMapping("/{id}")
    public R<Boolean> deleteNotification(@PathVariable Long id) {
        boolean success = notificationService.removeById(id);
        return R.ok(success);
    }
}
