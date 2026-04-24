import request from './request';

export function getMySessions(studentId) {
  return request.get('/chat/sessions', { params: { studentId } });
}

export function getSessionDetail(sessionId, studentId) {
  return request.get(`/chat/sessions/${sessionId}`, { params: { studentId } });
}

export function getSessionMessages(sessionId, studentId, page = 1, size = 20) {
  return request.get(`/chat/sessions/${sessionId}/messages`, {
    params: { studentId, page, size }
  });
}

export function sendMessage(sessionId, senderId, messageType, content, mediaUrl, mediaName, mediaSize, replyToId) {
  return request.post(`/chat/sessions/${sessionId}/messages`, null, {
    params: {
      senderId,
      messageType,
      content,
      mediaUrl,
      mediaName,
      mediaSize,
      replyToId
    }
  });
}

export function sendGroupMessage(groupId, senderId, messageType, content, mediaUrl, mediaName, mediaSize, replyToId) {
  return request.post(`/chat/group/${groupId}/messages`, null, {
    params: {
      senderId,
      messageType,
      content,
      mediaUrl,
      mediaName,
      mediaSize,
      replyToId
    }
  });
}

export function sendPrivateMessage(otherUserId, senderId, messageType, content, mediaUrl, mediaName, mediaSize, replyToId) {
  return request.post(`/chat/private/${otherUserId}/messages`, null, {
    params: {
      senderId,
      messageType,
      content,
      mediaUrl,
      mediaName,
      mediaSize,
      replyToId
    }
  });
}

export function markMessagesAsRead(sessionId, studentId) {
  return request.put(`/chat/sessions/${sessionId}/read`, null, {
    params: { studentId }
  });
}

export function recallMessage(messageId, studentId) {
  return request.put(`/chat/messages/${messageId}/recall`, null, {
    params: { studentId }
  });
}

export function toggleMute(sessionId, studentId, isMuted) {
  return request.put(`/chat/sessions/${sessionId}/mute`, null, {
    params: { studentId, isMuted }
  });
}

export function toggleTop(sessionId, studentId, isTop) {
  return request.put(`/chat/sessions/${sessionId}/top`, null, {
    params: { studentId, isTop }
  });
}

export function getOrCreatePrivateSession(user1Id, user2Id) {
  return request.post('/chat/private/session', null, {
    params: { user1Id, user2Id }
  });
}

export function getOrCreateGroupSession(groupId) {
  return request.post('/chat/group/session', null, {
    params: { groupId }
  });
}
