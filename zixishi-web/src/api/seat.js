import request from './request';

// 根据自习室ID获取座位列表
export function getSeatListByRoomId(roomId) {
  return request.get(`/seat/list/${roomId}`);
}

// 分页获取座位列表
export function getSeatPage(params) {
  return request.get('/seat/page', { params });
}

// 根据ID获取座位详情
export function getSeatById(id) {
  return request.get(`/seat/${id}`);
}

// 根据条件筛选座位
export function filterSeat(params) {
  return request.get('/seat/filter', { params });
}

// 新增座位
export function addSeat(data) {
  return request.post('/seat', data);
}

// 更新座位
export function updateSeat(data) {
  return request.put('/seat', data);
}

// 删除座位
export function deleteSeat(id) {
  return request.delete(`/seat/${id}`);
}

// 批量删除座位
export function batchDeleteSeat(ids) {
  return request.delete('/seat/batch', { data: ids });
}

// 批量新增座位
export function batchAddSeat(data) {
  return request.post('/seat/batch', data);
}