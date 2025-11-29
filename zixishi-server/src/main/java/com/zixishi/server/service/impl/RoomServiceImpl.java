package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.Room;
import com.zixishi.server.mapper.RoomMapper;
import com.zixishi.server.service.RoomService;
import org.springframework.stereotype.Service;

@Service
public class RoomServiceImpl extends ServiceImpl<RoomMapper, Room> implements RoomService {
}
