import request from './request'

export function getProfile() {
  return request.get('/profile')
}

export function updateProfile(payload) {
  return request.put('/profile', payload)
}