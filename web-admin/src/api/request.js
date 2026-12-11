import axios from 'axios'
import { h } from 'vue'
import { ElMessage } from 'element-plus'
import { clearToken, getToken } from '@/utils/token'

export class BizError extends Error {
  constructor(code, message, traceId) {
    super(message)
    this.name = 'BizError'
    this.code = code
    this.traceId = traceId
  }
}

const request = axios.create({
  baseURL: '/api',
  timeout: 30000,
})

let redirecting = false
let lastError = { message: '', at: 0 }

function notifyError(message, traceId) {
  const now = Date.now()
  if (message === lastError.message && now - lastError.at < 2000) return
  lastError = { message, at: now }

  ElMessage({
    type: 'error',
    duration: 4000,
    showClose: true,
    message: h('div', [
      h('div', message || '请求失败'),
      traceId ? h('div', { class: 'zm-error-trace' }, `traceId: ${traceId}`) : null,
    ]),
  })
}

async function redirectToLogin() {
  clearToken()
  if (redirecting) return
  redirecting = true
  try {
    const { default: router } = await import('@/router')
    const current = router.currentRoute.value
    if (current.name !== 'admin-login') {
      const query = current.fullPath && current.fullPath !== '/admin' ? { redirect: current.fullPath } : {}
      await router.replace({ name: 'admin-login', query })
    }
  } finally {
    redirecting = false
  }
}

request.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const body = response.data
    if (!body || typeof body !== 'object' || typeof body.code !== 'number') {
      return body
    }

    if (body.code === 0) {
      return body.data
    }

    const { code, message, traceId } = body
    const silent = Boolean(response.config?.silent)

    if (code === 1002) {
      redirectToLogin()
      throw new BizError(code, message || '登录已失效', traceId)
    }

    if (code === 1011) {
      if (!silent) notifyError(message || '账号已被封禁', traceId)
      redirectToLogin()
      throw new BizError(code, message || '账号已被封禁', traceId)
    }

    if (!silent) notifyError(message, traceId)
    throw new BizError(code, message, traceId)
  },
  (error) => {
    const status = error.response?.status
    const body = error.response?.data
    const silent = Boolean(error.config?.silent)

    if (status === 401) {
      redirectToLogin()
      throw new BizError(1002, body?.message || '登录已失效', body?.traceId)
    }

    if (!error.response) {
      if (!silent) notifyError('网络异常，请检查网络连接')
      throw new BizError(-1, '网络异常', null)
    }

    if (status === 429) {
      const retryAfter = error.response.headers?.['retry-after']
      if (!silent) {
        notifyError(
          `请求过于频繁${retryAfter ? `，请 ${retryAfter} 秒后重试` : '，请稍后重试'}`,
          body?.traceId,
        )
      }
      throw new BizError(429, '请求过于频繁', body?.traceId)
    }

    const message = body?.message || (status >= 500 ? '服务异常' : '请求失败')
    if (!silent) notifyError(message, body?.traceId)
    throw new BizError(body?.code ?? status ?? -1, message, body?.traceId)
  },
)

export default request