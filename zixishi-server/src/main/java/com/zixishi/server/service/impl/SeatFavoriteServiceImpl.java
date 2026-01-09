package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.SeatFavorite;
import com.zixishi.server.mapper.SeatFavoriteMapper;
import com.zixishi.server.service.SeatFavoriteService;
import org.springframework.stereotype.Service;

@Service
public class SeatFavoriteServiceImpl extends ServiceImpl<SeatFavoriteMapper, SeatFavorite> implements SeatFavoriteService {
}
