package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.OperationLog;
import com.zixishi.server.mapper.OperationLogMapper;
import com.zixishi.server.service.OperationLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> 
        implements OperationLogService {

    private static final Logger logger = LoggerFactory.getLogger(OperationLogServiceImpl.class);

    @Override
    public Page<OperationLog> listLogs(int page, int size, String adminName, String operationModule,
                                        String operationType, Integer status, String startTime, String endTime) {
        Page<OperationLog> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(adminName)) {
            wrapper.like(OperationLog::getAdminName, adminName);
        }
        if (StringUtils.hasText(operationModule)) {
            wrapper.eq(OperationLog::getOperationModule, operationModule);
        }
        if (StringUtils.hasText(operationType)) {
            wrapper.eq(OperationLog::getOperationType, operationType);
        }
        if (status != null) {
            wrapper.eq(OperationLog::getStatus, status);
        }
        if (StringUtils.hasText(startTime)) {
            LocalDateTime start = parseDateTime(startTime);
            if (start != null) {
                wrapper.ge(OperationLog::getCreateTime, start);
            }
        }
        if (StringUtils.hasText(endTime)) {
            LocalDateTime end = parseDateTime(endTime);
            if (end != null) {
                wrapper.le(OperationLog::getCreateTime, end);
            }
        }
        
        wrapper.orderByDesc(OperationLog::getCreateTime);
        
        return this.page(pageParam, wrapper);
    }

    private LocalDateTime parseDateTime(String dateTimeStr) {
        if (!StringUtils.hasText(dateTimeStr)) {
            return null;
        }
        
        DateTimeFormatter[] formatters = new DateTimeFormatter[]{
            DateTimeFormatter.ISO_LOCAL_DATE_TIME,
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        };
        
        for (DateTimeFormatter formatter : formatters) {
            try {
                return LocalDateTime.parse(dateTimeStr, formatter);
            } catch (DateTimeParseException e) {
                continue;
            }
        }
        
        logger.warn("Failed to parse date time: {}", dateTimeStr);
        return null;
    }
}
