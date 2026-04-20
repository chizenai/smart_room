package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.StudyReport;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StudyReportService extends IService<StudyReport> {
    
    List<StudyReport> getByStudentId(Long studentId);
    
    StudyReport getLatestReport(Long studentId, String reportType);
    
    List<Map<String, Object>> getReportList(Long studentId, Integer limit);
    
    int countUnreadReports(Long studentId);
    
    StudyReport generateReport(Long studentId, String reportType, LocalDate startDate, LocalDate endDate);
    
    void markAsRead(Long reportId);
    
    Map<String, Object> getReportDetails(Long reportId);
}
