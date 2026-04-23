package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.StudyAdvice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface StudyAdviceMapper extends BaseMapper<StudyAdvice> {

    @Select("SELECT * FROM study_advice WHERE student_id = #{studentId} AND is_read = 0 ORDER BY priority DESC, generate_time DESC")
    List<StudyAdvice> findUnreadByStudentId(Long studentId);

    @Select("SELECT * FROM study_advice WHERE student_id = #{studentId} ORDER BY generate_time DESC LIMIT #{limit}")
    List<StudyAdvice> findRecentByStudentId(Long studentId, int limit);

    @Select("SELECT * FROM study_advice WHERE student_id = #{studentId} AND advice_type = #{adviceType} ORDER BY generate_time DESC LIMIT #{limit}")
    List<StudyAdvice> findByType(Long studentId, String adviceType, int limit);
}
