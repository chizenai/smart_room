import request from './request';

export function getCheckinStatus(studentId) {
  return request.get('/checkin/status', {
    params: { studentId }
  });
}

export function doCheckin(studentId) {
  return request.post('/checkin', null, {
    params: { studentId }
  });
}

export function hasCheckedToday(studentId) {
  return request.get('/checkin/has-checked', {
    params: { studentId }
  });
}
