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
        try {
            Map<String, Object> exchangeList = pointsExchangeService.getExchangeList();
            return R.ok(exchangeList);
        } catch (Exception e) {
            return R.error("获取兑换列表失败：" + e.getMessage());
        }
    }

    @PostMapping("/exchange")
    public R<Map<String, Object>> exchange(
            @RequestParam Long studentId,
            @RequestParam String exchangeType) {
        try {
            ExchangeType type = ExchangeType.fromCode(exchangeType);
            if (type == null) {
                return R.error("无效的兑换类型");
            }
            Map<String, Object> result = pointsExchangeService.exchange(studentId, type);
            if ((Boolean) result.get("success")) {
                return R.ok(result);
            } else {
                return R.error((String) result.get("message"));
            }
        } catch (Exception e) {
            return R.error("兑换失败：" + e.getMessage());
        }
    }

    @GetMapping("/records")
    public R<Page<PointsExchangeRecord>> getExchangeRecords(
            @RequestParam Long studentId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Page<PointsExchangeRecord> page = pointsExchangeService.getExchangeRecordPage(studentId, pageNum, pageSize);
            return R.ok(page);
        } catch (Exception e) {
            return R.error("获取兑换记录失败：" + e.getMessage());
        }
    }
}
