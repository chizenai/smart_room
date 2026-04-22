package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.Reservation;
import com.zixishi.server.entity.Seat;
import com.zixishi.server.entity.SeatShare;
import com.zixishi.server.exception.BusinessException;
import com.zixishi.server.mapper.ReservationMapper;
import com.zixishi.server.mapper.SeatMapper;
import com.zixishi.server.mapper.SeatShareMapper;
import com.zixishi.server.service.SeatShareService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeatShareServiceImpl extends ServiceImpl<SeatShareMapper, SeatShare> implements SeatShareService {

    private final SeatShareMapper seatShareMapper;
    private final ReservationMapper reservationMapper;
    private final SeatMapper seatMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SeatShare createShare(SeatShare share, Long sharerId) {
        Reservation reservation = reservationMapper.selectById(share.getReservationId());
        if (reservation == null) {
            throw new BusinessException("RESERVATION_NOT_FOUND", "预约不存在");
        }
        
        if (!reservation.getStudentId().equals(sharerId)) {
            throw new BusinessException("NOT_RESERVATION_OWNER", "不是该预约的拥有者");
        }
        
        if (share.getShareDate() == null) {
            share.setShareDate(reservation.getReserveDate());
        }
        if (share.getStartTime() == null) {
            share.setStartTime(reservation.getStartTime());
        }
        if (share.getEndTime() == null) {
            share.setEndTime(reservation.getEndTime());
        }
        if (share.getSeatId() == null) {
            share.setSeatId(reservation.getSeatId());
        }
        
        share.setSharerId(sharerId);
        share.setShareStatus("AVAILABLE");
        share.setCreateTime(LocalDateTime.now());
        share.setUpdateTime(LocalDateTime.now());
        
        seatShareMapper.insert(share);
        
        log.info("创建座位分享：分享者ID={}, 预约ID={}, 分享类型={}", sharerId, share.getReservationId(), share.getShareType());
        return share;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SeatShare createTemporaryShare(Long reservationId, Long sharerId, String note) {
        SeatShare share = new SeatShare();
        share.setReservationId(reservationId);
        share.setShareType("TEMPORARY");
        share.setShareNote(note);
        return createShare(share, sharerId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SeatShare createTransfer(Long reservationId, Long sharerId, String note) {
        SeatShare share = new SeatShare();
        share.setReservationId(reservationId);
        share.setShareType("TRANSFER");
        share.setShareNote(note);
        return createShare(share, sharerId);
    }

    @Override
    public List<SeatShare> getAvailableShares(Long roomId, Integer page, Integer size) {
        Page<SeatShare> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SeatShare> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SeatShare::getShareStatus, "AVAILABLE")
               .ge(SeatShare::getShareDate, LocalDate.now())
               .orderByAsc(SeatShare::getShareDate)
               .orderByAsc(SeatShare::getStartTime);
        
        if (roomId != null) {
            List<Long> seatIds = seatMapper.selectObjs(
                new LambdaQueryWrapper<Seat>()
                    .eq(Seat::getRoomId, roomId)
                    .select(Seat::getId)
            ).stream().map(id -> (Long) id).toList();
            
            if (!seatIds.isEmpty()) {
                wrapper.in(SeatShare::getSeatId, seatIds);
            }
        }
        
        return seatShareMapper.selectPage(pageParam, wrapper).getRecords();
    }

    @Override
    public List<SeatShare> getMyShares(Long studentId, Integer page, Integer size) {
        Page<SeatShare> pageParam = new Page<>(page, size);
        return seatShareMapper.selectPage(pageParam,
            new LambdaQueryWrapper<SeatShare>()
                .eq(SeatShare::getSharerId, studentId)
                .orderByDesc(SeatShare::getCreateTime)
        ).getRecords();
    }

    @Override
    public List<SeatShare> getMyClaims(Long studentId, Integer page, Integer size) {
        Page<SeatShare> pageParam = new Page<>(page, size);
        return seatShareMapper.selectPage(pageParam,
            new LambdaQueryWrapper<SeatShare>()
                .eq(SeatShare::getRecipientId, studentId)
                .orderByDesc(SeatShare::getClaimTime)
        ).getRecords();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SeatShare claimShare(Long shareId, Long studentId) {
        SeatShare share = seatShareMapper.selectById(shareId);
        if (share == null) {
            throw new BusinessException("SHARE_NOT_FOUND", "分享不存在");
        }
        
        if (!"AVAILABLE".equals(share.getShareStatus())) {
            throw new BusinessException("SHARE_NOT_AVAILABLE", "该分享不可认领");
        }
        
        if (share.getSharerId().equals(studentId)) {
            throw new BusinessException("CANNOT_CLAIM_OWN_SHARE", "不能认领自己的分享");
        }
        
        share.setShareStatus("CLAIMED");
        share.setRecipientId(studentId);
        share.setClaimTime(LocalDateTime.now());
        share.setUpdateTime(LocalDateTime.now());
        
        seatShareMapper.updateById(share);
        
        log.info("认领座位分享：分享ID={}, 认领人ID={}", shareId, studentId);
        return share;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelShare(Long shareId, Long sharerId) {
        SeatShare share = seatShareMapper.selectById(shareId);
        if (share == null) {
            throw new BusinessException("SHARE_NOT_FOUND", "分享不存在");
        }
        
        if (!share.getSharerId().equals(sharerId)) {
            throw new BusinessException("NOT_SHARE_OWNER", "不是该分享的拥有者");
        }
        
        if ("CLAIMED".equals(share.getShareStatus())) {
            throw new BusinessException("SHARE_ALREADY_CLAIMED", "分享已被认领，无法取消");
        }
        
        share.setShareStatus("CANCELLED");
        share.setUpdateTime(LocalDateTime.now());
        
        log.info("取消座位分享：分享ID={}, 操作人ID={}", shareId, sharerId);
        return seatShareMapper.updateById(share) > 0;
    }

    @Override
    public Map<String, Object> getShareStatistics(Long studentId) {
        Long shareCount = seatShareMapper.selectCount(
            new LambdaQueryWrapper<SeatShare>()
                .eq(SeatShare::getSharerId, studentId)
        );
        
        Long claimCount = seatShareMapper.selectCount(
            new LambdaQueryWrapper<SeatShare>()
                .eq(SeatShare::getRecipientId, studentId)
        );
        
        Long claimedCount = seatShareMapper.selectCount(
            new LambdaQueryWrapper<SeatShare>()
                .eq(SeatShare::getSharerId, studentId)
                .eq(SeatShare::getShareStatus, "CLAIMED")
        );
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("shareCount", shareCount);
        stats.put("claimCount", claimCount);
        stats.put("claimedCount", claimedCount);
        
        return stats;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkExpiredShares() {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        
        List<SeatShare> expiredShares = seatShareMapper.selectList(
            new LambdaQueryWrapper<SeatShare>()
                .eq(SeatShare::getShareStatus, "AVAILABLE")
                .and(w -> w.lt(SeatShare::getShareDate, today)
                    .or(w2 -> w2.eq(SeatShare::getShareDate, today)
                        .lt(SeatShare::getEndTime, now)))
        );
        
        for (SeatShare share : expiredShares) {
            share.setShareStatus("EXPIRED");
            share.setUpdateTime(LocalDateTime.now());
            seatShareMapper.updateById(share);
        }
        
        if (!expiredShares.isEmpty()) {
            log.info("处理过期座位分享：{} 条", expiredShares.size());
        }
    }
}
