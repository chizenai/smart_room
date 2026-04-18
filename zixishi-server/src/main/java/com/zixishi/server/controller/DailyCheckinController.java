package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.service.DailyCheckinService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/checkin")
public class DailyCheckinController {

    @Resource
    private DailyCheckinService dailyCheckinService;

    @GetMapping("/status")
    public R<Map<String, Object>> getCheckinStatus(@RequestParam Long studentId) {
        try {
            Map<String, Object> status = dailyCheckinService.getCheckinStatus(studentId);
            return R.ok(status);
        } catch (Exception e) {
            return R.error("获取签到状态失败：" + e.getMessage());
        }
    }

    @PostMapping
    public R<Map<String, Object>> doCheckin(@RequestParam Long studentId) {
        try {
            Map<String, Object> result = dailyCheckinService.doCheckin(studentId);
            if ((Boolean) result.get("success")) {
                return R.ok(result);
            } else {
                return R.error((String) result.get("message"));
            }
        } catch (Exception e) {
            return R.error("签到失败：" + e.getMessage());
        }
    }

    @GetMapping("/has-checked")
    public R<Boolean> hasCheckedToday(@RequestParam Long studentId) {
        try {
            boolean hasChecked = dailyCheckinService.hasCheckedToday(studentId);
            return R.ok(hasChecked);
        } catch (Exception e) {
            return R.error("检查签到状态失败：" + e.getMessage());
        }
    }
}
