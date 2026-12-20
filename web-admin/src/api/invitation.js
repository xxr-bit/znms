import request from './request'

export function listAdminInvitations(params) {
  return request.get('/admin/invitations', { params })
}

export function cancelInvitation(id) {
  return request.put(`/admin/invitations/${id}/cancel`)
}

export function createInvitation(payload) {
  return request.post('/admin/invitations', payload)
}