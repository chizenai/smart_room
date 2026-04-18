package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.PointsExchangeConfig;
import com.zixishi.server.entity.PointsExchangeRecord;

import java.util.List;
import java.util.Map;

public interface PointsExchangeConfigService extends IService<PointsExchangeConfig> {

    List<PointsExchangeConfig> getEnabledConfigs();

    List<PointsExchangeConfig> getAllConfigs();

    boolean toggleEnabled(Long id, Boolean enabled);

    boolean updateConfig(PointsExchangeConfig config);

    Page<PointsExchangeRecord> getAllExchangeRecords(Integer pageNum, Integer pageSize, String exchangeType, Integer status);

    Map<String, Object> getStudentAvailableExchanges(Long studentId);

    boolean useExtendReservation(Long studentId, Long reservationId);

    boolean updateSpecialSeatIcon(Long studentId, String iconUrl);

    Map<String, Object> getStudentExchangeSummary(Long studentId);

    boolean useRemoveViolation(Long studentId, Long violationRecordId);
}
