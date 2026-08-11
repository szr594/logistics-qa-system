import request from './request'

export function getWaybillList(page = 1, size = 10, status = '') {
  return request.get('/waybill/list', { params: { page, size, status } })
}

export function createWaybill(data) {
  return request.post('/waybill/create', data)
}

export function getWaybillByNo(waybillNo) {
  return request.get(`/waybill/${waybillNo}`)
}

export function updateWaybillStatus(waybillNo, status) {
  return request.put('/waybill/status', null, { params: { waybillNo, status } })
}

export function trackWaybill(waybillNo) {
  return request.get(`/waybill/track/${waybillNo}`)
}
