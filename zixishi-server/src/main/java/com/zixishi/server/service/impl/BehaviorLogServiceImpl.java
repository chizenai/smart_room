package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.BehaviorLog;
import com.zixishi.server.mapper.BehaviorLogMapper;
import com.zixishi.server.service.BehaviorLogService;
import org.springframework.stereotype.Service;

@Service
public class BehaviorLogServiceImpl extends ServiceImpl<BehaviorLogMapper, BehaviorLog> implements BehaviorLogService {
}
