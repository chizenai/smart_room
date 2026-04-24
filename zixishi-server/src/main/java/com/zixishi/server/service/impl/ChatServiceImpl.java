package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.*;
import com.zixishi.server.exception.BusinessException;
import com.zixishi.server.mapper.*;
import com.zixishi.server.service.ChatService;
import com.zixishi.server.service.WebSocketMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl extends ServiceImpl<ChatSessionMapper, ChatSession> implements ChatService {

    private final ChatSessionMapper chatSessionMapper;
    private final ChatSessionMemberMapper chatSessionMemberMapper;
    private final ChatMessageMapper chatMessageMapper;
    private final PrivateChatRelationMapper privateChatRelationMapper;
    private final StudyGroupMapper studyGroupMapper;
    private final StudyGroupMemberMapper studyGroupMemberMapper;
    private final StudentMapper studentMapper;
    private final WebSocketMessageService webSocketMessageService;

    @Override
    public List<Map<String, Object>> getMySessions(Long studentId) {
        List<ChatSessionMember> members = chatSessionMemberMapper.selectList(
            new LambdaQueryWrapper<ChatSessionMember>()
                .eq(ChatSessionMember::getStudentId, studentId)
                .eq(ChatSessionMember::getIsActive, 1)
                .orderByDesc(ChatSessionMember::getIsTop)
        );

        if (members.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> sessionIds = new ArrayList<>();
        Map<Long, ChatSessionMember> memberMap = new HashMap<>();
        for (ChatSessionMember member : members) {
            sessionIds.add(member.getSessionId());
            memberMap.put(member.getSessionId(), member);
        }

        List<ChatSession> sessions = chatSessionMapper.selectList(
            new LambdaQueryWrapper<ChatSession>()
                .in(ChatSession::getId, sessionIds)
                .orderByDesc(ChatSession::getLastMessageTime)
        );

        List<Map<String, Object>> result = new ArrayList<>();
        for (ChatSession session : sessions) {
            ChatSessionMember member = memberMap.get(session.getId());
            Map<String, Object> item = new HashMap<>();
            item.put("sessionId", session.getId());
            item.put("sessionType", session.getSessionType());
            item.put("groupId", session.getGroupId());
            item.put("name", session.getName());
            item.put("avatar", session.getAvatar());
            item.put("lastMessage", session.getLastMessage());
            item.put("lastMessageTime", session.getLastMessageTime());
            item.put("lastMessageSenderId", session.getLastMessageSenderId());
            item.put("unreadCount", member.getUnreadCount());
            item.put("isMuted", member.getIsMuted());
            item.put("isTop", member.getIsTop());
            result.add(item);
        }

        return result;
    }

    @Override
    public Map<String, Object> getSessionDetail(Long sessionId, Long studentId) {
        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session == null) {
            throw new BusinessException("SESSION_NOT_FOUND", "会话不存在");
        }

        ChatSessionMember member = chatSessionMemberMapper.selectOne(
            new LambdaQueryWrapper<ChatSessionMember>()
                .eq(ChatSessionMember::getSessionId, sessionId)
                .eq(ChatSessionMember::getStudentId, studentId)
                .eq(ChatSessionMember::getIsActive, 1)
        );

        if (member == null) {
            throw new BusinessException("NO_PERMISSION", "无权限访问该会话");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("sessionId", session.getId());
        result.put("sessionType", session.getSessionType());
        result.put("groupId", session.getGroupId());
        result.put("name", session.getName());
        result.put("avatar", session.getAvatar());
        result.put("unreadCount", member.getUnreadCount());
        result.put("isMuted", member.getIsMuted());
        result.put("isTop", member.getIsTop());

        if ("PRIVATE".equals(session.getSessionType())) {
            PrivateChatRelation relation = privateChatRelationMapper.selectOne(
                new LambdaQueryWrapper<PrivateChatRelation>()
                    .eq(PrivateChatRelation::getSessionId, sessionId)
            );
            if (relation != null) {
                Long otherUserId = relation.getUser1Id().equals(studentId) ? 
                    relation.getUser2Id() : relation.getUser1Id();
                result.put("otherUserId", otherUserId);
            }
        }

        return result;
    }

    @Override
    public Page<ChatMessage> getSessionMessages(Long sessionId, Long studentId, Integer page, Integer size) {
        ChatSessionMember member = chatSessionMemberMapper.selectOne(
            new LambdaQueryWrapper<ChatSessionMember>()
                .eq(ChatSessionMember::getSessionId, sessionId)
                .eq(ChatSessionMember::getStudentId, studentId)
                .eq(ChatSessionMember::getIsActive, 1)
        );

        if (member == null) {
            throw new BusinessException("NO_PERMISSION", "无权限访问该会话");
        }

        Page<ChatMessage> pageParam = new Page<>(page, size);
        return chatMessageMapper.selectPage(pageParam,
            new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getSessionId, sessionId)
                .orderByDesc(ChatMessage::getSendTime)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatMessage sendMessage(Long sessionId, Long senderId, String messageType, String content,
                                    String mediaUrl, String mediaName, Long mediaSize, Long replyToId) {
        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session == null) {
            throw new BusinessException("SESSION_NOT_FOUND", "会话不存在");
        }

        ChatSessionMember senderMember = chatSessionMemberMapper.selectOne(
            new LambdaQueryWrapper<ChatSessionMember>()
                .eq(ChatSessionMember::getSessionId, sessionId)
                .eq(ChatSessionMember::getStudentId, senderId)
                .eq(ChatSessionMember::getIsActive, 1)
        );

        if (senderMember == null) {
            throw new BusinessException("NO_PERMISSION", "无权限发送消息");
        }

        ChatMessage message = new ChatMessage();
        message.setSessionId(sessionId);
        message.setSenderId(senderId);
        message.setMessageType(messageType != null ? messageType : "TEXT");
        message.setContent(content);
        message.setMediaUrl(mediaUrl);
        message.setMediaName(mediaName);
        message.setMediaSize(mediaSize);
        message.setReplyToId(replyToId);
        message.setIsRecalled(0);
        message.setSendTime(LocalDateTime.now());
        message.setCreateTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());

        chatMessageMapper.insert(message);

        session.setLastMessage(content != null && content.length() > 100 ? 
            content.substring(0, 100) : content);
        session.setLastMessageTime(LocalDateTime.now());
        session.setLastMessageSenderId(senderId);
        session.setUpdateTime(LocalDateTime.now());
        chatSessionMapper.updateById(session);

        List<ChatSessionMember> members = chatSessionMemberMapper.selectList(
            new LambdaQueryWrapper<ChatSessionMember>()
                .eq(ChatSessionMember::getSessionId, sessionId)
                .eq(ChatSessionMember::getIsActive, 1)
        );

        for (ChatSessionMember m : members) {
            if (!m.getStudentId().equals(senderId)) {
                m.setUnreadCount(m.getUnreadCount() + 1);
                m.setUpdateTime(LocalDateTime.now());
                chatSessionMemberMapper.updateById(m);
            }
        }

        webSocketMessageService.sendChatMessage(message, session);

        log.info("发送消息：会话ID={}, 发送者ID={}, 消息类型={}", sessionId, senderId, messageType);
        return message;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatMessage sendGroupMessage(Long groupId, Long senderId, String messageType, String content,
                                          String mediaUrl, String mediaName, Long mediaSize, Long replyToId) {
        ChatSession session = getOrCreateGroupSession(groupId);
        return sendMessage(session.getId(), senderId, messageType, content, 
            mediaUrl, mediaName, mediaSize, replyToId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatMessage sendPrivateMessage(Long otherUserId, Long senderId, String messageType, String content,
                                           String mediaUrl, String mediaName, Long mediaSize, Long replyToId) {
        Map<String, Object> sessionInfo = getOrCreatePrivateSession(senderId, otherUserId);
        Long sessionId = (Long) sessionInfo.get("sessionId");
        return sendMessage(sessionId, senderId, messageType, content, 
            mediaUrl, mediaName, mediaSize, replyToId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markMessagesAsRead(Long sessionId, Long studentId) {
        ChatSessionMember member = chatSessionMemberMapper.selectOne(
            new LambdaQueryWrapper<ChatSessionMember>()
                .eq(ChatSessionMember::getSessionId, sessionId)
                .eq(ChatSessionMember::getStudentId, studentId)
                .eq(ChatSessionMember::getIsActive, 1)
        );

        if (member == null) {
            throw new BusinessException("NO_PERMISSION", "无权限");
        }

        if (member.getUnreadCount() > 0) {
            member.setUnreadCount(0);
            member.setLastReadTime(LocalDateTime.now());
            member.setUpdateTime(LocalDateTime.now());
            chatSessionMemberMapper.updateById(member);
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean recallMessage(Long messageId, Long studentId) {
        ChatMessage message = chatMessageMapper.selectById(messageId);
        if (message == null) {
            throw new BusinessException("MESSAGE_NOT_FOUND", "消息不存在");
        }

        if (!message.getSenderId().equals(studentId)) {
            throw new BusinessException("NO_PERMISSION", "只能撤回自己发送的消息");
        }

        LocalDateTime twoMinutesAgo = LocalDateTime.now().minusMinutes(2);
        if (message.getSendTime().isBefore(twoMinutesAgo)) {
            throw new BusinessException("RECALL_TIME_EXPIRED", "超过撤回时间（2分钟）");
        }

        message.setIsRecalled(1);
        message.setRecallTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());
        chatMessageMapper.updateById(message);

        log.info("撤回消息：消息ID={}, 发送者ID={}", messageId, studentId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleMute(Long sessionId, Long studentId, Boolean isMuted) {
        ChatSessionMember member = chatSessionMemberMapper.selectOne(
            new LambdaQueryWrapper<ChatSessionMember>()
                .eq(ChatSessionMember::getSessionId, sessionId)
                .eq(ChatSessionMember::getStudentId, studentId)
                .eq(ChatSessionMember::getIsActive, 1)
        );

        if (member == null) {
            throw new BusinessException("NO_PERMISSION", "无权限");
        }

        member.setIsMuted(isMuted ? 1 : 0);
        member.setUpdateTime(LocalDateTime.now());
        chatSessionMemberMapper.updateById(member);

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleTop(Long sessionId, Long studentId, Boolean isTop) {
        ChatSessionMember member = chatSessionMemberMapper.selectOne(
            new LambdaQueryWrapper<ChatSessionMember>()
                .eq(ChatSessionMember::getSessionId, sessionId)
                .eq(ChatSessionMember::getStudentId, studentId)
                .eq(ChatSessionMember::getIsActive, 1)
        );

        if (member == null) {
            throw new BusinessException("NO_PERMISSION", "无权限");
        }

        member.setIsTop(isTop ? 1 : 0);
        member.setUpdateTime(LocalDateTime.now());
        chatSessionMemberMapper.updateById(member);

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> getOrCreatePrivateSession(Long user1Id, Long user2Id) {
        Long smallerId = Math.min(user1Id, user2Id);
        Long largerId = Math.max(user1Id, user2Id);

        PrivateChatRelation relation = privateChatRelationMapper.selectOne(
            new LambdaQueryWrapper<PrivateChatRelation>()
                .eq(PrivateChatRelation::getUser1Id, smallerId)
                .eq(PrivateChatRelation::getUser2Id, largerId)
        );

        if (relation != null) {
            ChatSession session = chatSessionMapper.selectById(relation.getSessionId());
            Map<String, Object> result = new HashMap<>();
            result.put("sessionId", session.getId());
            result.put("isNew", false);
            return result;
        }

        Student user2 = studentMapper.selectById(user2Id);
        String sessionName = user2 != null ? user2.getNickname() : "用户" + user2Id;

        ChatSession session = new ChatSession();
        session.setSessionType("PRIVATE");
        session.setGroupId(null);
        session.setName(sessionName);
        session.setAvatar(null);
        session.setLastMessage(null);
        session.setLastMessageTime(null);
        session.setLastMessageSenderId(null);
        session.setCreateTime(LocalDateTime.now());
        session.setUpdateTime(LocalDateTime.now());
        chatSessionMapper.insert(session);

        PrivateChatRelation newRelation = new PrivateChatRelation();
        newRelation.setSessionId(session.getId());
        newRelation.setUser1Id(smallerId);
        newRelation.setUser2Id(largerId);
        newRelation.setCreateTime(LocalDateTime.now());
        privateChatRelationMapper.insert(newRelation);

        ChatSessionMember member1 = new ChatSessionMember();
        member1.setSessionId(session.getId());
        member1.setStudentId(user1Id);
        member1.setUnreadCount(0);
        member1.setLastReadMessageId(null);
        member1.setLastReadTime(null);
        member1.setIsMuted(0);
        member1.setIsTop(0);
        member1.setIsActive(1);
        member1.setJoinTime(LocalDateTime.now());
        member1.setCreateTime(LocalDateTime.now());
        member1.setUpdateTime(LocalDateTime.now());
        chatSessionMemberMapper.insert(member1);

        ChatSessionMember member2 = new ChatSessionMember();
        member2.setSessionId(session.getId());
        member2.setStudentId(user2Id);
        member2.setUnreadCount(0);
        member2.setLastReadMessageId(null);
        member2.setLastReadTime(null);
        member2.setIsMuted(0);
        member2.setIsTop(0);
        member2.setIsActive(1);
        member2.setJoinTime(LocalDateTime.now());
        member2.setCreateTime(LocalDateTime.now());
        member2.setUpdateTime(LocalDateTime.now());
        chatSessionMemberMapper.insert(member2);

        Map<String, Object> result = new HashMap<>();
        result.put("sessionId", session.getId());
        result.put("isNew", true);

        log.info("创建私信会话：用户1={}, 用户2={}, 会话ID={}", user1Id, user2Id, session.getId());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatSession getOrCreateGroupSession(Long groupId) {
        ChatSession session = chatSessionMapper.selectOne(
            new LambdaQueryWrapper<ChatSession>()
                .eq(ChatSession::getSessionType, "GROUP")
                .eq(ChatSession::getGroupId, groupId)
        );

        if (session != null) {
            return session;
        }

        StudyGroup group = studyGroupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException("GROUP_NOT_FOUND", "小组不存在");
        }

        session = new ChatSession();
        session.setSessionType("GROUP");
        session.setGroupId(groupId);
        session.setName(group.getGroupName());
        session.setAvatar(group.getGroupAvatar());
        session.setLastMessage(null);
        session.setLastMessageTime(null);
        session.setLastMessageSenderId(null);
        session.setCreateTime(LocalDateTime.now());
        session.setUpdateTime(LocalDateTime.now());
        chatSessionMapper.insert(session);

        List<StudyGroupMember> groupMembers = studyGroupMemberMapper.selectList(
            new LambdaQueryWrapper<StudyGroupMember>()
                .eq(StudyGroupMember::getGroupId, groupId)
                .eq(StudyGroupMember::getIsActive, 1)
        );

        for (StudyGroupMember gm : groupMembers) {
            ChatSessionMember member = new ChatSessionMember();
            member.setSessionId(session.getId());
            member.setStudentId(gm.getStudentId());
            member.setUnreadCount(0);
            member.setLastReadMessageId(null);
            member.setLastReadTime(null);
            member.setIsMuted(0);
            member.setIsTop(0);
            member.setIsActive(1);
            member.setJoinTime(LocalDateTime.now());
            member.setCreateTime(LocalDateTime.now());
            member.setUpdateTime(LocalDateTime.now());
            chatSessionMemberMapper.insert(member);
        }

        log.info("创建小组聊天会话：小组ID={}, 会话ID={}", groupId, session.getId());
        return session;
    }
}
