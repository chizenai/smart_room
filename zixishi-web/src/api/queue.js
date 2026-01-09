import request from './request';

// 加入排队
export function joinQueue(data) {
  return request.post('/queue', data);
}

// 取消排队
export function cancelQueue(id) {
  return request.delete(`/queue/${id}`);
}

// 获取学生的排队列表
export function getQueuesByStudentId(studentId) {
  return request.get(`/queue/student/${studentId}`);
}

// 获取座位的排队列表
export function getQueuesBySeatId(seatId, date) {
  return request.get(`/queue/seat/${seatId}/${date}`);
}
