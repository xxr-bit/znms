import request from './request'

export function getReport(id) {
  return request.get(`/reports/${id}`)
}

export function retryReport(id) {
  return request.post(`/reports/${id}/retry`)
}

export function listVisibleCompanies() {
  return request.get('/companies/visible')
}

export function listGrants(id) {
  return request.get(`/reports/${id}/grants`)
}

export function grantReport(id, companyIds) {
  return request.post(`/reports/${id}/grants`, { companyIds })
}

export function revokeGrant(id, companyId) {
  return request.delete(`/reports/${id}/grants/${companyId}`)
}