import request from './request'

export function register(payload) {
  return request.post('/auth/register', payload)
}

export function login(payload) {
  return request.post('/auth/login', payload)
}

export function logout() {
  return request.post('/auth/logout')
}

export function fetchMe() {
  return request.get('/auth/me')
}

export function changePassword(payload) {
  return request.put('/account/password', payload)
}