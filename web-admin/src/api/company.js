import request from './request'

export function getAdminCompany() {
  return request.get('/admin/company')
}

export function updateAdminCompany(payload) {
  return request.put('/admin/company', payload)
}