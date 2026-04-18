package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.PointsExchangeRecord;
import com.zixishi.server.entity.Student;
import com.zixishi.server.entity.ViolationRecord;
import com.zixishi.server.enums.ExchangeType;
import com.zixishi.server.exception.BusinessException;
import com.zixishi.server.mapper.PointsExchangeRecordMapper;
import com.zixishi.server.mapper.StudentMapper;
import com.zixishi.server.mapper.ViolationRecordMapper;
import com.zixishi.server.service.PointsExchangeService;
import com.zixishi.server.service.PointsTransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PointsExchangeServiceImpl extends ServiceImpl<PointsExchangeRecordMapper, PointsExchangeRecord> implements PointsExchangeService {

    private final StudentMapper studentMapper;
    private final ViolationRecordMapper violationRecordMapper;
    private final PointsTransactionService pointsTransactionService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> exchange(Long studentId, ExchangeType exchangeType) {
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            throw new BusinessException("STUDENT_NOT_FOUND", "学生不存在");
        }

        int currentPoints = student.getStudyPoints() != null ? student.getStudyPoints() : 0;
        int pointsCost = exchangeType.getPoints();

        if (currentPoints < pointsCost) {
            throw new BusinessException("INSUFFICIENT_POINTS", "积分不足，需要 " + pointsCost + " 积分");
        }

        switch (exchangeType) {
            case EXTEND_RESERVATION:
                return handleExtendReservation(studentId, exchangeType);
            case SMALL_GIFT:
                return handleSmallGift(studentId, exchangeType);
            case SPECIAL_SEAT_MARK:
                return handleSpecialSeatMark(studentId, exchangeType);
            case REMOVE_VIOLATION:
                return handleRemoveViolation(studentId, exchangeType);
            default:
                throw new BusinessException("INVALID_EXCHANGE_TYPE", "无效的兑换类型");
        }
    }

    private Map<String, Object> handleExtendReservation(Long studentId, ExchangeType exchangeType) {
        int pointsCost = exchangeType.getPoints();

        Student student = studentMapper.selectById(studentId);
        int currentExtendHours = student.getExtendReservationHours() != null ? student.getExtendReservationHours() : 0;
        student.setExtendReservationHours(currentExtendHours + 6);
        studentMapper.updateById(student);

        PointsExchangeRecord record = new PointsExchangeRecord();
        record.setStudentId(studentId);
        record.setExchangeType(exchangeType.getCode());
        record.setPointsCost(pointsCost);
        record.setExchangeName(exchangeType.getName());
        record.setExchangeValue("6小时");
        record.setStatus(1);
        record.setCreateTime(LocalDateTime.now());
        this.save(record);

        pointsTransactionService.deductPoints(studentId, pointsCost,
                "兑换延长预约时长（6小时）", "exchange", record.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "兑换成功！您可以在预约时享受最长6小时的延长时长");
        result.put("exchangeType", exchangeType.getCode());
        result.put("exchangeValue", "6小时");
        result.put("pointsCost", pointsCost);

        log.info("延长预约时长兑换成功：学生ID={}, 记录ID={}", studentId, record.getId());
        return result;
    }

    private Map<String, Object> handleSmallGift(Long studentId, ExchangeType exchangeType) {
        int pointsCost = exchangeType.getPoints();

        PointsExchangeRecord record = new PointsExchangeRecord();
        record.setStudentId(studentId);
        record.setExchangeType(exchangeType.getCode());
        record.setPointsCost(pointsCost);
        record.setExchangeName(exchangeType.getName());
        record.setExchangeValue("小礼品");
        record.setStatus(1);
        record.setCreateTime(LocalDateTime.now());
        this.save(record);

        pointsTransactionService.deductPoints(studentId, pointsCost,
                "兑换小礼品", "exchange", record.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "兑换成功！请联系管理员领取小礼品");
        result.put("exchangeType", exchangeType.getCode());
        result.put("exchangeValue", "小礼品");
        result.put("pointsCost", pointsCost);

        log.info("小礼品兑换成功：学生ID={}, 记录ID={}", studentId, record.getId());
        return result;
    }

    private Map<String, Object> handleSpecialSeatMark(Long studentId, ExchangeType exchangeType) {
        int pointsCost = exchangeType.getPoints();

        Student student = studentMapper.selectById(studentId);
        student.setHasSpecialSeatMark(1);
        studentMapper.updateById(student);

        PointsExchangeRecord record = new PointsExchangeRecord();
        record.setStudentId(studentId);
        record.setExchangeType(exchangeType.getCode());
        record.setPointsCost(pointsCost);
        record.setExchangeName(exchangeType.getName());
        record.setExchangeValue("专属图标");
        record.setStatus(1);
        record.setCreateTime(LocalDateTime.now());
        this.save(record);

        pointsTransactionService.deductPoints(studentId, pointsCost,
                "兑换专属座位标识", "exchange", record.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "兑换成功！您的座位将显示特殊图标标识");
        result.put("exchangeType", exchangeType.getCode());
        result.put("exchangeValue", "专属图标");
        result.put("pointsCost", pointsCost);

        log.info("专属座位标识兑换成功：学生ID={}, 记录ID={}", studentId, record.getId());
        return result;
    }

    private Map<String, Object> handleRemoveViolation(Long studentId, ExchangeType exchangeType) {
        int pointsCost = exchangeType.getPoints();

        LambdaQueryWrapper<ViolationRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ViolationRecord::getStudentId, studentId)
                .orderByAsc(ViolationRecord::getCreateTime)
                .last("LIMIT 1");
        ViolationRecord violationRecord = violationRecordMapper.selectOne(wrapper);

        if (violationRecord == null) {
            throw new BusinessException("NO_VIOLATION_RECORD", "您没有违约记录需要消除");
        }

        violationRecordMapper.deleteById(violationRecord.getId());

        Student student = studentMapper.selectById(studentId);
        int currentViolationCount = student.getViolationCount() != null ? student.getViolationCount() : 0;
        student.setViolationCount(Math.max(0, currentViolationCount - 1));
        studentMapper.updateById(student);

        PointsExchangeRecord record = new PointsExchangeRecord();
        record.setStudentId(studentId);
        record.setExchangeType(exchangeType.getCode());
        record.setPointsCost(pointsCost);
        record.setExchangeName(exchangeType.getName());
        record.setExchangeValue("消除违约记录ID:" + violationRecord.getId());
        record.setStatus(1);
        record.setCreateTime(LocalDateTime.now());
        this.save(record);

        pointsTransactionService.deductPoints(studentId, pointsCost,
                "消除违约记录（ID:" + violationRecord.getId() + "）", "exchange", record.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "兑换成功！已消除一条违约记录");
        result.put("exchangeType", exchangeType.getCode());
        result.put("exchangeValue", "消除违约记录ID:" + violationRecord.getId());
        result.put("pointsCost", pointsCost);

        log.info("免除违约记录兑换成功：学生ID={}, 消除记录ID={}", studentId, violationRecord.getId());
        return result;
    }

    @Override
    public Page<PointsExchangeRecord> getExchangeRecordPage(Long studentId, Integer pageNum, Integer pageSize) {
        Page<PointsExchangeRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PointsExchangeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsExchangeRecord::getStudentId, studentId)
                .orderByDesc(PointsExchangeRecord::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public Map<String, Object> getExchangeList() {
        List<Map<String, Object>> exchangeList = new ArrayList<>();

        for (ExchangeType type : ExchangeType.values()) {
            Map<String, Object> item = new HashMap<>();
            item.put("code", type.getCode());
            item.put("name", type.getName());
            item.put("points", type.getPoints());
            item.put("description", type.getDescription());
            exchangeList.add(item);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("exchangeList", exchangeList);
        result.put("rules", getPointsRules());

        return result;
    }

    private List<Map<String, Object>> getPointsRules() {
        List<Map<String, Object>> rules = new ArrayList<>();

        Map<String, Object> rule1 = new HashMap<>();
        rule1.put("rule", "每日签到");
        rule1.put("points", 5);
        rule1.put("description", "每日签到可获得5积分");
        rules.add(rule1);

        Map<String, Object> rule2 = new HashMap<>();
        rule2.put("rule", "完成预约");
        rule2.put("points", 10);
        rule2.put("description", "完成预约并正常签退可获得10积分");
        rules.add(rule2);

        Map<String, Object> rule3 = new HashMap<>();
        rule3.put("rule", "连续学习7天");
        rule3.put("points", 50);
        rule3.put("description", "连续学习7天可获得50积分");
        rules.add(rule3);

        Map<String, Object> rule4 = new HashMap<>();
        rule4.put("rule", "邀请好友注册");
        rule4.put("points", 20);
        rule4.put("description", "邀请好友注册可获得20积分");
        rules.add(rule4);

        Map<String, Object> rule5 = new HashMap<>();
        rule5.put("rule", "填写座位评价");
        rule5.put("points", 5);
        rule5.put("description", "填写座位评价可获得5积分");
        rules.add(rule5);

        return rules;
    }
}
