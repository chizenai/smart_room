package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.StudyEfficiency;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface StudyEfficiencyMapper extends BaseMapper<StudyEfficiency> {

    @Select("SELECT * FROM study_efficiency WHERE student_id = #{studentId} ORDER BY study_date DESC, start_hour")
    List<StudyEfficiency> findByStudentId(@Param("studentId") Long studentId);

    @Select("SELECT " +
            "  study_date, " +
            "  SUM(planned_minutes) as planned_minutes, " +
            "  SUM(actual_minutes) as actual_minutes, " +
            "  AVG(efficiency_score) as avg_efficiency_score " +
            "FROM study_efficiency " +
            "WHERE student_id = #{studentId} " +
            "AND study_date >= #{startDate} " +
            "AND study_date <= #{endDate} " +
            "GROUP BY study_date " +
            "ORDER BY study_date")
    List<Map<String, Object>> findDailyEfficiency(@Param("studentId") Long studentId, 
                                                    @Param("startDate") LocalDate startDate, 
                                                    @Param("endDate") LocalDate endDate);

    @Select("SELECT " +
            "  AVG(efficiency_score) as avg_efficiency, " +
            "  SUM(planned_minutes) as total_planned, " +
            "  SUM(actual_minutes) as total_actual, " +
            "  COUNT(DISTINCT study_date) as study_days " +
            "FROM study_efficiency " +
            "WHERE student_id = #{studentId} " +
            "AND study_date >= #{startDate} " +
            "AND study_date <= #{endDate}")
    Map<String, Object> getEfficiencySummary(@Param("studentId") Long studentId, 
                                               @Param("startDate") LocalDate startDate, 
                                               @Param("endDate") LocalDate endDate);

    @Select("SELECT " +
            "  start_hour as hour, " +
            "  AVG(efficiency_score) as avg_efficiency, " +
            "  COUNT(*) as session_count " +
            "FROM study_efficiency " +
            "WHERE student_id = #{studentId} " +
            "AND study_date >= #{startDate} " +
            "AND study_date <= #{endDate} " +
            "GROUP BY start_hour " +
            "ORDER BY avg_efficiency DESC")
    List<Map<String, Object>> findEfficiencyByHour(@Param("studentId") Long studentId, 
                                                     @Param("startDate") LocalDate startDate, 
                                                     @Param("endDate") LocalDate endDate);

    @Select("SELECT " +
            "  CASE " +
            "    WHEN DAYOFWEEK(study_date) = 1 THEN '周日' " +
            "    WHEN DAYOFWEEK(study_date) = 2 THEN '周一' " +
            "    WHEN DAYOFWEEK(study_date) = 3 THEN '周二' " +
            "    WHEN DAYOFWEEK(study_date) = 4 THEN '周三' " +
            "    WHEN DAYOFWEEK(study_date) = 5 THEN '周四' " +
            "    WHEN DAYOFWEEK(study_date) = 6 THEN '周五' " +
            "    ELSE '周六' " +
            "  END as day_of_week, " +
            "  AVG(efficiency_score) as avg_efficiency, " +
            "  COUNT(*) as study_count " +
            "FROM study_efficiency " +
            "WHERE student_id = #{studentId} " +
            "AND study_date >= #{startDate} " +
            "AND study_date <= #{endDate} " +
            "GROUP BY DAYOFWEEK(study_date) " +
            "ORDER BY avg_efficiency DESC")
    List<Map<String, Object>> findEfficiencyByDayOfWeek(@Param("studentId") Long studentId, 
                                                          @Param("startDate") LocalDate startDate, 
                                                          @Param("endDate") LocalDate endDate);
}
