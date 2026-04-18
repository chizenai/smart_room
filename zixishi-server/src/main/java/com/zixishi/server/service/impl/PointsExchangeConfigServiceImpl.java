package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.PointsExchangeConfig;
import com.zixishi.server.entity.PointsExchangeRecord;
import com.zixishi.server.entity.Reservation;
import com.zixishi.server.entity.Student;
import com.zixishi.server.entity.ViolationRecord;
import com.zixishi.server.enums.ExchangeType;
import com.zixishi.server.exception.BusinessException;
import com.zixishi.server.mapper.PointsExchangeConfigMapper;
import com.zixishi.server.mapper.PointsExchangeRecordMapper;
import com.zixishi.server.mapper.ReservationMapper;
import com.zixishi.server.mapper.StudentMapper;
import com.zixishi.server.mapper.ViolationRecordMapper;
import com.zixishi.server.service.PointsExchangeConfigService;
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
public class PointsExchangeConfigServiceImpl extends ServiceImpl<PointsExchangeConfigMapper, PointsExchangeConfig> implements PointsExchangeConfigService {

    private final PointsExchangeRecordMapper exchangeRecordMapper;
    private final StudentMapper studentMapper;
    private final ReservationMapper reservationMapper;
    private final ViolationRecordMapper violationRecordMapper;

    @Override
    public List<PointsExchangeConfig> getEnabledConfigs() {
        LambdaQueryWrapper<PointsExchangeConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsExchangeConfig::getEnabled, 1)
                .orderByAsc(PointsExchangeConfig::getSortOrder);
        return this.list(wrapper);
    }

    @Override
    public List<PointsExchangeConfig> getAllConfigs() {
        LambdaQueryWrapper<PointsExchangeConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(PointsExchangeConfig::getSortOrder);
        return this.list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleEnabled(Long id, Boolean enabled) {
        PointsExchangeConfig config = this.getById(id);
        if (config == null) {
            throw new BusinessException("CONFIG_NOT_FOUND", "配置不存在");
        }
        config.setEnabled(enabled ? 1 : 0);
        config.setUpdateTime(LocalDateTime.now());
        return this.updateById(config);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateConfig(PointsExchangeConfig config) {
        PointsExchangeConfig existing = this.getById(config.getId());
        if (existing == null) {
            throw new BusinessException("CONFIG_NOT_FOUND", "配置不存在");
        }
        config.setUpdateTime(LocalDateTime.now());
        return this.updateById(config);
    }

    @Override
    public Page<PointsExchangeRecord> getAllExchangeRecords(Integer pageNum, Integer pageSize, String exchangeType, Integer status) {
        Page<PointsExchangeRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PointsExchangeRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (exchangeType != null && !exchangeType.isEmpty()) {
            wrapper.eq(PointsExchangeRecord::getExchangeType, exchangeType);
        }
        if (status != null) {
            wrapper.eq(PointsExchangeRecord::getStatus, status);
        }
        wrapper.orderByDesc(PointsExchangeRecord::getCreateTime);
        
        return exchangeRecordMapper.selectPage(page, wrapper);
    }

    @Override
    public Map<String, Object> getStudentAvailableExchanges(Long studentId) {
        Map<String, Object> result = new HashMap<>();
        
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            throw new BusinessException("STUDENT_NOT_FOUND", "学生不存在");
        }

        int currentPoints = student.getStudyPoints() != null ? student.getStudyPoints() : 0;
        result.put("currentPoints", currentPoints);

        List<PointsExchangeConfig> enabledConfigs = getEnabledConfigs();
        List<Map<String, Object>> availableExchanges = new ArrayList<>();

        for (PointsExchangeConfig config : enabledConfigs) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", config.getId());
            item.put("exchangeType", config.getExchangeType());
            item.put("exchangeName", config.getExchangeName());
            item.put("points", config.getPoints());
            item.put("description", config.getDescription());
            item.put("canAfford", currentPoints >= config.getPoints());
            item.put("enabled", config.getEnabled() == 1);
            
            availableExchanges.add(item);
        }

        result.put("availableExchanges", availableExchanges);

        Map<String, Object> ownedItems = new HashMap<>();
        
        int extendHours = student.getExtendReservationHours() != null ? student.getExtendReservationHours() : 0;
        ownedItems.put("extendReservationHours", extendHours);
        ownedItems.put("hasExtendReservation", extendHours > 0);

        int hasSpecialMark = student.getHasSpecialSeatMark() != null ? student.getHasSpecialSeatMark() : 0;
        ownedItems.put("hasSpecialSeatMark", hasSpecialMark == 1);
        ownedItems.put("specialSeatIcon", student.getSpecialSeatIcon());
        ownedItems.put("specialSeatInitial", student.getName() != null ? student.getName().substring(0, 1) : "");

        LambdaQueryWrapper<ViolationRecord> violationWrapper = new LambdaQueryWrapper<>();
        violationWrapper.eq(ViolationRecord::getStudentId, studentId);
        long violationCount = violationRecordMapper.selectCount(violationWrapper);
        ownedItems.put("violationCount", violationCount);

        result.put("ownedItems", ownedItems);

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean useExtendReservation(Long studentId, Long reservationId) {
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            throw new BusinessException("STUDENT_NOT_FOUND", "学生不存在");
        }

        int extendHours = student.getExtendReservationHours() != null ? student.getExtendReservationHours() : 0;
        if (extendHours <= 0) {
            throw new BusinessException("NO_EXTEND_HOURS", "没有可用的延长时长");
        }

        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null) {
            throw new BusinessException("RESERVATION_NOT_FOUND", "预约不存在");
        }

        if (!reservation.getStudentId().equals(studentId)) {
            throw new BusinessException("NOT_OWN_RESERVATION", "只能延长自己的预约");
        }

        student.setExtendReservationHours(extendHours - 1);
        studentMapper.updateById(student);

        LambdaQueryWrapper<PointsExchangeRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(PointsExchangeRecord::getStudentId, studentId)
                .eq(PointsExchangeRecord::getExchangeType, ExchangeType.EXTEND_RESERVATION.getCode())
                .eq(PointsExchangeRecord::getStatus, 1)
                .orderByAsc(PointsExchangeRecord::getCreateTime)
                .last("LIMIT 1");
        PointsExchangeRecord record = exchangeRecordMapper.selectOne(recordWrapper);

        if (record != null) {
            record.setStatus(0);
            record.setUsedTime(LocalDateTime.now());
            record.setExchangeValue("用于预约ID: " + reservationId);
            exchangeRecordMapper.updateById(record);
        }

        log.info("学生 {} 使用延长预约时长，预约ID: {}", studentId, reservationId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSpecialSeatIcon(Long studentId, String iconUrl) {
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            throw new BusinessException("STUDENT_NOT_FOUND", "学生不存在");
        }

        student.setSpecialSeatIcon(iconUrl);
        return studentMapper.updateById(student) > 0;
    }

    @Override
    public Map<String, Object> getStudentExchangeSummary(Long studentId) {
        Map<String, Object> result = new HashMap<>();
        
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            throw new BusinessException("STUDENT_NOT_FOUND", "学生不存在");
        }

        result.put("currentPoints", student.getStudyPoints() != null ? student.getStudyPoints() : 0);
        result.put("extendReservationHours", student.getExtendReservationHours() != null ? student.getExtendReservationHours() : 0);
        result.put("hasSpecialSeatMark", student.getHasSpecialSeatMark() != null && student.getHasSpecialSeatMark() == 1);
        result.put("specialSeatIcon", student.getSpecialSeatIcon());
        result.put("studentName", student.getName());
        result.put("studentInitial", student.getName() != null ? student.getName().substring(0, 1) : "");

        LambdaQueryWrapper<PointsExchangeRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(PointsExchangeRecord::getStudentId, studentId)
                .eq(PointsExchangeRecord::getStatus, 1);
        List<PointsExchangeRecord> activeRecords = exchangeRecordMapper.selectList(recordWrapper);
        
        Map<String, Integer> activeCounts = new HashMap<>();
        for (PointsExchangeRecord record : activeRecords) {
            String type = record.getExchangeType();
            activeCounts.put(type, activeCounts.getOrDefault(type, 0) + 1);
        }
        result.put("activeExchangeCounts", activeCounts);

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean useRemoveViolation(Long studentId, Long violationRecordId) {
        LambdaQueryWrapper<PointsExchangeRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(PointsExchangeRecord::getStudentId, studentId)
                .eq(PointsExchangeRecord::getExchangeType, ExchangeType.REMOVE_VIOLATION.getCode())
                .eq(PointsExchangeRecord::getStatus, 1)
                .orderByAsc(PointsExchangeRecord::getCreateTime)
                .last("LIMIT 1");
        PointsExchangeRecord record = exchangeRecordMapper.selectOne(recordWrapper);

        if (record == null) {
            throw new BusinessException("NO_REMOVE_VIOLATION", "没有可用的免除违约记录兑换券");
        }

        ViolationRecord violationRecord = violationRecordMapper.selectById(violationRecordId);
        if (violationRecord == null) {
            throw new BusinessException("VIOLATION_NOT_FOUND", "违约记录不存在");
        }

        if (!violationRecord.getStudentId().equals(studentId)) {
            throw new BusinessException("NOT_OWN_VIOLATION", "只能免除自己的违约记录");
        }

        violationRecordMapper.deleteById(violationRecordId);

        Student student = studentMapper.selectById(studentId);
        if (student != null) {
            int currentViolationCount = student.getViolationCount() != null ? student.getViolationCount() : 0;
            student.setViolationCount(Math.max(0, currentViolationCount - 1));
            studentMapper.updateById(student);
        }

        record.setStatus(0);
        record.setUsedTime(LocalDateTime.now());
        record.setExchangeValue("免除违约记录ID: " + violationRecordId);
        record.setRemark("通过积分兑换免除违约记录");
        exchangeRecordMapper.updateById(record);

        log.info("学生 {} 使用免除违约记录兑换券，违约记录ID: {}", studentId, violationRecordId);
        return true;
    }
}
