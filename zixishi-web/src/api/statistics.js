import request from './request';

// 获取今日统计概览
export function getOverview() {
  return request.get('/statistics/overview');
}

// 获取每日预约趋势
export function getDailyTrend(days = 7) {
  return request.get('/statistics/daily-trend', { params: { days } });
}

// 获取时段分布
export function getHourlyDistribution(date) {
  return request.get('/statistics/hourly-distribution', { params: { date } });
}

// 获取自习室使用率排行
export function getRoomUsage(date) {
  return request.get('/statistics/room-usage', { params: { date } });
}

// 人流预测
export function predictTraffic(roomId, date) {
  return request.get(`/statistics/predict/${roomId}`, { params: { date } });
}

// 获取今日预约详细列表
export function getTodayReservations() {
  return request.get('/statistics/today-reservations');
}

// 获取今日签到详细列表
export function getTodayCheckins() {
  return request.get('/statistics/today-checkins');
}

// 获取当前使用中座位详细列表
export function getInUseSeats() {
  return request.get('/statistics/in-use-seats');
}

// 获取热力图数据
export function getHeatmapData(date, roomId) {
  return request.get('/statistics/heatmap', { params: { date, roomId } });
}
