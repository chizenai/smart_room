package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.entity.StudyPost;
import com.zixishi.server.service.StudyPostService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/study-post")
public class StudyPostController {

    @Resource
    private StudyPostService studyPostService;

    @PostMapping
    public R<StudyPost> createPost(@RequestBody StudyPost post, @RequestParam Long studentId) {
        StudyPost createdPost = studyPostService.createPost(post, studentId);
        return R.ok(createdPost);
    }

    @PostMapping("/checkin")
    public R<StudyPost> createCheckinPost(
            @RequestParam Long studentId,
            @RequestParam Integer studyMinutes,
            @RequestParam(required = false) String studyContent,
            @RequestParam(required = false) Long seatId,
            @RequestParam(required = false) Long roomId) {
        StudyPost post = studyPostService.createCheckinPost(studentId, studyMinutes, studyContent, seatId, roomId);
        return R.ok(post);
    }

    @GetMapping("/following")
    public R<List<StudyPost>> getFollowingPosts(
            @RequestParam Long studentId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<StudyPost> posts = studyPostService.getFollowingPosts(studentId, page, size);
        return R.ok(posts);
    }

    @GetMapping("/public")
    public R<List<StudyPost>> getPublicPosts(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<StudyPost> posts = studyPostService.getPublicPosts(page, size);
        return R.ok(posts);
    }

    @GetMapping("/my/{studentId}")
    public R<List<StudyPost>> getMyPosts(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<StudyPost> posts = studyPostService.getMyPosts(studentId, page, size);
        return R.ok(posts);
    }

    @GetMapping("/user/{userId}")
    public R<List<StudyPost>> getUserPosts(
            @PathVariable Long userId,
            @RequestParam Long viewerId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<StudyPost> posts = studyPostService.getUserPosts(userId, viewerId, page, size);
        return R.ok(posts);
    }

    @GetMapping("/{postId}")
    public R<StudyPost> getPostDetail(@PathVariable Long postId, @RequestParam Long viewerId) {
        StudyPost post = studyPostService.getPostDetail(postId, viewerId);
        return R.ok(post);
    }

    @PutMapping("/{postId}")
    public R<Boolean> updatePost(
            @PathVariable Long postId,
            @RequestBody StudyPost post,
            @RequestParam Long operatorId) {
        boolean success = studyPostService.updatePost(postId, post, operatorId);
        return R.ok(success);
    }

    @DeleteMapping("/{postId}")
    public R<Boolean> deletePost(@PathVariable Long postId, @RequestParam Long operatorId) {
        boolean success = studyPostService.deletePost(postId, operatorId);
        return R.ok(success);
    }

    @PostMapping("/toggle-like")
    public R<Boolean> toggleLike(@RequestParam Long postId, @RequestParam Long studentId) {
        boolean isLiked = studyPostService.toggleLike(postId, studentId);
        return R.ok(isLiked);
    }

    @GetMapping("/with-comments/{postId}")
    public R<Map<String, Object>> getPostWithComments(
            @PathVariable Long postId,
            @RequestParam Long viewerId,
            @RequestParam(defaultValue = "1") Integer commentPage,
            @RequestParam(defaultValue = "10") Integer commentSize) {
        Map<String, Object> result = studyPostService.getPostWithComments(postId, viewerId, commentPage, commentSize);
        return R.ok(result);
    }

    @PostMapping("/share")
    public R<Boolean> sharePost(
            @RequestParam Long originalPostId,
            @RequestParam Long sharerId,
            @RequestParam(required = false) String shareContent) {
        boolean success = studyPostService.sharePost(originalPostId, sharerId, shareContent);
        return R.ok(success);
    }

    @GetMapping("/statistics/{studentId}")
    public R<Map<String, Object>> getPostStatistics(@PathVariable Long studentId) {
        Map<String, Object> stats = studyPostService.getPostStatistics(studentId);
        return R.ok(stats);
    }
}
