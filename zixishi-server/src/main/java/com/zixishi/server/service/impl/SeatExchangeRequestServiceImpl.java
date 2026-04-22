package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.Reservation;
import com.zixishi.server.entity.SeatExchangeRequest;
import com.zixishi.server.exception.BusinessException;
import com.zixishi.server.mapper.ReservationMapper;
import com.zixishi.server.mapper.SeatExchangeRequestMapper;
import com.zixishi.server.service.SeatExchangeRequestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeatExchangeRequestServiceImpl extends ServiceImpl<SeatExchangeRequestMapper, SeatExchangeRequest> implements SeatExchangeRequestService {

    private final SeatExchangeRequestMapper seatExchangeRequestMapper;
    private final ReservationMapper reservationMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SeatExchangeRequest createRequest(SeatExchangeRequest request, Long requesterId) {
        Reservation requesterReservation = reservationMapper.selectById(request.getRequesterReservationId());
        if (requesterReservation == null) {
            throw new BusinessException("RESERVATION_NOT_FOUND", "您的预约不存在");
        }
        
        if (!requesterReservation.getStudentId().equals(requesterId)) {
            throw new BusinessException("NOT_RESERVATION_OWNER", "不是该预约的拥有者");
        }
        
        Reservation targetReservation = reservationMapper.selectById(request.getTargetReservationId());
        if (targetReservation == null) {
            throw new BusinessException("TARGET_RESERVATION_NOT_FOUND", "目标预约不存在");
        }
        
        if (!targetReservation.getReserveDate().equals(requesterReservation.getReserveDate())) {
            throw new BusinessException("DIFFERENT_DATE", "只能交换同一天的座位");
        }
        
        SeatExchangeRequest existingRequest = seatExchangeRequestMapper.selectOne(
            new LambdaQueryWrapper<SeatExchangeRequest>()
                .eq(SeatExchangeRequest::getRequesterId, requesterId)
                .eq(SeatExchangeRequest::getTargetReservationId, request.getTargetReservationId())
                .eq(SeatExchangeRequest::getStatus, "PENDING")
        );
        
        if (existingRequest != null) {
            throw new BusinessException("REQUEST_ALREADY_EXISTS", "您已有待处理的交换请求");
        }
        
        request.setRequesterId(requesterId);
        request.setRequesterSeatId(requesterReservation.getSeatId());
        request.setTargetId(targetReservation.getStudentId());
        request.setTargetSeatId(targetReservation.getSeatId());
        request.setExchangeDate(requesterReservation.getReserveDate());
        request.setStatus("PENDING");
        request.setCreateTime(LocalDateTime.now());
        request.setUpdateTime(LocalDateTime.now());
        
        seatExchangeRequestMapper.insert(request);
        
        log.info("创建座位交换请求：请求者ID={}, 目标用户ID={}", requesterId, targetReservation.getStudentId());
        return request;
    }

    @Override
    public List<SeatExchangeRequest> getMyRequests(Long studentId, Integer page, Integer size) {
        Page<SeatExchangeRequest> pageParam = new Page<>(page, size);
        return seatExchangeRequestMapper.selectPage(pageParam,
            new LambdaQueryWrapper<SeatExchangeRequest>()
                .eq(SeatExchangeRequest::getRequesterId, studentId)
                .orderByDesc(SeatExchangeRequest::getCreateTime)
        ).getRecords();
    }

    @Override
    public List<SeatExchangeRequest> getPendingRequestsForMe(Long studentId, Integer page, Integer size) {
        Page<SeatExchangeRequest> pageParam = new Page<>(page, size);
        return seatExchangeRequestMapper.selectPage(pageParam,
            new LambdaQueryWrapper<SeatExchangeRequest>()
                .eq(SeatExchangeRequest::getTargetId, studentId)
                .eq(SeatExchangeRequest::getStatus, "PENDING")
                .orderByDesc(SeatExchangeRequest::getCreateTime)
        ).getRecords();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean acceptRequest(Long requestId, Long handlerId) {
        SeatExchangeRequest request = seatExchangeRequestMapper.selectById(requestId);
        if (request == null) {
            throw new BusinessException("REQUEST_NOT_FOUND", "请求不存在");
        }
        
        if (!"PENDING".equals(request.getStatus())) {
            throw new BusinessException("REQUEST_ALREADY_HANDLED", "请求已处理");
        }
        
        if (!request.getTargetId().equals(handlerId)) {
            throw new BusinessException("NO_PERMISSION", "无权限处理该请求");
        }
        
        Reservation requesterReservation = reservationMapper.selectById(request.getRequesterReservationId());
        Reservation targetReservation = reservationMapper.selectById(request.getTargetReservationId());
        
        if (requesterReservation != null && targetReservation != null) {
            Long tempSeatId = requesterReservation.getSeatId();
            requesterReservation.setSeatId(targetReservation.getSeatId());
            targetReservation.setSeatId(tempSeatId);
            
            requesterReservation.setUpdateTime(LocalDateTime.now());
            targetReservation.setUpdateTime(LocalDateTime.now());
            
            reservationMapper.updateById(requesterReservation);
            reservationMapper.updateById(targetReservation);
        }
        
        request.setStatus("ACCEPTED");
        request.setHandlerTime(LocalDateTime.now());
        request.setUpdateTime(LocalDateTime.now());
        
        log.info("接受座位交换请求：请求ID={}, 操作人ID={}", requestId, handlerId);
        return seatExchangeRequestMapper.updateById(request) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean rejectRequest(Long requestId, Long handlerId, String remark) {
        SeatExchangeRequest request = seatExchangeRequestMapper.selectById(requestId);
        if (request == null) {
            throw new BusinessException("REQUEST_NOT_FOUND", "请求不存在");
        }
        
        if (!"PENDING".equals(request.getStatus())) {
            throw new BusinessException("REQUEST_ALREADY_HANDLED", "请求已处理");
        }
        
        if (!request.getTargetId().equals(handlerId)) {
            throw new BusinessException("NO_PERMISSION", "无权限处理该请求");
        }
        
        request.setStatus("REJECTED");
        request.setHandlerTime(LocalDateTime.now());
        request.setHandlerRemark(remark);
        request.setUpdateTime(LocalDateTime.now());
        
        log.info("拒绝座位交换请求：请求ID={}, 操作人ID={}", requestId, handlerId);
        return seatExchangeRequestMapper.updateById(request) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelRequest(Long requestId, Long requesterId) {
        SeatExchangeRequest request = seatExchangeRequestMapper.selectById(requestId);
        if (request == null) {
            throw new BusinessException("REQUEST_NOT_FOUND", "请求不存在");
        }
        
        if (!"PENDING".equals(request.getStatus())) {
            throw new BusinessException("REQUEST_ALREADY_HANDLED", "请求已处理");
        }
        
        if (!request.getRequesterId().equals(requesterId)) {
            throw new BusinessException("NO_PERMISSION", "无权限取消该请求");
        }
        
        request.setStatus("CANCELLED");
        request.setUpdateTime(LocalDateTime.now());
        
        log.info("取消座位交换请求：请求ID={}, 操作人ID={}", requestId, requesterId);
        return seatExchangeRequestMapper.updateById(request) > 0;
    }
}
