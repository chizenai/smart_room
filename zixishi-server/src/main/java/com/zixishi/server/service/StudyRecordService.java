package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.StudyRecord;
import com.zixishi.server.vo.StudyRankingVO;
import java.util.List;
import java.util.Map;

public interface StudyRecordService extends IService<StudyRecord> {
    Map<String, Object> getStudyStats(Long studentId, String startDate, String endDate);
    List<Map<String, Object>> getDailyStudyRecords(Long studentId, String startDate, String endDate);
    List<StudyRankingVO> getStudyRanking(String startDate, String endDate, Integer limit);
}
