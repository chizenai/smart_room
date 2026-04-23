package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.StudyPattern;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface StudyPatternMapper extends BaseMapper<StudyPattern> {

    @Select("SELECT * FROM study_pattern WHERE student_id = #{studentId} ORDER BY pattern_end_date DESC LIMIT #{limit}")
    List<StudyPattern> findRecentByStudentId(Long studentId, int limit);

    @Select("SELECT * FROM study_pattern WHERE student_id = #{studentId} AND pattern_type = #{patternType} ORDER BY pattern_end_date DESC LIMIT 1")
    StudyPattern findLatestByStudentIdAndType(Long studentId, String patternType);

    @Select("SELECT * FROM study_pattern WHERE student_id = #{studentId} AND pattern_start_date <= #{endDate} AND pattern_end_date >= #{startDate}")
    List<StudyPattern> findByDateRange(Long studentId, LocalDate startDate, LocalDate endDate);
}
