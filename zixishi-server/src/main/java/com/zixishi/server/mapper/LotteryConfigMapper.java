package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.LotteryConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LotteryConfigMapper extends BaseMapper<LotteryConfig> {

    @Select("SELECT * FROM lottery_config WHERE is_active = 1 ORDER BY sort_order ASC")
    List<LotteryConfig> findActiveAll();

    @Select("SELECT * FROM lottery_config WHERE lottery_code = #{lotteryCode} AND is_active = 1")
    LotteryConfig findByCode(String lotteryCode);
}
