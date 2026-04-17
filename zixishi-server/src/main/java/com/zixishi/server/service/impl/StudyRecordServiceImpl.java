package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.StudyRecord;
import com.zixishi.server.mapper.StudyRecordMapper;
import com.zixishi.server.service.StudyRecordService;
import com.zixishi.server.vo.StudyRankingVO;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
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
    public List<StudyRankingVO> getStudyRanking(String startDate, String endDate, Integer limit) {
        List<Map<String, Object>> rawList = baseMapper.getStudyRanking(startDate, endDate, limit);
        List<StudyRankingVO> result = new ArrayList<>();
        
        for (int i = 0; i < rawList.size(); i++) {
            Map<String, Object> raw = rawList.get(i);
            StudyRankingVO vo = new StudyRankingVO();
            vo.setStudentId(((Number) raw.get("studentId")).longValue());
            vo.setStudentName((String) raw.get("studentName"));
            vo.setAvatarUrl((String) raw.get("avatarUrl"));
            vo.setTotalMinutes(((Number) raw.get("totalMinutes")).intValue());
            vo.setTotalDays(((Number) raw.get("totalDays")).intValue());
            vo.setRank(i + 1);
            result.add(vo);
        }
        
        return result;
    }
}
