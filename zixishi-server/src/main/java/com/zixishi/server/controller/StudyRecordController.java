package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.entity.StudyRecord;
import com.zixishi.server.service.StudyRecordService;
import com.zixishi.server.vo.StudyRankingVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/study-record")
public class StudyRecordController {

    @Resource
    private StudyRecordService studyRecordService;

    // 获取学习统计（本周/本月/自定义）
    @GetMapping("/stats/{studentId}")
    public R<Map<String, Object>> getStudyStats(
            @PathVariable Long studentId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false, defaultValue = "week") String period) {
        
        LocalDate now = LocalDate.now();
        LocalDate start, end;
        
        if (startDate != null && endDate != null) {
            start = LocalDate.parse(startDate);
            end = LocalDate.parse(endDate);
        } else if ("month".equals(period)) {
            start = now.withDayOfMonth(1);
            end = now;
        } else {
            // 默认本周
            start = now.minusDays(now.getDayOfWeek().getValue() - 1);
            end = now;
        }
        
        Map<String, Object> stats = studyRecordService.getStudyStats(
                studentId, 
                start.format(DateTimeFormatter.ISO_DATE), 
                end.format(DateTimeFormatter.ISO_DATE)
        );
        
        if (stats == null || stats.get("totalMinutes") == null) {
            stats = Map.of("totalMinutes", 0, "totalDays", 0);
        }
        
        return R.ok(stats);
    }

    // 获取每日学习记录
    @GetMapping("/daily/{studentId}")
    public R<List<Map<String, Object>>> getDailyRecords(
            @PathVariable Long studentId,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        List<Map<String, Object>> records = studyRecordService.getDailyStudyRecords(studentId, startDate, endDate);
        return R.ok(records);
    }

    // 获取学习排行榜
    @GetMapping("/ranking")
    public R<List<StudyRankingVO>> getStudyRanking(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false, defaultValue = "week") String period,
            @RequestParam(defaultValue = "50") Integer limit) {
        
        LocalDate now = LocalDate.now();
        LocalDate start, end;
        
        if (startDate != null && endDate != null) {
            start = LocalDate.parse(startDate);
            end = LocalDate.parse(endDate);
        } else if ("month".equals(period)) {
            start = now.withDayOfMonth(1);
            end = now;
        } else {
            // 默认本周
            start = now.minusDays(now.getDayOfWeek().getValue() - 1);
            end = now;
        }
        
        List<StudyRankingVO> ranking = studyRecordService.getStudyRanking(
                start.format(DateTimeFormatter.ISO_DATE),
                end.format(DateTimeFormatter.ISO_DATE),
                limit
        );
        
        return R.ok(ranking);
    }
}
