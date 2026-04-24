import request from './request';

export function getAchievementList(studentId) {
  return request.get('/points/achievements', { params: { studentId } });
}

export function getUnlockedAchievements(studentId) {
  return request.get('/points/achievements/unlocked', { params: { studentId } });
}

export function getLockedAchievements(studentId) {
  return request.get('/points/achievements/locked', { params: { studentId } });
}

export function getAchievementCategories(studentId) {
  return request.get('/points/achievements/categories', { params: { studentId } });
}

export function getAchievementProgress(achievementId, studentId) {
  return request.get(`/points/achievements/${achievementId}/progress`, {
    params: { studentId }
  });
}

export function claimAchievementReward(achievementId, studentId) {
  return request.post('/points/achievements/claim', null, {
    params: { achievementId, studentId }
  });
}

export function getAchievementStatistics(studentId) {
  return request.get('/points/achievements/statistics', { params: { studentId } });
}
