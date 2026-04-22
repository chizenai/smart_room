package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.service.UserFollowService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user-follow")
public class UserFollowController {

    @Resource
    private UserFollowService userFollowService;

    @PostMapping
    public R<Boolean> follow(@RequestParam Long followerId, @RequestParam Long followingId) {
        boolean success = userFollowService.follow(followerId, followingId);
        return R.ok(success);
    }

    @DeleteMapping
    public R<Boolean> unfollow(@RequestParam Long followerId, @RequestParam Long followingId) {
        boolean success = userFollowService.unfollow(followerId, followingId);
        return R.ok(success);
    }

    @GetMapping("/following/{studentId}")
    public R<List<Map<String, Object>>> getFollowingList(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<Map<String, Object>> following = userFollowService.getFollowingList(studentId, page, size);
        return R.ok(following);
    }

    @GetMapping("/followers/{studentId}")
    public R<List<Map<String, Object>>> getFollowersList(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<Map<String, Object>> followers = userFollowService.getFollowersList(studentId, page, size);
        return R.ok(followers);
    }

    @GetMapping("/statistics/{studentId}")
    public R<Map<String, Object>> getFollowStatistics(@PathVariable Long studentId) {
        Map<String, Object> stats = userFollowService.getFollowStatistics(studentId);
        return R.ok(stats);
    }

    @GetMapping("/is-following")
    public R<Boolean> isFollowing(@RequestParam Long followerId, @RequestParam Long followingId) {
        boolean isFollowing = userFollowService.isFollowing(followerId, followingId);
        return R.ok(isFollowing);
    }
}
