package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.entity.SeatExchangeRequest;
import com.zixishi.server.service.SeatExchangeRequestService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seat-exchange")
public class SeatExchangeRequestController {

    @Resource
    private SeatExchangeRequestService seatExchangeRequestService;

    @PostMapping
    public R<SeatExchangeRequest> createRequest(
            @RequestBody SeatExchangeRequest request,
            @RequestParam Long requesterId) {
        SeatExchangeRequest createdRequest = seatExchangeRequestService.createRequest(request, requesterId);
        return R.ok(createdRequest);
    }

    @GetMapping("/my-requests/{studentId}")
    public R<List<SeatExchangeRequest>> getMyRequests(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<SeatExchangeRequest> requests = seatExchangeRequestService.getMyRequests(studentId, page, size);
        return R.ok(requests);
    }

    @GetMapping("/pending/{studentId}")
    public R<List<SeatExchangeRequest>> getPendingRequestsForMe(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<SeatExchangeRequest> requests = seatExchangeRequestService.getPendingRequestsForMe(studentId, page, size);
        return R.ok(requests);
    }

    @PostMapping("/accept")
    public R<Boolean> acceptRequest(@RequestParam Long requestId, @RequestParam Long handlerId) {
        boolean success = seatExchangeRequestService.acceptRequest(requestId, handlerId);
        return R.ok(success);
    }

    @PostMapping("/reject")
    public R<Boolean> rejectRequest(
            @RequestParam Long requestId,
            @RequestParam Long handlerId,
            @RequestParam(required = false) String remark) {
        boolean success = seatExchangeRequestService.rejectRequest(requestId, handlerId, remark);
        return R.ok(success);
    }

    @PostMapping("/cancel")
    public R<Boolean> cancelRequest(@RequestParam Long requestId, @RequestParam Long requesterId) {
        boolean success = seatExchangeRequestService.cancelRequest(requestId, requesterId);
        return R.ok(success);
    }
}
