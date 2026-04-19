package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.OperationLog;

public interface OperationLogService extends IService<OperationLog> {
    
    Page<OperationLog> listLogs(int page, int size, String adminName, String operationModule, 
                                 String operationType, Integer status, String startTime, String endTime);
}
