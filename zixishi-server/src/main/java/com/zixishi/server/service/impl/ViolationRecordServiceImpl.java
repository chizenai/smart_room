package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.ViolationRecord;
import com.zixishi.server.mapper.ViolationRecordMapper;
import com.zixishi.server.service.ViolationRecordService;
import org.springframework.stereotype.Service;

@Service
public class ViolationRecordServiceImpl extends ServiceImpl<ViolationRecordMapper, ViolationRecord> implements ViolationRecordService {
}
