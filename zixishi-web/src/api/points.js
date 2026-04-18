import request from './request';

export function getPointsSummary() {
  return request({
    url: '/points/summary',
    method: 'get',
  });
}

export function getPointsTransactions(pageNum, pageSize) {
  return request({
    url: '/points/transactions',
    method: 'get',
    params: {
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

export function doExchange(exchangeType) {
  return request({
    url: '/points-exchange/exchange',
    method: 'post',
    params: {
      exchangeType,
    },
  });
}

export function getExchangeRecords(pageNum, pageSize) {
  return request({
    url: '/points-exchange/records',
    method: 'get',
    params: {
      pageNum,
      pageSize,
    },
  });
}
