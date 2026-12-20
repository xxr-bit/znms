import { defineStore } from 'pinia'
import { fetchMe, login as loginApi, logout as logoutApi } from '@/api/auth'
import {
  clearToken,
  getStoredUser,
  getToken,
  setStoredUser,
  setToken,
} from '@/utils/token'

export const useAdminUserStore = defineStore('adminUser', {
  state: () => ({
    token: getToken(),
    user: getStoredUser(),
    loading: false,
  }),

  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    role: (state) => state.user?.role || '',
    isAdmin: (state) => state.user?.role === 'ADMIN',
    isRecruiter: (state) => state.user?.role === 'RECRUITER',
    displayName: (state) => state.user?.username || '管理员',
    avatarChar: (state) => (state.user?.username || '智').slice(0, 1).toUpperCase(),
  },

  actions: {
    applyAuth(data) {
      this.token = data.token
      this.user = data.user
      setToken(data.token)
      setStoredUser(data.user)
      return data
    },

    async login(payload) {
      this.loading = true
      try {
        return this.applyAuth(await loginApi(payload))
      } finally {
        this.loading = false
      }
    },

    async fetchMe() {
      if (!this.token) return null
      const user = await fetchMe()
      this.user = user
      setStoredUser(user)
      return user
    },

    async logout() {
      try {
        if (this.token) await logoutApi()
      } catch {
        // 登出失败也清本地状态
      } finally {
        this.clear()
      }
    },

    clear() {
      this.token = ''
      this.user = null
      clearToken()
      setStoredUser(null)
    },
  },
})