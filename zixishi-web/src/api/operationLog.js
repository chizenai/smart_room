import request from '@/api/request';

export function listOperationLogs(params) {
  return request({
    url: '/operation-logs',
    method: 'get',
    params,
  });
}

export function getOperationLogDetail(id) {
  return request({
    url: `/operation-logs/${id}`,
    method: 'get',
  });
}
