import request from './request';

export function getLotteryList() {
  return request.get('/points/lottery');
}

export function getLotteryDetail(lotteryId) {
  return request.get(`/points/lottery/${lotteryId}`);
}

export function drawLottery(lotteryId, studentId) {
  return request.post(`/points/lottery/${lotteryId}/draw`, null, {
    params: { studentId }
  });
}

export function getLotteryRecords(studentId, lotteryId, page = 1, size = 20) {
  const params = { studentId, page, size };
  if (lotteryId) params.lotteryId = lotteryId;
  return request.get('/points/lottery/records', { params });
}

export function getDailyDrawCount(studentId, lotteryId) {
  return request.get('/points/lottery/daily-count', {
    params: { studentId, lotteryId }
  });
}

export function getLotteryPrizes(lotteryId) {
  return request.get(`/points/lottery/${lotteryId}/prizes`);
}
