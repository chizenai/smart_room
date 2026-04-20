import request from './request';

export function getTimePreference(studentId) {
  return request.get(`/study-analytics/time-preference/${studentId}`);
}

export function getTopHours(studentId) {
  return request.get(`/study-analytics/top-hours/${studentId}`);
}

export function getPeriodPreference(studentId) {
  return request.get(`/study-analytics/period-preference/${studentId}`);
}

export function getEfficiencyAnalysis(studentId) {
  return request.get(`/study-analytics/efficiency/${studentId}`);
}

export function getDailyEfficiency(studentId, startDate, endDate) {
  return request.get(`/study-analytics/efficiency/daily/${studentId}`, {
    params: { startDate, endDate }
  });
}

export function getEfficiencySummary(studentId, startDate, endDate) {
  return request.get(`/study-analytics/efficiency/summary/${studentId}`, {
    params: { startDate, endDate }
  });
}

export function getEfficiencyByHour(studentId, startDate, endDate) {
  return request.get(`/study-analytics/efficiency/by-hour/${studentId}`, {
    params: { startDate, endDate }
  });
}

export function getEfficiencyByDayOfWeek(studentId, startDate, endDate) {
  return request.get(`/study-analytics/efficiency/by-day-of-week/${studentId}`, {
    params: { startDate, endDate }
  });
}

export function getReportList(studentId, limit) {
  return request.get(`/study-analytics/report/list/${studentId}`, {
    params: { limit }
  });
}

export function getLatestReport(studentId, reportType) {
  return request.get(`/study-analytics/report/latest/${studentId}`, {
    params: { reportType }
  });
}

export function getReportDetails(id) {
  return request.get(`/study-analytics/report/${id}`);
}

export function generateReport(studentId, reportType, startDate, endDate) {
  return request.post(`/study-analytics/report/generate/${studentId}`, null, {
    params: { reportType, startDate, endDate }
  });
}

export function markReportAsRead(id) {
  return request.put(`/study-analytics/report/mark-read/${id}`);
}

export function getUnreadReportCount(studentId) {
  return request.get(`/study-analytics/unread-count/${studentId}`);
}

export function getComprehensiveAnalytics(studentId) {
  return request.get(`/study-analytics/comprehensive/${studentId}`);
}
