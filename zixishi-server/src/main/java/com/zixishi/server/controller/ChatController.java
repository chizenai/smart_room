package com.zixishi.server.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zixishi.server.common.R;
import com.zixishi.server.entity.ChatMessage;
import com.zixishi.server.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "即时通讯", description = "聊天会话和消息管理接口")
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Resource
    private ChatService chatService;

    @Operation(summary = "获取我的会话列表")
    @GetMapping("/sessions")
    public R<List<Map<String, Object>>> getMySessions(@RequestParam Long studentId) {
        List<Map<String, Object>> sessions = chatService.getMySessions(studentId);
        return R.ok(sessions);
    }

    @Operation(summary = "获取会话详情")
    @GetMapping("/sessions/{sessionId}")
    public R<Map<String, Object>> getSessionDetail(
            @PathVariable Long sessionId,
            @RequestParam Long studentId) {
        Map<String, Object> detail = chatService.getSessionDetail(sessionId, studentId);
        return R.ok(detail);
    }

    @Operation(summary = "获取会话消息列表")
    @GetMapping("/sessions/{sessionId}/messages")
    public R<Page<ChatMessage>> getSessionMessages(
            @PathVariable Long sessionId,
            @RequestParam Long studentId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Page<ChatMessage> messages = chatService.getSessionMessages(sessionId, studentId, page, size);
        return R.ok(messages);
    }

    @Operation(summary = "发送消息到会话")
    @PostMapping("/sessions/{sessionId}/messages")
    public R<ChatMessage> sendMessage(
            @PathVariable Long sessionId,
            @RequestParam Long senderId,
            @RequestParam(required = false, defaultValue = "TEXT") String messageType,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) String mediaUrl,
            @RequestParam(required = false) String mediaName,
            @RequestParam(required = false, defaultValue = "0") Long mediaSize,
            @RequestParam(required = false) Long replyToId) {
        ChatMessage message = chatService.sendMessage(
            sessionId, senderId, messageType, content, mediaUrl, mediaName, mediaSize, replyToId
        );
        return R.ok(message);
    }

    @Operation(summary = "发送小组消息")
    @PostMapping("/group/{groupId}/messages")
    public R<ChatMessage> sendGroupMessage(
            @PathVariable Long groupId,
            @RequestParam Long senderId,
            @RequestParam(required = false, defaultValue = "TEXT") String messageType,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) String mediaUrl,
            @RequestParam(required = false) String mediaName,
            @RequestParam(required = false, defaultValue = "0") Long mediaSize,
            @RequestParam(required = false) Long replyToId) {
        ChatMessage message = chatService.sendGroupMessage(
            groupId, senderId, messageType, content, mediaUrl, mediaName, mediaSize, replyToId
        );
        return R.ok(message);
    }

    @Operation(summary = "发送私信")
    @PostMapping("/private/{otherUserId}/messages")
    public R<ChatMessage> sendPrivateMessage(
            @PathVariable Long otherUserId,
            @RequestParam Long senderId,
            @RequestParam(required = false, defaultValue = "TEXT") String messageType,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) String mediaUrl,
            @RequestParam(required = false) String mediaName,
            @RequestParam(required = false, defaultValue = "0") Long mediaSize,
            @RequestParam(required = false) Long replyToId) {
        ChatMessage message = chatService.sendPrivateMessage(
            otherUserId, senderId, messageType, content, mediaUrl, mediaName, mediaSize, replyToId
        );
        return R.ok(message);
    }

    @Operation(summary = "标记消息为已读")
    @PutMapping("/sessions/{sessionId}/read")
    public R<Boolean> markMessagesAsRead(
            @PathVariable Long sessionId,
            @RequestParam Long studentId) {
        boolean success = chatService.markMessagesAsRead(sessionId, studentId);
        return R.ok(success);
    }

    @Operation(summary = "撤回消息")
    @PutMapping("/messages/{messageId}/recall")
    public R<Boolean> recallMessage(
            @PathVariable Long messageId,
            @RequestParam Long studentId) {
        boolean success = chatService.recallMessage(messageId, studentId);
        return R.ok(success);
    }

    @Operation(summary = "设置会话免打扰")
    @PutMapping("/sessions/{sessionId}/mute")
    public R<Boolean> toggleMute(
            @PathVariable Long sessionId,
            @RequestParam Long studentId,
            @RequestParam Boolean isMuted) {
        boolean success = chatService.toggleMute(sessionId, studentId, isMuted);
        return R.ok(success);
    }

    @Operation(summary = "设置会话置顶")
    @PutMapping("/sessions/{sessionId}/top")
    public R<Boolean> toggleTop(
            @PathVariable Long sessionId,
            @RequestParam Long studentId,
            @RequestParam Boolean isTop) {
        boolean success = chatService.toggleTop(sessionId, studentId, isTop);
        return R.ok(success);
    }

    @Operation(summary = "获取或创建私信会话")
    @PostMapping("/private/session")
    public R<Map<String, Object>> getOrCreatePrivateSession(
            @RequestParam Long user1Id,
            @RequestParam Long user2Id) {
        Map<String, Object> result = chatService.getOrCreatePrivateSession(user1Id, user2Id);
        return R.ok(result);
    }

    @Operation(summary = "获取或创建小组会话")
    @PostMapping("/group/session")
    public R<Map<String, Object>> getOrCreateGroupSession(@RequestParam Long groupId) {
        chatService.getOrCreateGroupSession(groupId);
        return R.ok();
    }
}
