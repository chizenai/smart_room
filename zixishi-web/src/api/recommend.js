import request from './request';

// 获取推荐座位
export function getRecommendSeats(params) {
  return request.get('/recommend/seats', { params });
}

// 获取用户偏好
export function getUserPreference(studentId) {
  return request.get(`/recommend/preference/${studentId}`);
}

// 保存用户偏好
export function saveUserPreference(data) {
  return request.post('/recommend/preference', data);
}

// 分析用户行为，更新偏好
export function analyzeUserBehavior(studentId) {
  return request.post(`/recommend/analyze/${studentId}`);
}