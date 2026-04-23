package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.SeatUsageStatistics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface SeatUsageStatisticsMapper extends BaseMapper<SeatUsageStatistics> {

    @Select("SELECT * FROM seat_usage_statistics WHERE seat_id = #{seatId} AND statistic_date >= #{startDate} AND statistic_date <= #{endDate} ORDER BY statistic_date, statistic_hour")
    List<SeatUsageStatistics> findBySeatIdAndDateRange(Long seatId, LocalDate startDate, LocalDate endDate);

    @Select("SELECT * FROM seat_usage_statistics WHERE room_id = #{roomId} AND statistic_date >= #{startDate} AND statistic_date <= #{endDate} ORDER BY statistic_date, statistic_hour")
    List<SeatUsageStatistics> findByRoomIdAndDateRange(Long roomId, LocalDate startDate, LocalDate endDate);

    @Select("SELECT * FROM seat_usage_statistics WHERE day_of_week = #{dayOfWeek} ORDER BY statistic_hour")
    List<SeatUsageStatistics> findByDayOfWeek(int dayOfWeek);

    @Select("SELECT * FROM seat_usage_statistics WHERE seat_id = #{seatId} AND statistic_date = #{date} ORDER BY statistic_hour")
    List<SeatUsageStatistics> findBySeatIdAndDate(Long seatId, LocalDate date);

    @Select("SELECT AVG(reservation_count) as avg_reservation, AVG(usage_score) as avg_usage " +
            "FROM seat_usage_statistics WHERE seat_id = #{seatId} AND day_of_week = #{dayOfWeek} AND statistic_hour = #{hour}")
    java.util.Map<String, Object> getAverageBySeatAndTime(@Param("seatId") Long seatId, @Param("dayOfWeek") int dayOfWeek, @Param("hour") int hour);
}
