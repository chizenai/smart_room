import request from './request';

// 创建学习小组
export function createGroup(data, creatorId) {
  return request.post('/study-group', data, { params: { creatorId } });
}

// 获取小组详情
export function getGroupDetail(groupId) {
  return request.get(`/study-group/${groupId}`);
}

// 搜索小组
export function searchGroups(keyword, page = 1, size = 10) {
  const params = { page, size };
  if (keyword) params.keyword = keyword;
  return request.get('/study-group/search', { params });
}

// 获取我的小组
export function getMyGroups(studentId) {
  return request.get(`/study-group/my/${studentId}`);
}

// 更新小组信息
export function updateGroup(groupId, data, operatorId) {
  return request.put(`/study-group/${groupId}`, data, { params: { operatorId } });
}

// 解散小组
export function disbandGroup(groupId, operatorId) {
  return request.delete(`/study-group/${groupId}`, { params: { operatorId } });
}

// 获取小组排名
export function getGroupRanking(groupId, type = 'study_time', page = 1, size = 10) {
  const params = { type, page, size };
  return request.get(`/study-group/ranking/${groupId}`, { params });
}

// 获取小组统计
export function getGroupStatistics(groupId) {
  return request.get(`/study-group/statistics/${groupId}`);
}

// 加入小组
export function joinGroup(groupId, studentId, message = '') {
  return request.post('/study-group/join', null, { params: { groupId, studentId, message } });
}

// 退出小组
export function leaveGroup(groupId, studentId) {
  return request.post('/study-group/leave', null, { params: { groupId, studentId } });
}
