package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.ChatMessage;
import com.zixishi.server.entity.ChatSession;

import java.util.List;
import java.util.Map;

public interface ChatService extends IService<ChatSession> {

    List<Map<String, Object>> getMySessions(Long studentId);

    Map<String, Object> getSessionDetail(Long sessionId, Long studentId);

    Page<ChatMessage> getSessionMessages(Long sessionId, Long studentId, Integer page, Integer size);

    ChatMessage sendMessage(Long sessionId, Long senderId, String messageType, String content, 
                             String mediaUrl, String mediaName, Long mediaSize, Long replyToId);

    ChatMessage sendGroupMessage(Long groupId, Long senderId, String messageType, String content,
                                   String mediaUrl, String mediaName, Long mediaSize, Long replyToId);

    ChatMessage sendPrivateMessage(Long otherUserId, Long senderId, String messageType, String content,
                                     String mediaUrl, String mediaName, Long mediaSize, Long replyToId);

    boolean markMessagesAsRead(Long sessionId, Long studentId);

    boolean recallMessage(Long messageId, Long studentId);

    boolean toggleMute(Long sessionId, Long studentId, Boolean isMuted);

    boolean toggleTop(Long sessionId, Long studentId, Boolean isTop);

    Map<String, Object> getOrCreatePrivateSession(Long user1Id, Long user2Id);

    ChatSession getOrCreateGroupSession(Long groupId);
}
