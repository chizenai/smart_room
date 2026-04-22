package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.entity.StudyGroup;
import com.zixishi.server.service.StudyGroupService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/study-group")
public class StudyGroupController {

    @Resource
    private StudyGroupService studyGroupService;

    @PostMapping
    public R<StudyGroup> createGroup(@RequestBody StudyGroup group, @RequestParam Long creatorId) {
        StudyGroup createdGroup = studyGroupService.createGroup(group, creatorId);
        return R.ok(createdGroup);
    }

    @GetMapping("/{groupId}")
    public R<StudyGroup> getGroupDetail(@PathVariable Long groupId) {
        StudyGroup group = studyGroupService.getGroupDetail(groupId);
        return R.ok(group);
    }

    @GetMapping("/search")
    public R<List<StudyGroup>> searchGroups(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<StudyGroup> groups = studyGroupService.searchGroups(keyword, page, size);
        return R.ok(groups);
    }

    @GetMapping("/my/{studentId}")
    public R<List<StudyGroup>> getMyGroups(@PathVariable Long studentId) {
        List<StudyGroup> groups = studyGroupService.getMyGroups(studentId);
        return R.ok(groups);
    }

    @PutMapping("/{groupId}")
    public R<Boolean> updateGroup(
            @PathVariable Long groupId,
            @RequestBody StudyGroup group,
            @RequestParam Long operatorId) {
        boolean success = studyGroupService.updateGroup(groupId, group, operatorId);
        return R.ok(success);
    }

    @DeleteMapping("/{groupId}")
    public R<Boolean> disbandGroup(@PathVariable Long groupId, @RequestParam Long operatorId) {
        boolean success = studyGroupService.disbandGroup(groupId, operatorId);
        return R.ok(success);
    }

    @GetMapping("/ranking/{groupId}")
    public R<List<Map<String, Object>>> getGroupRanking(
            @PathVariable Long groupId,
            @RequestParam(defaultValue = "study_time") String type,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<Map<String, Object>> ranking = studyGroupService.getGroupRanking(groupId, type, page, size);
        return R.ok(ranking);
    }

    @GetMapping("/statistics/{groupId}")
    public R<Map<String, Object>> getGroupStatistics(@PathVariable Long groupId) {
        Map<String, Object> stats = studyGroupService.getGroupStatistics(groupId);
        return R.ok(stats);
    }
}
