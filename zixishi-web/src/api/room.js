import request from './request';

// 获取所有自习室列表
export function getRoomList() {
  return request.get('/room/list');
}

// 分页获取自习室列表
export function getRoomPage(params) {
  return request.get('/room/page', { params });
}

// 根据ID获取自习室详情
export function getRoomById(id) {
  return request.get(`/room/${id}`);
}

// 根据条件搜索自习室
export function searchRoom(params) {
  return request.get('/room/search', { params });
}

// 新增自习室
export function addRoom(data) {
  return request.post('/room', data);
}

// 更新自习室
export function updateRoom(data) {
  return request.put('/room', data);
}

// 删除自习室
export function deleteRoom(id) {
  return request.delete(`/room/${id}`);
}