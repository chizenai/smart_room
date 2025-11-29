import request from './request';

export function studentLogin(data) {
  return request.post('/auth/student/login', data);
}

export function adminLogin(data) {
  return request.post('/auth/admin/login', data);
}
