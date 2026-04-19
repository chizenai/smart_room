import request from '@/api/request';

export function getCurrentAdminInfo() {
  return request({
    url: '/admins/current',
    method: 'get',
  });
}

export function listAdmins(params) {
  return request({
    url: '/admins',
    method: 'get',
    params,
  });
}

export function getAdminDetail(id) {
  return request({
    url: `/admins/${id}`,
    method: 'get',
  });
}

export function createAdmin(data) {
  return request({
    url: '/admins',
    method: 'post',
    data,
  });
}

export function updateAdmin(id, data) {
  return request({
    url: `/admins/${id}`,
    method: 'put',
    data,
  });
}

export function resetPassword(id, newPassword) {
  return request({
    url: `/admins/${id}/reset-password`,
    method: 'put',
    data: { newPassword },
  });
}

export function toggleAdminStatus(id) {
  return request({
    url: `/admins/${id}/toggle-status`,
    method: 'put',
  });
}

export function deleteAdmin(id) {
  return request({
    url: `/admins/${id}`,
    method: 'delete',
  });
}
