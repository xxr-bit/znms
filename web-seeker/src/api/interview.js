import request from './request'

export function createInterview(payload) {
  return request.post('/interviews', payload)
}

export function getInterview(id) {
  return request.get(`/interviews/${id}`)
}

export function getInterviewMessages(id) {
  return request.get(`/interviews/${id}/messages`)
}

export function submitAnswer(id, content) {
  return request.post(`/interviews/${id}/answers`, { content })
}

export function finishInterview(id) {
  return request.post(`/interviews/${id}/finish`)
}

export function listInterviews(params) {
  return request.get('/interviews', { params })
}

export function deleteInterview(id) {
  return request.delete(`/interviews/${id}`)
}

export function buildStreamUrl(id, token, afterSeq = 0) {
  const seq = Number.isFinite(Number(afterSeq)) ? Math.max(0, Number(afterSeq)) : 0
  return `/api/interviews/${id}/stream?token=${encodeURIComponent(token)}&afterSeq=${seq}`
}