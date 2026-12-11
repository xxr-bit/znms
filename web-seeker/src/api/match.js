import request from './request'

export function createMatch(payload) {
  return request.post('/match', payload)
}

export function getMatch(id) {
  return request.get(`/match/${id}`)
}