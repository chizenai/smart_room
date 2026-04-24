import request from './request';

export function getTaskList(studentId, taskType) {
  const params = { studentId };
  if (taskType) params.taskType = taskType;
  return request.get('/points/tasks', { params });
}

export function getDailyTasks(studentId) {
  return request.get('/points/tasks/daily', { params: { studentId } });
}

export function getAchievementTasks(studentId) {
  return request.get('/points/tasks/achievement', { params: { studentId } });
}

export function claimTaskReward(taskId, studentId) {
  return request.post('/points/tasks/claim', null, {
    params: { taskId, studentId }
  });
}

export function getTaskProgress(taskId, studentId) {
  return request.get(`/points/tasks/${taskId}/progress`, {
    params: { studentId }
  });
}

export function getTaskStatistics(studentId) {
  return request.get('/points/tasks/statistics', { params: { studentId } });
}
