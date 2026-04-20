package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.StudyReport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface StudyReportMapper extends BaseMapper<StudyReport> {

    @Select("SELECT * FROM study_report WHERE student_id = #{studentId} ORDER BY create_time DESC")
    List<StudyReport> findByStudentId(@Param("studentId") Long studentId);

    @Select("SELECT * FROM study_report WHERE student_id = #{studentId} AND report_type = #{reportType} ORDER BY create_time DESC LIMIT 1")
    StudyReport findLatestByType(@Param("studentId") Long studentId, @Param("reportType") String reportType);

    @Select("SELECT * FROM study_report WHERE student_id = #{studentId} AND start_date <= #{date} AND end_date >= #{date}")
    StudyReport findByDate(@Param("studentId") Long studentId, @Param("date") LocalDate date);

    @Select("SELECT " +
            "  id, " +
            "  report_type, " +
            "  start_date, " +
            "  end_date, " +
            "  total_study_minutes, " +
            "  total_study_days, " +
            "  avg_daily_minutes, " +
            "  avg_efficiency_score, " +
            "  goal_completion_rate, " +
            "  is_viewed, " +
            "  create_time " +
            "FROM study_report " +
            "WHERE student_id = #{studentId} " +
            "ORDER BY create_time DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> findReportList(@Param("studentId") Long studentId, @Param("limit") Integer limit);

    @Select("SELECT COUNT(*) as unread_count FROM study_report WHERE student_id = #{studentId} AND is_viewed = 0")
    int countUnreadReports(@Param("studentId") Long studentId);
}
