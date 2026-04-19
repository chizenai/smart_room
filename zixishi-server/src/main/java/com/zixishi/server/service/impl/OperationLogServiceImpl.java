package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.OperationLog;
import com.zixishi.server.mapper.OperationLogMapper;
import com.zixishi.server.service.OperationLogService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> 
        implements OperationLogService {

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
            wrapper.ge(OperationLog::getCreateTime, LocalDateTime.parse(startTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        }
        if (StringUtils.hasText(endTime)) {
            wrapper.le(OperationLog::getCreateTime, LocalDateTime.parse(endTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        }
        
        wrapper.orderByDesc(OperationLog::getCreateTime);
        
        return this.page(pageParam, wrapper);
    }
}
