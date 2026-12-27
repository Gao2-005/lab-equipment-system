import request from './request'

export function getOverview() {
  return request.get('/stats/overview')
}

export function getDeviceUsage() {
  return request.get('/stats/device-usage')
}

export function getReservationTrend() {
  return request.get('/stats/reservation-trend')
}

export function getRepairSummary() {
  return request.get('/stats/repair-summary')
}

