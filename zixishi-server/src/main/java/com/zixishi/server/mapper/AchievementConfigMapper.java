package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.AchievementConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AchievementConfigMapper extends BaseMapper<AchievementConfig> {

    @Select("SELECT * FROM achievement_config WHERE is_active = 1 ORDER BY sort_order ASC")
    List<AchievementConfig> findActiveAll();

    @Select("SELECT * FROM achievement_config WHERE achievement_code = #{achievementCode} AND is_active = 1")
    AchievementConfig findByCode(String achievementCode);

    @Select("SELECT * FROM achievement_config WHERE achievement_category = #{category} AND is_active = 1 ORDER BY sort_order ASC")
    List<AchievementConfig> findByCategory(String category);
}
