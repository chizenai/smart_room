package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.DailyCheckin;

import java.util.Map;

public interface DailyCheckinService extends IService<DailyCheckin> {

    Map<String, Object> getCheckinStatus(Long studentId);

    Map<String, Object> doCheckin(Long studentId);

    boolean hasCheckedToday(Long studentId);
}
