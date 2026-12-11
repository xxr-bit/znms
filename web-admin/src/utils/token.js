export const ADMIN_TOKEN_KEY = 'zhimian_admin_token'
export const ADMIN_USER_KEY = 'zhimian_admin_user'

export function getToken() {
  return localStorage.getItem(ADMIN_TOKEN_KEY) || ''
}

export function setToken(token) {
  if (token) {
    localStorage.setItem(ADMIN_TOKEN_KEY, token)
  } else {
    localStorage.removeItem(ADMIN_TOKEN_KEY)
  }
}

export function clearToken() {
  localStorage.removeItem(ADMIN_TOKEN_KEY)
}

export function getStoredUser() {
  try {
    return JSON.parse(localStorage.getItem(ADMIN_USER_KEY) || 'null')
  } catch {
    return null
  }
}

export function setStoredUser(user) {
  if (user) {
    localStorage.setItem(ADMIN_USER_KEY, JSON.stringify(user))
  } else {
    localStorage.removeItem(ADMIN_USER_KEY)
  }
}