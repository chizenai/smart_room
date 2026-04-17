package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.SeatQueue;
import com.zixishi.server.mapper.SeatQueueMapper;
import com.zixishi.server.service.SeatQueueService;
import org.springframework.stereotype.Service;

@Service
public class SeatQueueServiceImpl extends ServiceImpl<SeatQueueMapper, SeatQueue> implements SeatQueueService {
}
