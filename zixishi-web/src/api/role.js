import request from '@/api/request';

export function listRoles(params) {
  return request({
    url: '/roles',
    method: 'get',
    params,
  });
}

export function getRoleDetail(id) {
  return request({
    url: `/roles/${id}`,
    method: 'get',
  });
}

export function createRole(data) {
  return request({
    url: '/roles',
    method: 'post',
    data,
  });
}

export function updateRole(id, data) {
  return request({
    url: `/roles/${id}`,
    method: 'put',
    data,
  });
}

export function deleteRole(id) {
  return request({
    url: `/roles/${id}`,
    method: 'delete',
  });
}

export function toggleRoleStatus(id) {
  return request({
    url: `/roles/${id}/toggle-status`,
    method: 'put',
  });
}

export function getPermissionTree() {
  return request({
    url: '/roles/permissions/tree',
    method: 'get',
  });
}

export function getRolePermissions(roleId) {
  return request({
    url: `/roles/${roleId}/permissions`,
    method: 'get',
  });
}

export function assignPermissions(roleId, permissionIds) {
  return request({
    url: `/roles/${roleId}/permissions`,
    method: 'put',
    data: permissionIds,
  });
}
