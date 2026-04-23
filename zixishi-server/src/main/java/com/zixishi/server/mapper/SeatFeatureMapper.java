package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.SeatFeature;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SeatFeatureMapper extends BaseMapper<SeatFeature> {

    @Select("SELECT * FROM seat_feature WHERE seat_id = #{seatId} AND is_active = 1")
    List<SeatFeature> findActiveFeaturesBySeatId(Long seatId);

    @Select("SELECT * FROM seat_feature WHERE feature_name = #{featureName} AND is_active = 1")
    List<SeatFeature> findByFeatureName(String featureName);
}
