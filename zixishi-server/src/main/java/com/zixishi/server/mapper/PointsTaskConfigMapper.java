package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.PointsTaskConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PointsTaskConfigMapper extends BaseMapper<PointsTaskConfig> {

    @Select("SELECT * FROM points_task_config WHERE is_active = 1 AND task_type = #{taskType} ORDER BY sort_order ASC")
    List<PointsTaskConfig> findActiveByType(String taskType);

    @Select("SELECT * FROM points_task_config WHERE task_code = #{taskCode} AND is_active = 1")
    PointsTaskConfig findByCode(String taskCode);
}
