import request from './request'

export function createReservation(data) {
  return request.post('/reservations', data)
}

export function myReservations(params) {
  return request.get('/reservations/my', { params })
}

export function pendingReservations(params) {
  return request.get('/reservations/pending', { params })
}

export function allReservations(params) {
  return request.get('/reservations', { params })
}

export function approveReservation(id, remark) {
  return request.put(`/reservations/${id}/approve`, { remark })
}

export function rejectReservation(id, remark) {
  return request.put(`/reservations/${id}/reject`, { remark })
}

export function cancelReservation(id, reason) {
  return request.put(`/reservations/${id}/cancel`, null, { params: { reason } })
}

