package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.LotteryRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface LotteryRecordMapper extends BaseMapper<LotteryRecord> {

    @Select("SELECT COUNT(*) FROM lottery_record WHERE student_id = #{studentId} AND lottery_id = #{lotteryId} AND DATE(lottery_time) = #{date}")
    int countDailyDraws(Long studentId, Long lotteryId, LocalDate date);

    @Select("SELECT * FROM lottery_record WHERE student_id = #{studentId} AND lottery_id = #{lotteryId} ORDER BY lottery_time DESC")
    List<LotteryRecord> findByStudentAndLottery(Long studentId, Long lotteryId);
}
