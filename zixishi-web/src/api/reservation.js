import request from './request';

// 创建预约
export function createReservation(data) {
  return request.post('/reservation', data);
}

// 取消预约
export function cancelReservation(id) {
  return request.put(`/reservation/cancel/${id}`);
}

// 学生签到（新的接口，支持时间检查和身份验证）
export function checkIn(id, studentId) {
  return request.post(`/reservation/${id}/check-in?studentId=${studentId}`);
}

// 学生签到（旧的简单接口，保持兼容性）
export function checkin(id) {
  return request.put(`/reservation/checkin/${id}`);
}

// 学生签退
export function checkout(id) {
  return request.put(`/reservation/checkout/${id}`);
}

// 根据学生ID查询预约记录
export function getReservationByStudentId(studentId) {
  return request.get(`/reservation/student/${studentId}`);
}

// 根据学生ID分页查询预约记录
export function getReservationPageByStudentId(studentId, params) {
  return request.get(`/reservation/student/page/${studentId}`, { params });
}

// 根据座位ID和日期查询预约情况
export function getReservationBySeatIdAndDate(seatId, date) {
  return request.get(`/reservation/seat/${seatId}/${date}`);
}

// 查询学生当前有效的预约
export function getCurrentReservation(studentId) {
  return request.get(`/reservation/current/${studentId}`);
}