package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.UserAchievement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserAchievementMapper extends BaseMapper<UserAchievement> {

    @Select("SELECT * FROM user_achievement WHERE student_id = #{studentId}")
    List<UserAchievement> findByStudentId(Long studentId);

    @Select("SELECT * FROM user_achievement WHERE student_id = #{studentId} AND achievement_id = #{achievementId}")
    UserAchievement findByStudentAndAchievement(Long studentId, Long achievementId);

    @Select("SELECT * FROM user_achievement WHERE student_id = #{studentId} AND is_unlocked = 1")
    List<UserAchievement> findUnlockedByStudentId(Long studentId);
}
