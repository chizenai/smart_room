import request from './request';

// 根据自习室ID获取座位列表（支持按时间段过滤）
export function getSeatListByRoomId(roomId, date, startTime, endTime) {
  const params = {};
  if (date) params.date = date;
  if (startTime) params.startTime = startTime;
  if (endTime) params.endTime = endTime;
  return request.get(`/seat/list/${roomId}`, { params });
}

// 分页获取座位列表
export function getSeatPage(params) {
  return request.get('/seat/page', { params });
}

// 根据ID获取座位详情
export function getSeatById(id) {
  return request.get(`/seat/${id}`);
}

// 新增座位
export function addSeat(data) {
  return request.post('/seat', data);
}

// 批量新增座位
export function batchAddSeat(data) {
  return request.post('/seat/batch', data);
}

// 更新座位信息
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

// 更新座位状态
export function updateSeatStatus(id, status) {
  return request.put('/seat/status', null, { params: { id, status } });
}

// 根据条件筛选座位
export function filterSeat(params) {
  return request.get('/seat/filter', { params });
}
