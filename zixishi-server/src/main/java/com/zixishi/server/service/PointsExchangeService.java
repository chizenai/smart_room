package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.PointsExchangeRecord;
import com.zixishi.server.enums.ExchangeType;

import java.util.Map;

public interface PointsExchangeService extends IService<PointsExchangeRecord> {

    Map<String, Object> exchange(Long studentId, ExchangeType exchangeType);

    Page<PointsExchangeRecord> getExchangeRecordPage(Long studentId, Integer pageNum, Integer pageSize);

    Map<String, Object> getExchangeList();
}
