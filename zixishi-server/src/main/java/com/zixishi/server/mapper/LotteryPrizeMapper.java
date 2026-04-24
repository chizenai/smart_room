package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.LotteryPrize;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LotteryPrizeMapper extends BaseMapper<LotteryPrize> {

    @Select("SELECT * FROM lottery_prize WHERE lottery_id = #{lotteryId} AND is_active = 1 ORDER BY sort_order ASC")
    List<LotteryPrize> findByLotteryId(Long lotteryId);
}
