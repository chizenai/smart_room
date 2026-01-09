import request from './request';

// 收藏座位
export function addFavorite(data) {
  return request.post('/favorite', data);
}

// 取消收藏
export function removeFavorite(studentId, seatId) {
  return request.delete(`/favorite/${studentId}/${seatId}`);
}

// 获取学生的收藏列表
export function getFavoritesByStudentId(studentId) {
  return request.get(`/favorite/student/${studentId}`);
}

// 检查是否已收藏
export function checkFavorite(studentId, seatId) {
  return request.get(`/favorite/check/${studentId}/${seatId}`);
}
