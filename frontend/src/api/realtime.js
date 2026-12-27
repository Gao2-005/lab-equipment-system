import request from './request'

export function getRealtimeOverview() {
  return request.get('/realtime/overview')
}

export function getRealtimeTrend() {
  return request.get('/realtime/trend')
}

export function getDeviceHot() {
  return request.get('/realtime/device-hot')
}

export function getFlow() {
  return request.get('/realtime/flow')
}

export function seedData(params) {
  return request.post('/simulator/seed', null, { params })
}

export function startSimulator(qps) {
  return request.post('/simulator/start', null, { params: { qps } })
}

export function stopSimulator() {
  return request.post('/simulator/stop')
}

