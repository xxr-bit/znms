import request from './request'

export function login(payload) {
  return request.post('/auth/login', payload)
}

export function logout() {
  return request.post('/auth/logout')
}

export function fetchMe() {
  return request.get('/auth/me')
}

export function registerRecruiter(payload) {
  return request.post('/auth/register/recruiter', payload)
}