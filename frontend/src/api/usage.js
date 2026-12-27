import request from './request'

export function pendingUsages() {
  return request.get('/usages/pending')
}

export function registerUsage(data) {
  return request.post('/usages', data)
}

export function batchNoshow(ids) {
  return request.post('/usages/batch-noshow', ids)
}

export function listUsages(params) {
  return request.get('/usages', { params })
}

