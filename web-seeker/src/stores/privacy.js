import { defineStore } from 'pinia'
import { getPrivacy, updatePrivacy } from '@/api/privacy'

export const usePrivacyStore = defineStore('privacy', {
  state: () => ({
    resumePublic: false,
    allowContactView: false,
    loaded: false,
    loading: false,
  }),

  actions: {
    async fetchPrivacy() {
      this.loading = true
      try {
        const data = await getPrivacy()
        this.resumePublic = Boolean(data?.resumePublic)
        this.allowContactView = Boolean(data?.allowContactView)
        this.loaded = true
        return data
      } finally {
        this.loading = false
      }
    },

    async save(partial) {
      const data = await updatePrivacy(partial)
      this.resumePublic = Boolean(data?.resumePublic)
      this.allowContactView = Boolean(data?.allowContactView)
      this.loaded = true
      return data
    },

    reset() {
      this.resumePublic = false
      this.allowContactView = false
      this.loaded = false
      this.loading = false
    },
  },
})