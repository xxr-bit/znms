import { defineStore } from 'pinia'
import { getUnreadCount } from '@/api/notification'

export const useNotificationStore = defineStore('notification', {
  state: () => ({
    notification: 0,
    invitation: 0,
  }),

  getters: {
    total: (state) => state.notification + state.invitation,
  },

  actions: {
    async fetchUnread() {
      try {
        const data = await getUnreadCount()
        this.notification = Number(data?.notification) || 0
        this.invitation = Number(data?.invitation) || 0
      } catch {
        // 未读数失败不打断页面
      }
    },

    clearNotification() {
      this.notification = 0
    },

    reset() {
      this.notification = 0
      this.invitation = 0
    },
  },
})