package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.entity.StudyGroupMember;
import com.zixishi.server.service.StudyGroupMemberService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/group-member")
public class StudyGroupMemberController {

    @Resource
    private StudyGroupMemberService studyGroupMemberService;

    @PostMapping("/join")
    public R<Boolean> joinGroup(
            @RequestParam Long groupId,
            @RequestParam Long studentId,
            @RequestParam(required = false) String message) {
        boolean success = studyGroupMemberService.joinGroup(groupId, studentId, message);
        return R.ok(success);
    }

    @PostMapping("/leave")
    public R<Boolean> leaveGroup(@RequestParam Long groupId, @RequestParam Long studentId) {
        boolean success = studyGroupMemberService.leaveGroup(groupId, studentId);
        return R.ok(success);
    }

    @GetMapping("/list/{groupId}")
    public R<List<StudyGroupMember>> getGroupMembers(
            @PathVariable Long groupId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<StudyGroupMember> members = studyGroupMemberService.getGroupMembers(groupId, page, size);
        return R.ok(members);
    }

    @PutMapping("/role")
    public R<Boolean> updateMemberRole(
            @RequestParam Long groupId,
            @RequestParam Long memberId,
            @RequestParam String newRole,
            @RequestParam Long operatorId) {
        boolean success = studyGroupMemberService.updateMemberRole(groupId, memberId, newRole, operatorId);
        return R.ok(success);
    }

    @DeleteMapping("/remove")
    public R<Boolean> removeMember(
            @RequestParam Long groupId,
            @RequestParam Long memberId,
            @RequestParam Long operatorId) {
        boolean success = studyGroupMemberService.removeMember(groupId, memberId, operatorId);
        return R.ok(success);
    }

    @GetMapping("/statistics/{studentId}")
    public R<Map<String, Object>> getMemberStatistics(@PathVariable Long studentId) {
        Map<String, Object> stats = studyGroupMemberService.getMemberStatistics(studentId);
        return R.ok(stats);
    }
}
