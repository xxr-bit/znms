import request from './request'

export function listTalent(params) {
  return request.get('/admin/talent', { params })
}

export function getTalent(seekerId, jobId) {
  return request.get(`/admin/talent/${seekerId}`, {
    params: jobId ? { jobId } : {},
  })
}