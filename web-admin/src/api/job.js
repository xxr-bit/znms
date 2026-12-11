import request from './request'

export function listAdminJobs(params) {
  return request.get('/admin/jobs', { params })
}

export function getAdminJob(id) {
  return request.get(`/admin/jobs/${id}`)
}

export function createAdminJob(payload) {
  return request.post('/admin/jobs', payload)
}

export function updateAdminJob(id, payload) {
  return request.put(`/admin/jobs/${id}`, payload)
}

export function updateJobStatus(id, status) {
  return request.put(`/admin/jobs/${id}/status`, { status })
}

export function deleteAdminJob(id) {
  return request.delete(`/admin/jobs/${id}`)
}

export function listJobApplications(id, params) {
  return request.get(`/admin/jobs/${id}/applications`, { params })
}