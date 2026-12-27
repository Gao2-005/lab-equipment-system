import request from './request'

export function listDevices(params) {
  return request.get('/devices', { params })
}

export function getLabs() {
  return request.get('/labs')
}

export function getCategories() {
  return request.get('/device-categories')
}

export function getDeviceOverview() {
  return request.get('/stats/device-overview')
}

export function createDevice(data) {
  return request.post('/devices', data)
}

export function updateDevice(id, data) {
  return request.put(`/devices/${id}`, data)
}

export function deleteDevice(id) {
  return request.delete(`/devices/${id}`)
}



