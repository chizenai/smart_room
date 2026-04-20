package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.StudyTimePreference;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StudyTimePreferenceService extends IService<StudyTimePreference> {
    
    List<StudyTimePreference> getByStudentId(Long studentId);
    
    List<Map<String, Object>> getTopHours(Long studentId);
    
    List<Map<String, Object>> getPeriodPreference(Long studentId);
    
    Map<String, Object> getTimePreferenceAnalysis(Long studentId);
    
    void updateTimePreference(Long studentId, int hourOfDay, int minutes, double efficiencyScore);
}
