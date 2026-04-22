import request from './request';

// 发布学习动态
export function createPost(data, studentId) {
  return request.post('/study-post', data, { params: { studentId } });
}

// 发布打卡动态
export function createCheckinPost(studentId, studyMinutes, studyContent = '', seatId, roomId) {
  const params = { studentId, studyMinutes };
  if (studyContent) params.studyContent = studyContent;
  if (seatId) params.seatId = seatId;
  if (roomId) params.roomId = roomId;
  return request.post('/study-post/checkin', null, { params });
}

// 获取关注用户的动态
export function getFollowingPosts(studentId, page = 1, size = 10) {
  return request.get('/study-post/following', { params: { studentId, page, size } });
}

// 获取公开动态
export function getPublicPosts(page = 1, size = 10) {
  return request.get('/study-post/public', { params: { page, size } });
}

// 获取我的动态
export function getMyPosts(studentId, page = 1, size = 10) {
  return request.get(`/study-post/my/${studentId}`, { params: { page, size } });
}

// 获取用户的动态
export function getUserPosts(userId, viewerId, page = 1, size = 10) {
  return request.get(`/study-post/user/${userId}`, { params: { viewerId, page, size } });
}

// 获取动态详情
export function getPostDetail(postId, viewerId) {
  return request.get(`/study-post/${postId}`, { params: { viewerId } });
}

// 更新动态
export function updatePost(postId, data, operatorId) {
  return request.put(`/study-post/${postId}`, data, { params: { operatorId } });
}

// 删除动态
export function deletePost(postId, operatorId) {
  return request.delete(`/study-post/${postId}`, { params: { operatorId } });
}

// 切换点赞状态
export function toggleLike(postId, studentId) {
  return request.post('/study-post/toggle-like', null, { params: { postId, studentId } });
}

// 获取动态及评论
export function getPostWithComments(postId, viewerId, commentPage = 1, commentSize = 10) {
  return request.get(`/study-post/with-comments/${postId}`, { 
    params: { viewerId, commentPage, commentSize } 
  });
}

// 分享动态
export function sharePost(originalPostId, sharerId, shareContent = '') {
  const params = { originalPostId, sharerId };
  if (shareContent) params.shareContent = shareContent;
  return request.post('/study-post/share', null, { params });
}

// 获取动态统计
export function getPostStatistics(studentId) {
  return request.get(`/study-post/statistics/${studentId}`);
}
