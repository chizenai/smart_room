package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.entity.Reservation;
import com.zixishi.server.entity.Seat;
import com.zixishi.server.entity.Room;
import com.zixishi.server.entity.Student;
import com.zixishi.server.service.ReservationService;
import com.zixishi.server.service.SeatService;
import com.zixishi.server.service.RoomService;
import com.zixishi.server.service.StudentService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Resource
    private ReservationService reservationService;
    
    @Resource
    private SeatService seatService;
    
    @Resource
    private RoomService roomService;
    
    @Resource
    private StudentService studentService;

    // 获取今日统计概览
    @GetMapping("/overview")
    public R<Map<String, Object>> getOverview() {
        LocalDate today = LocalDate.now();
        
        // 今日预约数
        long todayReservations = reservationService.lambdaQuery()
                .eq(Reservation::getReserveDate, today)
                .count();
        
        // 今日签到数
        long todayCheckins = reservationService.lambdaQuery()
                .eq(Reservation::getReserveDate, today)
                .eq(Reservation::getStatus, 1)
                .count();
        
        // 今日取消数
        long todayCancels = reservationService.lambdaQuery()
                .eq(Reservation::getReserveDate, today)
                .eq(Reservation::getStatus, 3)
                .count();
        
        // 总座位数
        long totalSeats = seatService.count();
        
        // 当前使用中的座位数
        long inUseSeats = reservationService.lambdaQuery()
                .eq(Reservation::getReserveDate, today)
                .eq(Reservation::getStatus, 1)
                .count();
        
        // 座位使用率
        double usageRate = totalSeats > 0 ? (double) inUseSeats / totalSeats * 100 : 0;
        
        return R.ok(Map.of(
            "todayReservations", todayReservations,
            "todayCheckins", todayCheckins,
            "todayCancels", todayCancels,
            "totalSeats", totalSeats,
            "inUseSeats", inUseSeats,
            "usageRate", Math.round(usageRate * 10) / 10.0
        ));
    }

    // 获取每日预约趋势（最近7天）
    @GetMapping("/daily-trend")
    public R<List<Map<String, Object>>> getDailyTrend(@RequestParam(defaultValue = "7") Integer days) {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            long count = reservationService.lambdaQuery()
                    .eq(Reservation::getReserveDate, date)
                    .count();
            result.add(Map.of(
                "date", date.toString(),
                "count", count
            ));
        }
        
        return R.ok(result);
    }

    // 获取时段分布（高峰时段分析）
    @GetMapping("/hourly-distribution")
    public R<List<Map<String, Object>>> getHourlyDistribution(@RequestParam(required = false) String date) {
        LocalDate queryDate = date != null ? LocalDate.parse(date) : LocalDate.now();
        
        List<Reservation> reservations = reservationService.lambdaQuery()
                .eq(Reservation::getReserveDate, queryDate)
                .list();
        
        // 统计每个小时的预约数
        Map<Integer, Long> hourlyCount = new HashMap<>();
        for (int h = 6; h <= 22; h++) {
            hourlyCount.put(h, 0L);
        }
        
        for (Reservation r : reservations) {
            int startHour = r.getStartTime().getHour();
            int endHour = r.getEndTime().getHour();
            for (int h = startHour; h < endHour; h++) {
                hourlyCount.merge(h, 1L, Long::sum);
            }
        }
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (int h = 6; h <= 22; h++) {
            result.add(Map.of(
                "hour", h + ":00",
                "count", hourlyCount.get(h)
            ));
        }
        
        return R.ok(result);
    }

    // 获取自习室使用率排行
    @GetMapping("/room-usage")
    public R<List<Map<String, Object>>> getRoomUsage(@RequestParam(required = false) String date) {
        LocalDate queryDate = date != null ? LocalDate.parse(date) : LocalDate.now();
        
        List<Reservation> reservations = reservationService.lambdaQuery()
                .eq(Reservation::getReserveDate, queryDate)
                .list();
        
        // 按自习室分组统计
        Map<Long, Long> roomCount = reservations.stream()
                .collect(Collectors.groupingBy(Reservation::getRoomId, Collectors.counting()));
        
        List<Map<String, Object>> result = new ArrayList<>();
        roomCount.forEach((roomId, count) -> {
            long totalSeats = seatService.lambdaQuery().eq(Seat::getRoomId, roomId).count();
            double usageRate = totalSeats > 0 ? (double) count / totalSeats * 100 : 0;
            
            // 获取自习室名称
            String roomName = "自习室" + roomId;
            var room = roomService.getById(roomId);
            if (room != null && room.getName() != null && !room.getName().isEmpty()) {
                roomName = room.getName();
            }
            
            Map<String, Object> item = new HashMap<>();
            item.put("roomId", roomId);
            item.put("roomName", roomName);
            item.put("reservationCount", count);
            item.put("totalSeats", totalSeats);
            item.put("usageRate", Math.round(usageRate * 10) / 10.0);
            result.add(item);
        });
        
        // 按使用率排序
        result.sort((a, b) -> Double.compare((Double) b.get("usageRate"), (Double) a.get("usageRate")));
        
        return R.ok(result);
    }

    // 人流预测（基于历史数据）
    @GetMapping("/predict/{roomId}")
    public R<List<Map<String, Object>>> predictTraffic(@PathVariable Long roomId, @RequestParam String date) {
        LocalDate targetDate = LocalDate.parse(date);
        int dayOfWeek = targetDate.getDayOfWeek().getValue();
        
        // 获取过去4周同一星期几的数据
        List<Map<String, Object>> result = new ArrayList<>();
        Map<Integer, List<Long>> hourlyData = new HashMap<>();
        
        for (int w = 1; w <= 4; w++) {
            LocalDate historyDate = targetDate.minusWeeks(w);
            List<Reservation> reservations = reservationService.lambdaQuery()
                    .eq(Reservation::getRoomId, roomId)
                    .eq(Reservation::getReserveDate, historyDate)
                    .list();
            
            for (Reservation r : reservations) {
                int startHour = r.getStartTime().getHour();
                int endHour = r.getEndTime().getHour();
                for (int h = startHour; h < endHour; h++) {
                    hourlyData.computeIfAbsent(h, k -> new ArrayList<>()).add(1L);
                }
            }
        }
        
        // 计算每小时的平均值作为预测
        for (int h = 6; h <= 22; h++) {
            List<Long> data = hourlyData.getOrDefault(h, List.of(0L));
            double avg = data.stream().mapToLong(Long::longValue).average().orElse(0);
            String level = avg < 5 ? "空闲" : avg < 15 ? "适中" : "繁忙";
            result.add(Map.of(
                "hour", h + ":00",
                "predicted", Math.round(avg),
                "level", level
            ));
        }
        
        return R.ok(result);
    }

    // 获取今日预约详细列表
    @GetMapping("/today-reservations")
    public R<List<Map<String, Object>>> getTodayReservations() {
        LocalDate today = LocalDate.now();
        List<Reservation> reservations = reservationService.lambdaQuery()
                .eq(Reservation::getReserveDate, today)
                .orderByDesc(Reservation::getCreateTime)
                .list();
        
        return R.ok(buildReservationDetails(reservations, false));
    }

    // 获取今日签到详细列表
    @GetMapping("/today-checkins")
    public R<List<Map<String, Object>>> getTodayCheckins() {
        LocalDate today = LocalDate.now();
        List<Reservation> reservations = reservationService.lambdaQuery()
                .eq(Reservation::getReserveDate, today)
                .eq(Reservation::getStatus, 1)
                .orderByDesc(Reservation::getCheckinTime)
                .list();
        
        return R.ok(buildReservationDetails(reservations, true));
    }

    // 获取当前使用中座位详细列表
    @GetMapping("/in-use-seats")
    public R<List<Map<String, Object>>> getInUseSeats() {
        LocalDate today = LocalDate.now();
        List<Reservation> reservations = reservationService.lambdaQuery()
                .eq(Reservation::getReserveDate, today)
                .eq(Reservation::getStatus, 1)
                .list();
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (Reservation r : reservations) {
            Map<String, Object> item = new HashMap<>();
            
            // 获取自习室名称
            String roomName = "自习室" + r.getRoomId();
            Room room = roomService.getById(r.getRoomId());
            if (room != null && room.getName() != null && !room.getName().isEmpty()) {
                roomName = room.getName();
            }
            
            // 获取座位号
            String seatNo = "座位" + r.getSeatId();
            Seat seat = seatService.getById(r.getSeatId());
            if (seat != null && seat.getSeatNo() != null) {
                seatNo = seat.getSeatNo();
            }
            
            // 获取学生姓名
            String studentName = "学生" + r.getStudentId();
            Student student = studentService.getById(r.getStudentId());
            if (student != null && student.getName() != null) {
                studentName = student.getName();
            }
            
            item.put("roomName", roomName);
            item.put("seatNo", seatNo);
            item.put("studentName", studentName);
            item.put("startTime", r.getStartTime().toString());
            item.put("endTime", r.getEndTime().toString());
            item.put("checkinTime", r.getCheckinTime() != null ? r.getCheckinTime().toString() : "");
            
            result.add(item);
        }
        
        return R.ok(result);
    }

    // 构建预约详情列表
    private List<Map<String, Object>> buildReservationDetails(List<Reservation> reservations, boolean includeCheckinTime) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Reservation r : reservations) {
            Map<String, Object> item = new HashMap<>();
            
            // 获取自习室名称
            String roomName = "自习室" + r.getRoomId();
            Room room = roomService.getById(r.getRoomId());
            if (room != null && room.getName() != null && !room.getName().isEmpty()) {
                roomName = room.getName();
            }
            
            // 获取座位号
            String seatNo = "座位" + r.getSeatId();
            Seat seat = seatService.getById(r.getSeatId());
            if (seat != null && seat.getSeatNo() != null) {
                seatNo = seat.getSeatNo();
            }
            
            // 获取学生姓名
            String studentName = "学生" + r.getStudentId();
            Student student = studentService.getById(r.getStudentId());
            if (student != null && student.getName() != null) {
                studentName = student.getName();
            }
            
            item.put("roomName", roomName);
            item.put("seatNo", seatNo);
            item.put("studentName", studentName);
            item.put("timeRange", r.getStartTime().toString() + " - " + r.getEndTime().toString());
            item.put("status", r.getStatus());
            
            if (includeCheckinTime && r.getCheckinTime() != null) {
                item.put("checkinTime", r.getCheckinTime().toString());
            }
            
            result.add(item);
        }
        return result;
    }
}
