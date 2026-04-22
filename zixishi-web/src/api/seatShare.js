import request from './request';

// 创建座位分享
export function createShare(data, sharerId) {
  return request.post('/seat-share', data, { params: { sharerId } });
}

// 创建临时分享
export function createTemporaryShare(reservationId, sharerId, note = '') {
  const params = { reservationId, sharerId };
  if (note) params.note = note;
  return request.post('/seat-share/temporary', null, { params });
}

// 创建座位转让
export function createTransfer(reservationId, sharerId, note = '') {
  const params = { reservationId, sharerId };
  if (note) params.note = note;
  return request.post('/seat-share/transfer', null, { params });
}

// 获取可用的座位分享
export function getAvailableShares(roomId, page = 1, size = 10) {
  const params = { page, size };
  if (roomId) params.roomId = roomId;
  return request.get('/seat-share/available', { params });
}

// 获取我的分享
export function getMyShares(studentId, page = 1, size = 10) {
  return request.get(`/seat-share/my-shares/${studentId}`, { params: { page, size } });
}

// 获取我的认领
export function getMyClaims(studentId, page = 1, size = 10) {
  return request.get(`/seat-share/my-claims/${studentId}`, { params: { page, size } });
}

// 认领座位分享
export function claimShare(shareId, studentId) {
  return request.post('/seat-share/claim', null, { params: { shareId, studentId } });
}

// 取消分享
export function cancelShare(shareId, sharerId) {
  return request.post('/seat-share/cancel', null, { params: { shareId, sharerId } });
}

// 获取分享统计
export function getShareStatistics(studentId) {
  return request.get(`/seat-share/statistics/${studentId}`);
}
