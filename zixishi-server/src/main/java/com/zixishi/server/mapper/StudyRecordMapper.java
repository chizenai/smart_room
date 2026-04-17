package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.StudyRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface StudyRecordMapper extends BaseMapper<StudyRecord> {
    
    @Select("SELECT SUM(total_minutes) as totalMinutes, COUNT(*) as totalDays " +
            "FROM study_record WHERE student_id = #{studentId} " +
            "AND study_date >= #{startDate} AND study_date <= #{endDate}")
    Map<String, Object> getStudyStats(Long studentId, String startDate, String endDate);
    
    @Select("SELECT study_date as studyDate, total_minutes as totalMinutes " +
            "FROM study_record WHERE student_id = #{studentId} " +
            "AND study_date >= #{startDate} AND study_date <= #{endDate} " +
            "ORDER BY study_date")
    List<Map<String, Object>> getDailyStudyRecords(Long studentId, String startDate, String endDate);

    @Select("SELECT " +
            "  sr.student_id as studentId, " +
            "  s.name, " +
            "  SUM(sr.total_minutes) as totalMinutes, " +
            "  COUNT(*) as studyDays " +
            "FROM study_record sr " +
            "INNER JOIN student s ON sr.student_id = s.id " +
            "WHERE sr.study_date >= #{startDate} AND sr.study_date <= #{endDate} " +
            "GROUP BY sr.student_id, s.name " +
            "ORDER BY totalMinutes DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> getStudyRanking(String startDate, String endDate, Integer limit);
}
