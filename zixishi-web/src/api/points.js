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

// 获取学生兑换概览
export function getStudentExchangeSummary(studentId) {
  return request({
    url: '/points-exchange-config/student/' + studentId + '/summary',
    method: 'get',
  });
}

// 获取学生可用兑换项
export function getStudentAvailableExchanges(studentId) {
  return request({
    url: '/points-exchange-config/student/' + studentId + '/available',
    method: 'get',
  });
}

// 使用延长预约时长
export function useExtendReservation(studentId, reservationId) {
  return request({
    url: '/points-exchange-config/student/' + studentId + '/use-extend',
    method: 'post',
    params: {
      reservationId,
    },
  });
}

// 更新专属座位图标
export function updateSpecialSeatIcon(studentId, iconUrl) {
  return request({
    url: '/points-exchange-config/student/' + studentId + '/update-icon',
    method: 'post',
    params: {
      iconUrl,
    },
  });
}

// 使用免除违约记录
export function useRemoveViolation(studentId, violationRecordId) {
  return request({
    url: '/points-exchange-config/student/' + studentId + '/use-remove-violation',
    method: 'post',
    params: {
      violationRecordId,
    },
  });
}

// 获取所有兑换配置（管理员）
export function getAllExchangeConfigs() {
  return request({
    url: '/points-exchange-config/list',
    method: 'get',
  });
}

// 获取启用的兑换配置
export function getEnabledExchangeConfigs() {
  return request({
    url: '/points-exchange-config/enabled',
    method: 'get',
  });
}

// 切换兑换配置启用状态
export function toggleExchangeConfig(id, enabled) {
  return request({
    url: '/points-exchange-config/toggle/' + id,
    method: 'post',
    params: {
      enabled,
    },
  });
}

// 更新兑换配置
export function updateExchangeConfig(config) {
  return request({
    url: '/points-exchange-config/update',
    method: 'put',
    data: config,
  });
}

// 分页获取所有兑换记录（管理员）
export function getAllExchangeRecords(pageNum, pageSize, exchangeType, status) {
  return request({
    url: '/points-exchange-config/records/page',
    method: 'get',
    params: {
      pageNum,
      pageSize,
      exchangeType,
      status,
    },
  });
}
