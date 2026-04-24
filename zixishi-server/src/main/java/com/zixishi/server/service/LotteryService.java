package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.LotteryConfig;
import com.zixishi.server.entity.LotteryPrize;
import com.zixishi.server.entity.LotteryRecord;

import java.util.List;
import java.util.Map;

public interface LotteryService extends IService<LotteryRecord> {

    List<LotteryConfig> getLotteryList();

    LotteryConfig getLotteryDetail(Long lotteryId);

    List<LotteryPrize> getLotteryPrizes(Long lotteryId);

    Map<String, Object> drawLottery(Long lotteryId, Long studentId);

    Page<LotteryRecord> getLotteryRecords(Long studentId, Long lotteryId, Integer page, Integer size);

    Map<String, Object> getDailyDrawCount(Long studentId, Long lotteryId);
}
