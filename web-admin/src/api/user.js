import request from './request'

export function listAdminUsers(params) {
  return request.get('/admin/users', { params })
}

export function updateUserStatus(id, payload) {
  return request.put(`/admin/users/${id}/status`, payload)
}

export function updateUserRole(id, payload) {
  return request.put(`/admin/users/${id}/role`, payload)
}

export function resetUserPassword(id) {
  return request.post(`/admin/users/${id}/reset-password`)
}