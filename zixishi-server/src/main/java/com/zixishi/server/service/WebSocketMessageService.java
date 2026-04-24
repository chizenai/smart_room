package com.zixishi.server.service;

import com.zixishi.server.entity.ChatMessage;
import com.zixishi.server.entity.ChatSession;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

public interface WebSocketMessageService {

    void sendToUser(Long studentId, String destination, Object payload);

    void sendToGroup(Long groupId, String destination, Object payload);

    void sendToSession(Long sessionId, String destination, Object payload);

    void sendChatMessage(ChatMessage message, ChatSession session);

    void sendSystemNotification(Long studentId, String title, String content, Map<String, Object> extraData);

    void sendGroupNotification(Long groupId, String title, String content, Map<String, Object> extraData);

    void sendReservationReminder(Long studentId, String reminderType, Map<String, Object> reservationData);

    void sendPostMentionNotification(Long mentionedId, Long mentionerId, Long postId, String content);

    void sendTaskNotification(Long studentId, String taskName, String action, Map<String, Object> extraData);

    void sendAchievementNotification(Long studentId, String achievementName, Integer points);
}
