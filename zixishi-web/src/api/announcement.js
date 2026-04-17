import request from './request';

// 发布公告
export function createAnnouncement(data) {
  return request.post('/announcement', data);
}

// 获取有效公告列表
export function getActiveAnnouncements() {
  return request.get('/announcement/active');
}

// 分页获取所有公告
export function getAnnouncementPage(params) {
  return request.get('/announcement/page', { params });
}

// 更新公告
export function updateAnnouncement(data) {
  return request.put('/announcement', data);
}

// 删除公告
export function deleteAnnouncement(id) {
  return request.delete(`/announcement/${id}`);
}

// 批量通知自习室的所有预约学生
export function notifyRoomStudents(roomId, data) {
  return request.post(`/announcement/notify-room/${roomId}`, data);
}
