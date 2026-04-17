import request from './request';

// 添加违约记录
export function addViolation(data) {
  return request.post('/violation', data);
}

// 获取学生的违约记录
export function getViolationsByStudentId(studentId) {
  return request.get(`/violation/student/${studentId}`);
}

// 分页获取所有违约记录
export function getViolationPage(params) {
  return request.get('/violation/page', { params });
}

// 获取学生违约次数
export function getViolationCount(studentId) {
  return request.get(`/violation/count/${studentId}`);
}
