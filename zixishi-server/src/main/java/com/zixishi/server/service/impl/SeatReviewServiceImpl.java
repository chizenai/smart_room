package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.SeatReview;
import com.zixishi.server.mapper.SeatReviewMapper;
import com.zixishi.server.service.SeatReviewService;
import org.springframework.stereotype.Service;

@Service
public class SeatReviewServiceImpl extends ServiceImpl<SeatReviewMapper, SeatReview> implements SeatReviewService {
}
