package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.SeatAllocationStrategy;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SeatAllocationStrategyMapper extends BaseMapper<SeatAllocationStrategy> {

    @Select("SELECT * FROM seat_allocation_strategy WHERE is_active = 1 ORDER BY priority DESC")
    List<SeatAllocationStrategy> findActiveStrategies();

    @Select("SELECT * FROM seat_allocation_strategy WHERE room_id = #{roomId} AND is_active = 1 ORDER BY priority DESC")
    List<SeatAllocationStrategy> findByRoomId(Long roomId);

    @Select("SELECT * FROM seat_allocation_strategy WHERE strategy_type = #{strategyType} AND is_active = 1 ORDER BY priority DESC")
    List<SeatAllocationStrategy> findByType(String strategyType);
}
