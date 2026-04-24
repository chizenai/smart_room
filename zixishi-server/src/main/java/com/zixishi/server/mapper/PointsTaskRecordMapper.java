package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.PointsTaskRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface PointsTaskRecordMapper extends BaseMapper<PointsTaskRecord> {

    @Select("SELECT * FROM points_task_record WHERE student_id = #{studentId} AND task_id = #{taskId} AND period_date = #{periodDate}")
    PointsTaskRecord findByStudentTaskAndDate(Long studentId, Long taskId, LocalDate periodDate);

    @Select("SELECT * FROM points_task_record WHERE student_id = #{studentId} AND period_date = #{periodDate}")
    List<PointsTaskRecord> findByStudentAndDate(Long studentId, LocalDate periodDate);

    @Select("SELECT * FROM points_task_record WHERE student_id = #{studentId} AND task_type = #{taskType}")
    List<PointsTaskRecord> findByStudentAndType(Long studentId, String taskType);
}
