package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.StudyEfficiency;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StudyEfficiencyService extends IService<StudyEfficiency> {
    
    List<StudyEfficiency> getByStudentId(Long studentId);
    
    List<Map<String, Object>> getDailyEfficiency(Long studentId, LocalDate startDate, LocalDate endDate);
    
    Map<String, Object> getEfficiencySummary(Long studentId, LocalDate startDate, LocalDate endDate);
    
    List<Map<String, Object>> getEfficiencyByHour(Long studentId, LocalDate startDate, LocalDate endDate);
    
    List<Map<String, Object>> getEfficiencyByDayOfWeek(Long studentId, LocalDate startDate, LocalDate endDate);
    
    Map<String, Object> getEfficiencyAnalysis(Long studentId);
    
    void recordStudySession(StudyEfficiency efficiency);
}
