package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.*;
import com.zixishi.server.enums.PointsType;
import com.zixishi.server.exception.BusinessException;
import com.zixishi.server.mapper.*;
import com.zixishi.server.service.LotteryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class LotteryServiceImpl extends ServiceImpl<LotteryRecordMapper, LotteryRecord> implements LotteryService {

    private final LotteryConfigMapper lotteryConfigMapper;
    private final LotteryPrizeMapper lotteryPrizeMapper;
    private final LotteryRecordMapper lotteryRecordMapper;
    private final StudentMapper studentMapper;
    private final PointsTransactionMapper transactionMapper;
    private final Random random = new Random();

    @Override
    public List<LotteryConfig> getLotteryList() {
        return lotteryConfigMapper.findActiveAll();
    }

    @Override
    public LotteryConfig getLotteryDetail(Long lotteryId) {
        return lotteryConfigMapper.selectById(lotteryId);
    }

    @Override
    public List<LotteryPrize> getLotteryPrizes(Long lotteryId) {
        return lotteryPrizeMapper.findByLotteryId(lotteryId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> drawLottery(Long lotteryId, Long studentId) {
        LotteryConfig config = lotteryConfigMapper.selectById(lotteryId);
        if (config == null || config.getIsActive() == 0) {
            throw new BusinessException("LOTTERY_NOT_FOUND", "抽奖活动不存在或已结束");
        }

        LocalDate today = LocalDate.now();
        int dailyCount = lotteryRecordMapper.countDailyDraws(studentId, lotteryId, today);
        if (config.getDailyLimit() != null && dailyCount >= config.getDailyLimit()) {
            throw new BusinessException("DAILY_LIMIT_EXCEEDED", "今日抽奖次数已用完");
        }

        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            throw new BusinessException("STUDENT_NOT_FOUND", "学生不存在");
        }

        int costPoints = config.getCostPoints() != null ? config.getCostPoints() : 10;
        int currentPoints = student.getStudyPoints() != null ? student.getStudyPoints() : 0;
        if (currentPoints < costPoints) {
            throw new BusinessException("INSUFFICIENT_POINTS", "积分不足");
        }

        List<LotteryPrize> prizes = lotteryPrizeMapper.findByLotteryId(lotteryId);
        if (prizes.isEmpty()) {
            throw new BusinessException("NO_PRIZES", "暂无奖品");
        }

        LotteryPrize prize = selectPrize(prizes);

        int newBalance = currentPoints - costPoints;
        student.setStudyPoints(newBalance);
        studentMapper.updateById(student);

        PointsTransaction costTransaction = new PointsTransaction();
        costTransaction.setStudentId(studentId);
        costTransaction.setType(PointsType.EXPENDITURE.getCode());
        costTransaction.setPoints(costPoints);
        costTransaction.setBalance(newBalance);
        costTransaction.setDescription("抽奖消耗 -" + costPoints + "积分");
        costTransaction.setSource("LOTTERY");
        costTransaction.setSourceId(lotteryId);
        costTransaction.setCreateTime(LocalDateTime.now());
        transactionMapper.insert(costTransaction);

        int prizeValue = prize.getPrizeValue() != null ? prize.getPrizeValue() : 0;
        if (prizeValue > 0 && "POINTS".equals(prize.getPrizeType())) {
            newBalance = newBalance + prizeValue;
            student.setStudyPoints(newBalance);
            studentMapper.updateById(student);

            PointsTransaction prizeTransaction = new PointsTransaction();
            prizeTransaction.setStudentId(studentId);
            prizeTransaction.setType(PointsType.INCOME.getCode());
            prizeTransaction.setPoints(prizeValue);
            prizeTransaction.setBalance(newBalance);
            prizeTransaction.setDescription("抽奖获得 +" + prizeValue + "积分");
            prizeTransaction.setSource("LOTTERY_PRIZE");
            prizeTransaction.setSourceId(prize.getId());
            prizeTransaction.setCreateTime(LocalDateTime.now());
            transactionMapper.insert(prizeTransaction);
        }

        LotteryRecord record = new LotteryRecord();
        record.setStudentId(studentId);
        record.setLotteryId(lotteryId);
        record.setLotteryCode(config.getLotteryCode());
        record.setPrizeId(prize.getId());
        record.setPrizeName(prize.getPrizeName());
        record.setPrizeType(prize.getPrizeType());
        record.setPrizeValue(prizeValue);
        record.setCostPoints(costPoints);
        record.setIsClaimed(1);
        record.setClaimTime(LocalDateTime.now());
        record.setLotteryTime(LocalDateTime.now());
        record.setCreateTime(LocalDateTime.now());
        lotteryRecordMapper.insert(record);

        Map<String, Object> result = new HashMap<>();
        result.put("id", prize.getId());
        result.put("prizeId", prize.getId());
        result.put("prizeName", prize.getPrizeName());
        result.put("prizeType", prize.getPrizeType());
        result.put("prizeValue", prizeValue);
        result.put("costPoints", costPoints);
        result.put("isWinning", !"THANK_YOU".equals(prize.getPrizeType()));
        result.put("recordId", record.getId());

        log.info("抽奖成功：学生ID={}, 抽奖ID={}, 奖品={}", studentId, lotteryId, prize.getPrizeName());
        return result;
    }

    private LotteryPrize selectPrize(List<LotteryPrize> prizes) {
        double totalProbability = 0.0;
        for (LotteryPrize prize : prizes) {
            if (prize.getProbability() != null) {
                totalProbability += prize.getProbability();
            }
        }

        double randomValue = random.nextDouble() * totalProbability;
        double cumulative = 0.0;

        for (LotteryPrize prize : prizes) {
            if (prize.getProbability() != null) {
                cumulative += prize.getProbability();
                if (randomValue <= cumulative) {
                    return prize;
                }
            }
        }

        return prizes.get(prizes.size() - 1);
    }

    @Override
    public Page<LotteryRecord> getLotteryRecords(Long studentId, Long lotteryId, Integer page, Integer size) {
        Page<LotteryRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<LotteryRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LotteryRecord::getStudentId, studentId);
        if (lotteryId != null) {
            wrapper.eq(LotteryRecord::getLotteryId, lotteryId);
        }
        wrapper.orderByDesc(LotteryRecord::getLotteryTime);
        return this.page(pageParam, wrapper);
    }

    @Override
    public Map<String, Object> getDailyDrawCount(Long studentId, Long lotteryId) {
        LocalDate today = LocalDate.now();
        int count = lotteryRecordMapper.countDailyDraws(studentId, lotteryId, today);

        LotteryConfig config = lotteryConfigMapper.selectById(lotteryId);
        Integer dailyLimit = config != null && config.getDailyLimit() != null ? config.getDailyLimit() : 999;

        Map<String, Object> result = new HashMap<>();
        result.put("count", count);
        result.put("dailyLimit", dailyLimit);
        result.put("remaining", Math.max(0, dailyLimit - count));

        return result;
    }
}
