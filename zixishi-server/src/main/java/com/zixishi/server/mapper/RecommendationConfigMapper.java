package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.RecommendationConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RecommendationConfigMapper extends BaseMapper<RecommendationConfig> {

    @Select("SELECT * FROM recommendation_config WHERE is_active = 1")
    List<RecommendationConfig> findActiveConfigs();

    @Select("SELECT * FROM recommendation_config WHERE config_key = #{configKey} AND is_active = 1")
    RecommendationConfig findByKey(String configKey);

    @Select("SELECT * FROM recommendation_config WHERE config_type = #{configType} AND is_active = 1")
    List<RecommendationConfig> findByType(String configType);
}
