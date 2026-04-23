package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.StudyPeakAnalysis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface StudyPeakAnalysisMapper extends BaseMapper<StudyPeakAnalysis> {

    @Select("SELECT * FROM study_peak_analysis WHERE student_id = #{studentId} ORDER BY create_time DESC LIMIT #{limit}")
    List<StudyPeakAnalysis> findRecentByStudentId(Long studentId, int limit);

    @Select("SELECT * FROM study_peak_analysis WHERE student_id = #{studentId} AND analysis_period = #{period} ORDER BY create_time DESC LIMIT 1")
    StudyPeakAnalysis findLatestByStudentIdAndPeriod(Long studentId, String period);

    @Select("SELECT * FROM study_peak_analysis WHERE student_id = #{studentId} AND analysis_start_date <= #{endDate} AND analysis_end_date >= #{startDate}")
    List<StudyPeakAnalysis> findByDateRange(Long studentId, LocalDate startDate, LocalDate endDate);
}
