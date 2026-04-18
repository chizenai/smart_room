package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.PointsTransaction;
import com.zixishi.server.enums.PointsSource;

import java.util.List;
import java.util.Map;

public interface PointsTransactionService extends IService<PointsTransaction> {

    boolean addPoints(Long studentId, PointsSource source, Long sourceId);

    boolean deductPoints(Long studentId, Integer points, String description, String source, Long sourceId);

    Page<PointsTransaction> getTransactionPage(Long studentId, Integer pageNum, Integer pageSize);

    List<Map<String, Object>> getPointsRanking(Integer limit);

    Map<String, Object> getPointsSummary(Long studentId);
}
