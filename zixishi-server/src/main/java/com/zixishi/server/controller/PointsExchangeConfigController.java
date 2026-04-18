package com.zixishi.server.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zixishi.server.common.R;
import com.zixishi.server.entity.PointsExchangeConfig;
import com.zixishi.server.entity.PointsExchangeRecord;
import com.zixishi.server.service.PointsExchangeConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/points-exchange-config")
@RequiredArgsConstructor
public class PointsExchangeConfigController {

    private final PointsExchangeConfigService pointsExchangeConfigService;

    @GetMapping("/list")
    public R<List<PointsExchangeConfig>> getAllConfigs() {
        try {
            List<PointsExchangeConfig> configs = pointsExchangeConfigService.getAllConfigs();
            return R.ok(configs);
        } catch (Exception e) {
            return R.error("获取兑换配置列表失败：" + e.getMessage());
        }
    }

    @GetMapping("/enabled")
    public R<List<PointsExchangeConfig>> getEnabledConfigs() {
        try {
            List<PointsExchangeConfig> configs = pointsExchangeConfigService.getEnabledConfigs();
            return R.ok(configs);
        } catch (Exception e) {
            return R.error("获取启用的兑换配置失败：" + e.getMessage());
        }
    }

    @PostMapping("/toggle/{id}")
    public R<Boolean> toggleEnabled(
            @PathVariable Long id,
            @RequestParam Boolean enabled) {
        try {
            boolean success = pointsExchangeConfigService.toggleEnabled(id, enabled);
            return R.ok(success);
        } catch (Exception e) {
            return R.error("切换兑换配置状态失败：" + e.getMessage());
        }
    }

    @PutMapping("/update")
    public R<Boolean> updateConfig(@RequestBody PointsExchangeConfig config) {
        try {
            boolean success = pointsExchangeConfigService.updateConfig(config);
            return R.ok(success);
        } catch (Exception e) {
            return R.error("更新兑换配置失败：" + e.getMessage());
        }
    }

    @GetMapping("/records/page")
    public R<Page<PointsExchangeRecord>> getAllExchangeRecords(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String exchangeType,
            @RequestParam(required = false) Integer status) {
        try {
            Page<PointsExchangeRecord> page = pointsExchangeConfigService.getAllExchangeRecords(pageNum, pageSize, exchangeType, status);
            return R.ok(page);
        } catch (Exception e) {
            return R.error("获取兑换记录失败：" + e.getMessage());
        }
    }

    @GetMapping("/student/{studentId}/available")
    public R<Map<String, Object>> getStudentAvailableExchanges(@PathVariable Long studentId) {
        try {
            Map<String, Object> result = pointsExchangeConfigService.getStudentAvailableExchanges(studentId);
            return R.ok(result);
        } catch (Exception e) {
            return R.error("获取学生可用兑换项失败：" + e.getMessage());
        }
    }

    @GetMapping("/student/{studentId}/summary")
    public R<Map<String, Object>> getStudentExchangeSummary(@PathVariable Long studentId) {
        try {
            Map<String, Object> result = pointsExchangeConfigService.getStudentExchangeSummary(studentId);
            return R.ok(result);
        } catch (Exception e) {
            return R.error("获取学生兑换概览失败：" + e.getMessage());
        }
    }

    @PostMapping("/student/{studentId}/use-extend")
    public R<Boolean> useExtendReservation(
            @PathVariable Long studentId,
            @RequestParam Long reservationId) {
        try {
            boolean success = pointsExchangeConfigService.useExtendReservation(studentId, reservationId);
            return R.ok(success);
        } catch (Exception e) {
            return R.error("使用延长预约时长失败：" + e.getMessage());
        }
    }

    @PostMapping("/student/{studentId}/update-icon")
    public R<Boolean> updateSpecialSeatIcon(
            @PathVariable Long studentId,
            @RequestParam(required = false) String iconUrl) {
        try {
            boolean success = pointsExchangeConfigService.updateSpecialSeatIcon(studentId, iconUrl);
            return R.ok(success);
        } catch (Exception e) {
            return R.error("更新专属座位图标失败：" + e.getMessage());
        }
    }

    @PostMapping("/student/{studentId}/use-remove-violation")
    public R<Boolean> useRemoveViolation(
            @PathVariable Long studentId,
            @RequestParam Long violationRecordId) {
        try {
            boolean success = pointsExchangeConfigService.useRemoveViolation(studentId, violationRecordId);
            return R.ok(success);
        } catch (Exception e) {
            return R.error("使用免除违约记录失败：" + e.getMessage());
        }
    }
}
