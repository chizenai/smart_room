package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.StudyRecord;
import com.zixishi.server.mapper.StudyRecordMapper;
import com.zixishi.server.service.StudyRecordService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class StudyRecordServiceImpl extends ServiceImpl<StudyRecordMapper, StudyRecord> implements StudyRecordService {
    
    @Override
    public Map<String, Object> getStudyStats(Long studentId, String startDate, String endDate) {
        return baseMapper.getStudyStats(studentId, startDate, endDate);
    }
    
    @Override
    public List<Map<String, Object>> getDailyStudyRecords(Long studentId, String startDate, String endDate) {
        return baseMapper.getDailyStudyRecords(studentId, startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> getStudyRanking(String startDate, String endDate, Integer limit) {
        return baseMapper.getStudyRanking(startDate, endDate, limit);
    }
}
