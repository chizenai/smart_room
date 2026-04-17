package com.zixishi.server.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zixishi.server.common.R;
import com.zixishi.server.entity.ViolationRecord;
import com.zixishi.server.service.ViolationRecordService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/violation")
public class ViolationController {

    @Resource
    private ViolationRecordService violationRecordService;

    // 添加违约记录
    @PostMapping
    public R<Boolean> addViolation(@RequestBody ViolationRecord record) {
        record.setCreateTime(LocalDateTime.now());
        boolean success = violationRecordService.save(record);
        return R.ok(success);
    }

    // 获取学生的违约记录
    @GetMapping("/student/{studentId}")
    public R<List<ViolationRecord>> getViolationsByStudentId(@PathVariable Long studentId) {
        List<ViolationRecord> list = violationRecordService.lambdaQuery()
                .eq(ViolationRecord::getStudentId, studentId)
                .orderByDesc(ViolationRecord::getCreateTime)
                .list();
        return R.ok(list);
    }

    // 分页获取所有违约记录（管理员）
    @GetMapping("/page")
    public R<Page<ViolationRecord>> getViolationPage(
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(required = false) Long studentId) {
        Page<ViolationRecord> page = new Page<>(pageNum, pageSize);
        violationRecordService.lambdaQuery()
                .eq(studentId != null, ViolationRecord::getStudentId, studentId)
                .orderByDesc(ViolationRecord::getCreateTime)
                .page(page);
        return R.ok(page);
    }

    // 获取学生违约次数
    @GetMapping("/count/{studentId}")
    public R<Long> getViolationCount(@PathVariable Long studentId) {
        long count = violationRecordService.lambdaQuery()
                .eq(ViolationRecord::getStudentId, studentId)
                .count();
        return R.ok(count);
    }
}
