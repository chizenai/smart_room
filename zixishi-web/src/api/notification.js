import request from './request';

// 发送通知
export function sendNotification(data) {
  return request.post('/notification', data);
}

// 批量发送通知
export function batchSendNotification(data) {
  return request.post('/notification/batch', data);
}

// 获取学生的消息列表
export function getNotificationsByStudentId(studentId) {
  return request.get(`/notification/student/${studentId}`);
}

// 分页获取学生的消息列表
export function getNotificationPageByStudentId(studentId, params) {
  return request.get(`/notification/student/page/${studentId}`, { params });
}

// 获取学生未读消息数量
export function getUnreadCount(studentId) {
  return request.get(`/notification/unread/count/${studentId}`);
}

// 标记消息为已读
export function markAsRead(id) {
  return request.put(`/notification/read/${id}`);
}

// 标记所有消息为已读
export function markAllAsRead(studentId) {
  return request.put(`/notification/read/all/${studentId}`);
}

// 删除消息
export function deleteNotification(id) {
  return request.delete(`/notification/${id}`);
}
