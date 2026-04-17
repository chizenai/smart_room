package com.zixishi.server.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zixishi.server.common.R;
import com.zixishi.server.entity.Announcement;
import com.zixishi.server.entity.Notification;
import com.zixishi.server.entity.Reservation;
import com.zixishi.server.service.AnnouncementService;
import com.zixishi.server.service.NotificationService;
import com.zixishi.server.service.ReservationService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/announcement")
public class AnnouncementController {

    @Resource
    private AnnouncementService announcementService;
    
    @Resource
    private NotificationService notificationService;
    
    @Resource
    private ReservationService reservationService;

    // 发布公告
    @PostMapping
    public R<Boolean> createAnnouncement(@RequestBody Announcement announcement) {
        announcement.setCreateTime(LocalDateTime.now());
        announcement.setIsActive(1);
        boolean success = announcementService.save(announcement);
        return R.ok(success);
    }

    // 获取有效公告列表
    @GetMapping("/active")
    public R<List<Announcement>> getActiveAnnouncements() {
        LocalDateTime now = LocalDateTime.now();
        List<Announcement> list = announcementService.lambdaQuery()
                .eq(Announcement::getIsActive, 1)
                .and(w -> w.isNull(Announcement::getStartTime).or().le(Announcement::getStartTime, now))
                .and(w -> w.isNull(Announcement::getEndTime).or().ge(Announcement::getEndTime, now))
                .orderByDesc(Announcement::getCreateTime)
                .list();
        return R.ok(list);
    }

    // 分页获取所有公告（管理员）
    @GetMapping("/page")
    public R<Page<Announcement>> getAnnouncementPage(
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize) {
        Page<Announcement> page = new Page<>(pageNum, pageSize);
        announcementService.lambdaQuery()
                .orderByDesc(Announcement::getCreateTime)
                .page(page);
        return R.ok(page);
    }

    // 更新公告
    @PutMapping
    public R<Boolean> updateAnnouncement(@RequestBody Announcement announcement) {
        boolean success = announcementService.updateById(announcement);
        return R.ok(success);
    }

    // 删除公告
    @DeleteMapping("/{id}")
    public R<Boolean> deleteAnnouncement(@PathVariable Long id) {
        boolean success = announcementService.removeById(id);
        return R.ok(success);
    }

    // 批量通知自习室的所有预约学生
    @PostMapping("/notify-room/{roomId}")
    public R<Integer> notifyRoomStudents(
            @PathVariable Long roomId,
            @RequestBody Announcement announcement) {
        
        // 获取该自习室今天及以后的所有有效预约
        List<Reservation> reservations = reservationService.lambdaQuery()
                .eq(Reservation::getRoomId, roomId)
                .ge(Reservation::getReserveDate, LocalDate.now())
                .in(Reservation::getStatus, 0, 1)
                .list();
        
        // 去重学生ID
        List<Long> studentIds = reservations.stream()
                .map(Reservation::getStudentId)
                .distinct()
                .collect(Collectors.toList());
        
        // 批量发送通知
        for (Long studentId : studentIds) {
            Notification notification = new Notification();
            notification.setStudentId(studentId);
            notification.setTitle(announcement.getTitle());
            notification.setContent(announcement.getContent());
            notification.setType(2); // 预约通知
            notification.setRelatedId(roomId);
            notification.setIsRead(0);
            notification.setCreateTime(LocalDateTime.now());
            notificationService.save(notification);
        }
        
        return R.ok(studentIds.size());
    }
}
