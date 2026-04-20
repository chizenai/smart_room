package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.GoalAchievement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface GoalAchievementMapper extends BaseMapper<GoalAchievement> {

    @Select("SELECT * FROM goal_achievement WHERE goal_id = #{goalId} ORDER BY achievement_date")
    List<GoalAchievement> findByGoalId(@Param("goalId") Long goalId);

    @Select("SELECT * FROM goal_achievement WHERE student_id = #{studentId} AND achievement_date = #{date}")
    List<GoalAchievement> findByStudentAndDate(@Param("studentId") Long studentId, @Param("date") LocalDate date);

    @Select("SELECT " +
            "  ga.achievement_date, " +
            "  ga.achievement_value, " +
            "  ga.is_achieved, " +
            "  sg.goal_type, " +
            "  sg.target_value, " +
            "  sg.description " +
            "FROM goal_achievement ga " +
            "INNER JOIN study_goal sg ON ga.goal_id = sg.id " +
            "WHERE ga.student_id = #{studentId} " +
            "AND ga.achievement_date >= #{startDate} " +
            "AND ga.achievement_date <= #{endDate} " +
            "ORDER BY ga.achievement_date")
    List<Map<String, Object>> findAchievementHistory(@Param("studentId") Long studentId, 
                                                       @Param("startDate") LocalDate startDate, 
                                                       @Param("endDate") LocalDate endDate);

    @Select("SELECT " +
            "  COUNT(*) as total_achievements, " +
            "  SUM(CASE WHEN is_achieved = 1 THEN 1 ELSE 0 END) as completed_achievements, " +
            "  SUM(bonus_points_value) as total_bonus_points " +
            "FROM goal_achievement " +
            "WHERE student_id = #{studentId} " +
            "AND achievement_date >= #{startDate} " +
            "AND achievement_date <= #{endDate}")
    Map<String, Object> getAchievementSummary(@Param("studentId") Long studentId, 
                                                @Param("startDate") LocalDate startDate, 
                                                @Param("endDate") LocalDate endDate);
}
