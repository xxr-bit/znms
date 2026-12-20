import request from './request'

export function getPrivacy() {
  return request.get('/privacy')
}

export function updatePrivacy(payload) {
  return request.put('/privacy', payload)
}