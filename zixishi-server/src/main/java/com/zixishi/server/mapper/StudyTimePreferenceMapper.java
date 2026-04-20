package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.StudyTimePreference;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface StudyTimePreferenceMapper extends BaseMapper<StudyTimePreference> {

    @Select("SELECT * FROM study_time_preference WHERE student_id = #{studentId} ORDER BY hour_of_day")
    List<StudyTimePreference> findByStudentId(@Param("studentId") Long studentId);

    @Select("SELECT " +
            "  hour_of_day as hour, " +
            "  total_minutes, " +
            "  study_count, " +
            "  avg_efficiency_score as efficiency_score " +
            "FROM study_time_preference " +
            "WHERE student_id = #{studentId} " +
            "ORDER BY total_minutes DESC " +
            "LIMIT 5")
    List<Map<String, Object>> findTopHoursByStudentId(@Param("studentId") Long studentId);

    @Select("SELECT " +
            "  CASE " +
            "    WHEN hour_of_day BETWEEN 6 AND 11 THEN 'morning' " +
            "    WHEN hour_of_day BETWEEN 12 AND 17 THEN 'afternoon' " +
            "    ELSE 'evening' " +
            "  END as period, " +
            "  SUM(total_minutes) as total_minutes, " +
            "  SUM(study_count) as study_count " +
            "FROM study_time_preference " +
            "WHERE student_id = #{studentId} " +
            "GROUP BY period " +
            "ORDER BY total_minutes DESC")
    List<Map<String, Object>> findPeriodPreferenceByStudentId(@Param("studentId") Long studentId);

    @Select("SELECT " +
            "  stp.hour_of_day, " +
            "  stp.total_minutes, " +
            "  stp.study_count, " +
            "  stp.avg_efficiency_score, " +
            "  sr.room_id, " +
            "  r.name as room_name " +
            "FROM study_time_preference stp " +
            "LEFT JOIN study_record sr ON stp.student_id = sr.student_id " +
            "LEFT JOIN room r ON sr.room_id = r.id " +
            "WHERE stp.student_id = #{studentId} " +
            "AND stp.last_update_date >= #{startDate} " +
            "GROUP BY stp.hour_of_day, sr.room_id, r.name " +
            "ORDER BY stp.total_minutes DESC")
    List<Map<String, Object>> findDetailedPreference(@Param("studentId") Long studentId, 
                                                       @Param("startDate") LocalDate startDate);
}
