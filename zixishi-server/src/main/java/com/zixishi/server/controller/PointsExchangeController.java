package com.zixishi.server.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zixishi.server.common.R;
import com.zixishi.server.entity.PointsExchangeRecord;
import com.zixishi.server.enums.ExchangeType;
import com.zixishi.server.service.PointsExchangeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/points-exchange")
@RequiredArgsConstructor
public class PointsExchangeController {

    private final PointsExchangeService pointsExchangeService;

    @GetMapping("/list")
    public R<Map<String, Object>> getExchangeList() {
        Map<String, Object> exchangeList = pointsExchangeService.getExchangeList();
        return R.ok(exchangeList);
    }

    @PostMapping("/exchange")
    public R<Map<String, Object>> exchange(
            @RequestHeader("X-Student-Id") Long studentId,
            @RequestParam String exchangeType) {
        ExchangeType type = ExchangeType.fromCode(exchangeType);
        if (type == null) {
            return R.error("无效的兑换类型");
        }
        Map<String, Object> result = pointsExchangeService.exchange(studentId, type);
        return R.ok(result);
    }

    @GetMapping("/records")
    public R<Page<PointsExchangeRecord>> getExchangeRecords(
            @RequestHeader("X-Student-Id") Long studentId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<PointsExchangeRecord> page = pointsExchangeService.getExchangeRecordPage(studentId, pageNum, pageSize);
        return R.ok(page);
    }
}
