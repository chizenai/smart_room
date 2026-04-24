package com.zixishi.server.service.impl;

import com.zixishi.server.entity.ChatMessage;
import com.zixishi.server.entity.ChatSession;
import com.zixishi.server.service.WebSocketMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketMessageServiceImpl implements WebSocketMessageService {

    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public void sendToUser(Long studentId, String destination, Object payload) {
        try {
            messagingTemplate.convertAndSendToUser(
                String.valueOf(studentId),
                destination,
                payload
            );
            log.debug("发送消息到用户：studentId={}, destination={}", studentId, destination);
        } catch (Exception e) {
            log.warn("发送WebSocket消息失败：studentId={}, error={}", studentId, e.getMessage());
        }
    }

    @Override
    public void sendToGroup(Long groupId, String destination, Object payload) {
        try {
            messagingTemplate.convertAndSend(
                "/topic/group/" + groupId + destination,
                payload
            );
            log.debug("发送消息到小组：groupId={}, destination={}", groupId, destination);
        } catch (Exception e) {
            log.warn("发送小组WebSocket消息失败：groupId={}, error={}", groupId, e.getMessage());
        }
    }

    @Override
    public void sendToSession(Long sessionId, String destination, Object payload) {
        try {
            messagingTemplate.convertAndSend(
                "/topic/session/" + sessionId + destination,
                payload
            );
            log.debug("发送消息到会话：sessionId={}, destination={}", sessionId, destination);
        } catch (Exception e) {
            log.warn("发送会话WebSocket消息失败：sessionId={}, error={}", sessionId, e.getMessage());
        }
    }

    @Override
    public void sendChatMessage(ChatMessage message, ChatSession session) {
        Map<String, Object> messageData = new HashMap<>();
        messageData.put("messageId", message.getId());
        messageData.put("sessionId", message.getSessionId());
        messageData.put("sessionType", session.getSessionType());
        messageData.put("groupId", session.getGroupId());
        messageData.put("senderId", message.getSenderId());
        messageData.put("messageType", message.getMessageType());
        messageData.put("content", message.getContent());
        messageData.put("mediaUrl", message.getMediaUrl());
        messageData.put("mediaName", message.getMediaName());
        messageData.put("mediaSize", message.getMediaSize());
        messageData.put("replyToId", message.getReplyToId());
        messageData.put("sendTime", message.getSendTime());
        messageData.put("isRecalled", message.getIsRecalled());

        sendToSession(message.getSessionId(), "/chat/message", messageData);

        messageData.put("sessionName", session.getName());
        messageData.put("sessionAvatar", session.getAvatar());
        sendToUser(message.getSenderId(), "/queue/chat/sent", messageData);
    }

    @Override
    public void sendSystemNotification(Long studentId, String title, String content, Map<String, Object> extraData) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "SYSTEM");
        notification.put("title", title);
        notification.put("content", content);
        notification.put("extraData", extraData);
        notification.put("timestamp", System.currentTimeMillis());

        sendToUser(studentId, "/queue/notification", notification);
        log.info("发送系统通知：studentId={}, title={}", studentId, title);
    }

    @Override
    public void sendGroupNotification(Long groupId, String title, String content, Map<String, Object> extraData) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "GROUP");
        notification.put("groupId", groupId);
        notification.put("title", title);
        notification.put("content", content);
        notification.put("extraData", extraData);
        notification.put("timestamp", System.currentTimeMillis());

        sendToGroup(groupId, "/notification", notification);
        log.info("发送小组通知：groupId={}, title={}", groupId, title);
    }

    @Override
    public void sendReservationReminder(Long studentId, String reminderType, Map<String, Object> reservationData) {
        Map<String, Object> reminder = new HashMap<>();
        reminder.put("type", "RESERVATION");
        reminder.put("reminderType", reminderType);
        reminder.put("reservationData", reservationData);
        reminder.put("timestamp", System.currentTimeMillis());

        String title = switch (reminderType) {
            case "BEFORE_1H" -> "预约提醒";
            case "BEFORE_30M" -> "预约即将开始";
            case "START" -> "预约已开始";
            default -> "预约提醒";
        };
        reminder.put("title", title);

        sendToUser(studentId, "/queue/reminder", reminder);
        log.info("发送预约提醒：studentId={}, reminderType={}", studentId, reminderType);
    }

    @Override
    public void sendPostMentionNotification(Long mentionedId, Long mentionerId, Long postId, String content) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "MENTION");
        notification.put("mentionerId", mentionerId);
        notification.put("postId", postId);
        notification.put("content", content);
        notification.put("timestamp", System.currentTimeMillis());
        notification.put("title", "有人@你");

        sendToUser(mentionedId, "/queue/mention", notification);
        log.info("发送@提及通知：mentionedId={}, mentionerId={}, postId={}", mentionedId, mentionerId, postId);
    }

    @Override
    public void sendTaskNotification(Long studentId, String taskName, String action, Map<String, Object> extraData) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "TASK");
        notification.put("taskName", taskName);
        notification.put("action", action);
        notification.put("extraData", extraData);
        notification.put("timestamp", System.currentTimeMillis());

        String title = switch (action) {
            case "COMPLETED" -> "任务完成";
            case "NEW" -> "新任务";
            case "EXPIRED" -> "任务过期";
            default -> "任务提醒";
        };
        notification.put("title", title);

        sendToUser(studentId, "/queue/task", notification);
        log.info("发送任务通知：studentId={}, taskName={}, action={}", studentId, taskName, action);
    }

    @Override
    public void sendAchievementNotification(Long studentId, String achievementName, Integer points) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "ACHIEVEMENT");
        notification.put("achievementName", achievementName);
        notification.put("points", points);
        notification.put("timestamp", System.currentTimeMillis());
        notification.put("title", "成就解锁");
        notification.put("content", "恭喜你解锁了成就：" + achievementName);

        sendToUser(studentId, "/queue/achievement", notification);
        log.info("发送成就解锁通知：studentId={}, achievementName={}, points={}", studentId, achievementName, points);
    }
}
