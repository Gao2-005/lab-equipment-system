import request from './request'

export function createRepair(data) {
  return request.post('/repairs', data)
}

export function myRepairs(params) {
  return request.get('/repairs/my', { params })
}

export function allRepairs(params) {
  return request.get('/repairs', { params })
}

export function repairDetail(id) {
  return request.get(`/repairs/${id}`)
}

export function acceptRepair(id, remark) {
  return request.put(`/repairs/${id}/accept`, null, { params: { remark } })
}

export function finishRepair(id, remark) {
  return request.put(`/repairs/${id}/finish`, null, { params: { remark } })
}

export function rejectRepair(id, remark) {
  return request.put(`/repairs/${id}/reject`, null, { params: { remark } })
}

