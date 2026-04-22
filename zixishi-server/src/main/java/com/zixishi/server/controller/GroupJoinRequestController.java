package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.entity.GroupJoinRequest;
import com.zixishi.server.service.GroupJoinRequestService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/group-join-request")
public class GroupJoinRequestController {

    @Resource
    private GroupJoinRequestService groupJoinRequestService;

    @PostMapping
    public R<GroupJoinRequest> createRequest(
            @RequestParam Long groupId,
            @RequestParam Long studentId,
            @RequestParam(required = false) String message) {
        GroupJoinRequest request = groupJoinRequestService.createRequest(groupId, studentId, message);
        return R.ok(request);
    }

    @GetMapping("/pending/{groupId}")
    public R<List<GroupJoinRequest>> getPendingRequests(@PathVariable Long groupId) {
        List<GroupJoinRequest> requests = groupJoinRequestService.getPendingRequests(groupId);
        return R.ok(requests);
    }

    @PostMapping("/approve")
    public R<Boolean> approveRequest(
            @RequestParam Long requestId,
            @RequestParam Long handlerId,
            @RequestParam(required = false) String remark) {
        boolean success = groupJoinRequestService.approveRequest(requestId, handlerId, remark);
        return R.ok(success);
    }

    @PostMapping("/reject")
    public R<Boolean> rejectRequest(
            @RequestParam Long requestId,
            @RequestParam Long handlerId,
            @RequestParam(required = false) String remark) {
        boolean success = groupJoinRequestService.rejectRequest(requestId, handlerId, remark);
        return R.ok(success);
    }

    @PostMapping("/cancel")
    public R<Boolean> cancelRequest(@RequestParam Long requestId, @RequestParam Long studentId) {
        boolean success = groupJoinRequestService.cancelRequest(requestId, studentId);
        return R.ok(success);
    }
}
