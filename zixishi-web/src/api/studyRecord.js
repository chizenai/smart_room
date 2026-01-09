import request from './request';

// 获取学习统计
export function getStudyStats(studentId, params) {
  return request.get(`/study-record/stats/${studentId}`, { params });
}

// 获取每日学习记录
export function getDailyRecords(studentId, startDate, endDate) {
  return request.get(`/study-record/daily/${studentId}`, { params: { startDate, endDate } });
}

// 获取学习排行榜
export function getStudyRanking(startDate, endDate, limit = 10) {
  return request.get('/study-record/ranking', { params: { startDate, endDate, limit } });
}
