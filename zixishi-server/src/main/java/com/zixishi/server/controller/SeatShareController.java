package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.entity.SeatShare;
import com.zixishi.server.service.SeatShareService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seat-share")
public class SeatShareController {

    @Resource
    private SeatShareService seatShareService;

    @PostMapping
    public R<SeatShare> createShare(@RequestBody SeatShare share, @RequestParam Long sharerId) {
        SeatShare createdShare = seatShareService.createShare(share, sharerId);
        return R.ok(createdShare);
    }

    @PostMapping("/temporary")
    public R<SeatShare> createTemporaryShare(
            @RequestParam Long reservationId,
            @RequestParam Long sharerId,
            @RequestParam(required = false) String note) {
        SeatShare share = seatShareService.createTemporaryShare(reservationId, sharerId, note);
        return R.ok(share);
    }

    @PostMapping("/transfer")
    public R<SeatShare> createTransfer(
            @RequestParam Long reservationId,
            @RequestParam Long sharerId,
            @RequestParam(required = false) String note) {
        SeatShare share = seatShareService.createTransfer(reservationId, sharerId, note);
        return R.ok(share);
    }

    @GetMapping("/available")
    public R<List<SeatShare>> getAvailableShares(
            @RequestParam(required = false) Long roomId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<SeatShare> shares = seatShareService.getAvailableShares(roomId, page, size);
        return R.ok(shares);
    }

    @GetMapping("/my-shares/{studentId}")
    public R<List<SeatShare>> getMyShares(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<SeatShare> shares = seatShareService.getMyShares(studentId, page, size);
        return R.ok(shares);
    }

    @GetMapping("/my-claims/{studentId}")
    public R<List<SeatShare>> getMyClaims(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<SeatShare> claims = seatShareService.getMyClaims(studentId, page, size);
        return R.ok(claims);
    }

    @PostMapping("/claim")
    public R<SeatShare> claimShare(@RequestParam Long shareId, @RequestParam Long studentId) {
        SeatShare share = seatShareService.claimShare(shareId, studentId);
        return R.ok(share);
    }

    @PostMapping("/cancel")
    public R<Boolean> cancelShare(@RequestParam Long shareId, @RequestParam Long sharerId) {
        boolean success = seatShareService.cancelShare(shareId, sharerId);
        return R.ok(success);
    }

    @GetMapping("/statistics/{studentId}")
    public R<Map<String, Object>> getShareStatistics(@PathVariable Long studentId) {
        Map<String, Object> stats = seatShareService.getShareStatistics(studentId);
        return R.ok(stats);
    }
}
