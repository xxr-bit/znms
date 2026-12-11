import request from './request'

export function listAuditLogs(params) {
  return request.get('/admin/audit/logs', { params })
}