import { defineStore } from 'pinia'
import { fetchMe, login as loginApi, logout as logoutApi, register as registerApi } from '@/api/auth'
import { clearToken, getToken, setToken } from '@/utils/token'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken(),
    user: null,
    loading: false,
  }),

  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    displayName: (state) => state.user?.username || '求职者',
    avatarChar: (state) => (state.user?.username || '智').slice(0, 1).toUpperCase(),
  },

  actions: {
    applyAuth(data) {
      this.token = data.token
      this.user = data.user
      setToken(data.token)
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

    async register(payload) {
      this.loading = true
      try {
        return this.applyAuth(await registerApi(payload))
      } finally {
        this.loading = false
      }
    },

    async fetchMe() {
      if (!this.token) return null
      try {
        this.user = await fetchMe()
        return this.user
      } catch (error) {
        this.clear()
        throw error
      }
    },

    async logout() {
      try {
        if (this.token) {
          await logoutApi()
        }
      } catch {
        // 登出失败也要清本地状态
      } finally {
        this.clear()
      }
    },

    clear() {
      this.token = ''
      this.user = null
      clearToken()
    },
  },
})