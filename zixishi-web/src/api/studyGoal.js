import request from './request';

export function getGoalList(studentId) {
  return request.get(`/study-goal/list/${studentId}`);
}

export function getGoalDetails(studentId) {
  return request.get(`/study-goal/details/${studentId}`);
}

export function getGoalById(id) {
  return request.get(`/study-goal/${id}`);
}

export function getGoalProgress(id) {
  return request.get(`/study-goal/progress/${id}`);
}

export function createGoal(data) {
  return request.post('/study-goal', data);
}

export function updateGoal(id, data) {
  return request.put(`/study-goal/${id}`, data);
}

export function deleteGoal(id) {
  return request.delete(`/study-goal/${id}`);
}

export function updateGoalProgress(studentId) {
  return request.post(`/study-goal/update-progress/${studentId}`);
}
