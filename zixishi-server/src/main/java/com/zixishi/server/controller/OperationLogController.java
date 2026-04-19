package com.zixishi.server.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zixishi.server.annotation.RequiresPermission;
import com.zixishi.server.common.R;
import com.zixishi.server.entity.OperationLog;
import com.zixishi.server.service.OperationLogService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/operation-logs")
public class OperationLogController {

    @Resource
    private OperationLogService operationLogService;

    @GetMapping
    @RequiresPermission("operation-log:view")
    public R<Page<OperationLog>> listLogs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String adminName,
            @RequestParam(required = false) String operationModule,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        Page<OperationLog> result = operationLogService.listLogs(page, size, adminName, 
                operationModule, operationType, status, startTime, endTime);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    @RequiresPermission("operation-log:view")
    public R<OperationLog> getLogDetail(@PathVariable Long id) {
        OperationLog log = operationLogService.getById(id);
        if (log == null) {
            return R.error("日志不存在");
        }
        return R.ok(log);
    }
}
