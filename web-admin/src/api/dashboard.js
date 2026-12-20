import request from './request'

export function getAdminDashboard() {
  return request.get('/admin/dashboard')
}