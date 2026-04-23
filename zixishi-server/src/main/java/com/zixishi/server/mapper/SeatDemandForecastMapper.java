package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.SeatDemandForecast;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface SeatDemandForecastMapper extends BaseMapper<SeatDemandForecast> {

    @Select("SELECT * FROM seat_demand_forecast WHERE target_id = #{targetId} AND forecast_type = #{forecastType} AND forecast_date >= #{startDate} AND forecast_date <= #{endDate} ORDER BY forecast_date, forecast_hour")
    List<SeatDemandForecast> findByTargetAndDateRange(Long targetId, String forecastType, LocalDate startDate, LocalDate endDate);

    @Select("SELECT * FROM seat_demand_forecast WHERE forecast_type = 'ROOM' AND target_id = #{roomId} AND forecast_date = #{date} ORDER BY forecast_hour")
    List<SeatDemandForecast> findRoomForecastByDate(Long roomId, LocalDate date);

    @Select("SELECT * FROM seat_demand_forecast WHERE forecast_type = 'SEAT' AND target_id = #{seatId} AND forecast_date = #{date} ORDER BY forecast_hour")
    List<SeatDemandForecast> findSeatForecastByDate(Long seatId, LocalDate date);

    @Select("SELECT * FROM seat_demand_forecast WHERE forecast_date = #{date} ORDER BY predicted_demand DESC LIMIT #{limit}")
    List<SeatDemandForecast> findTopDemandByDate(LocalDate date, int limit);
}
