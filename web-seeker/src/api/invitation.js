import request from './request'

export function listInvitations(params) {
  return request.get('/invitations', { params })
}

export function acceptInvitation(id) {
  return request.put(`/invitations/${id}/accept`)
}

export function rejectInvitation(id, reason) {
  return request.put(`/invitations/${id}/reject`, { reason })
}