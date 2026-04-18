import request from './request';

export function getPointsSummary(studentId) {
  return request({
    url: '/points/summary',
    method: 'get',
    params: { studentId }
  });
}

export function getPointsTransactions(studentId, pageNum, pageSize) {
  return request({
    url: '/points/transactions',
    method: 'get',
    params: {
      studentId,
      pageNum,
      pageSize,
    },
  });
}

export function getPointsRanking(limit) {
  return request({
    url: '/points/ranking',
    method: 'get',
    params: {
      limit,
    },
  });
}

export function getExchangeList() {
  return request({
    url: '/points-exchange/list',
    method: 'get',
  });
}

export function doExchange(studentId, exchangeType) {
  return request({
    url: '/points-exchange/exchange',
    method: 'post',
    params: {
      studentId,
      exchangeType,
    },
  });
}

export function getExchangeRecords(studentId, pageNum, pageSize) {
  return request({
    url: '/points-exchange/records',
    method: 'get',
    params: {
      studentId,
      pageNum,
      pageSize,
    },
  });
}
