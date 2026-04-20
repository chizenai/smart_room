package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.StudyGoal;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface StudyGoalMapper extends BaseMapper<StudyGoal> {

    @Select("SELECT * FROM study_goal WHERE student_id = #{studentId} AND is_active = 1 ORDER BY create_time DESC")
    List<StudyGoal> findActiveGoalsByStudentId(@Param("studentId") Long studentId);

    @Select("SELECT * FROM study_goal WHERE student_id = #{studentId} AND start_date <= #{date} AND end_date >= #{date} AND is_active = 1")
    List<StudyGoal> findGoalsByStudentAndDate(@Param("studentId") Long studentId, @Param("date") LocalDate date);

    @Select("SELECT * FROM study_goal WHERE goal_type = #{goalType} AND student_id = #{studentId} AND is_active = 1 ORDER BY create_time DESC LIMIT 1")
    StudyGoal findActiveGoalByType(@Param("studentId") Long studentId, @Param("goalType") String goalType);

    @Update("UPDATE study_goal SET current_value = #{currentValue}, status = #{status} WHERE id = #{id}")
    int updateGoalProgress(@Param("id") Long id, @Param("currentValue") Integer currentValue, @Param("status") Integer status);

    @Select("SELECT " +
            "  sg.id, " +
            "  sg.goal_type, " +
            "  sg.target_value, " +
            "  sg.current_value, " +
            "  sg.unit, " +
            "  sg.start_date, " +
            "  sg.end_date, " +
            "  sg.status, " +
            "  sg.description, " +
            "  COUNT(ga.id) as achievement_days, " +
            "  SUM(CASE WHEN ga.is_achieved = 1 THEN 1 ELSE 0 END) as completed_days " +
            "FROM study_goal sg " +
            "LEFT JOIN goal_achievement ga ON sg.id = ga.goal_id " +
            "WHERE sg.student_id = #{studentId} " +
            "GROUP BY sg.id " +
            "ORDER BY sg.create_time DESC")
    List<Map<String, Object>> findGoalDetailsByStudentId(@Param("studentId") Long studentId);

    @Select("SELECT * FROM study_goal WHERE is_active = 1 AND status = 1 " +
            "AND start_date <= #{date} AND end_date >= #{date} " +
            "ORDER BY create_time")
    List<StudyGoal> findAllActiveGoals(@Param("date") LocalDate date);

    @Select("SELECT * FROM study_goal WHERE goal_type = #{goalType} " +
            "AND is_active = 1 AND status = 1 " +
            "AND start_date >= #{startDate} AND end_date <= #{endDate} " +
            "ORDER BY create_time")
    List<StudyGoal> findGoalsByTypeAndDateRange(
            @Param("goalType") String goalType,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
