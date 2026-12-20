import request from './request'

export function listJobs(params) {
  return request.get('/jobs', { params })
}

export function getJob(id) {
  return request.get(`/jobs/${id}`)
}