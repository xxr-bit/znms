import request from './request'

export function listAdminCompanies(params) {
  return request.get('/admin/companies', { params })
}

export function auditCompany(id, payload) {
  return request.put(`/admin/companies/${id}/audit`, payload)
}