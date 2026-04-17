import request from './request';

// 提交评价
export function addReview(data) {
  return request.post('/review', data);
}

// 获取座位的评价列表
export function getReviewsBySeatId(seatId) {
  return request.get(`/review/seat/${seatId}`);
}

// 获取座位的平均评分
export function getSeatReviewStats(seatId) {
  return request.get(`/review/seat/${seatId}/stats`);
}

// 检查预约是否已评价
export function checkReviewed(reservationId) {
  return request.get(`/review/check/${reservationId}`);
}
