package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.RecommendLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface RecommendLogMapper extends BaseMapper<RecommendLog> {

    @Select("SELECT * FROM recommend_log WHERE student_id = #{studentId} ORDER BY create_time DESC LIMIT #{limit}")
    List<RecommendLog> findRecentByStudentId(Long studentId, int limit);

    @Select("SELECT * FROM recommend_log WHERE student_id = #{studentId} AND recommend_date = #{date} ORDER BY recommend_hour")
    List<RecommendLog> findByStudentIdAndDate(Long studentId, LocalDate date);

    @Select("SELECT * FROM recommend_log WHERE is_booked = 1 ORDER BY create_time DESC LIMIT #{limit}")
    List<RecommendLog> findSuccessfulRecommendations(int limit);
}
