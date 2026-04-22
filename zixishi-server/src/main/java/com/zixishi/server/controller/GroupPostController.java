package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.entity.GroupPost;
import com.zixishi.server.service.GroupPostService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/group-post")
public class GroupPostController {

    @Resource
    private GroupPostService groupPostService;

    @PostMapping
    public R<GroupPost> createPost(@RequestBody GroupPost post, @RequestParam Long studentId) {
        GroupPost createdPost = groupPostService.createPost(post, studentId);
        return R.ok(createdPost);
    }

    @GetMapping("/list/{groupId}")
    public R<List<GroupPost>> getGroupPosts(
            @PathVariable Long groupId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<GroupPost> posts = groupPostService.getGroupPosts(groupId, page, size);
        return R.ok(posts);
    }

    @GetMapping("/{postId}")
    public R<GroupPost> getPostDetail(@PathVariable Long postId) {
        GroupPost post = groupPostService.getPostDetail(postId);
        return R.ok(post);
    }

    @PutMapping("/{postId}")
    public R<Boolean> updatePost(
            @PathVariable Long postId,
            @RequestBody GroupPost post,
            @RequestParam Long operatorId) {
        boolean success = groupPostService.updatePost(postId, post, operatorId);
        return R.ok(success);
    }

    @DeleteMapping("/{postId}")
    public R<Boolean> deletePost(@PathVariable Long postId, @RequestParam Long operatorId) {
        boolean success = groupPostService.deletePost(postId, operatorId);
        return R.ok(success);
    }

    @PostMapping("/toggle-like")
    public R<Boolean> toggleLike(@RequestParam Long postId, @RequestParam Long studentId) {
        boolean isLiked = groupPostService.toggleLike(postId, studentId);
        return R.ok(isLiked);
    }

    @GetMapping("/with-comments/{postId}")
    public R<Map<String, Object>> getPostWithComments(
            @PathVariable Long postId,
            @RequestParam(defaultValue = "1") Integer commentPage,
            @RequestParam(defaultValue = "10") Integer commentSize) {
        Map<String, Object> result = groupPostService.getPostWithComments(postId, commentPage, commentSize);
        return R.ok(result);
    }

    @PostMapping("/set-top")
    public R<Boolean> setTopPost(
            @RequestParam Long postId,
            @RequestParam Long operatorId,
            @RequestParam boolean isTop) {
        boolean success = groupPostService.setTopPost(postId, operatorId, isTop);
        return R.ok(success);
    }
}
