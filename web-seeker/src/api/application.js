import request from './request'

export function createApplication(payload) {
  return request.post('/applications', payload)
}

export function listApplications(params) {
  return request.get('/applications', { params })
}

export function withdrawApplication(id) {
  return request.put(`/applications/${id}/withdraw`)
}