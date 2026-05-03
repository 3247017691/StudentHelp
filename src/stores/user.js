import { defineStore } from 'pinia'

const base64UrlDecode = (str) => {
  try {
    const base64 = str.replace(/-/g, '+').replace(/_/g, '/')
    const decoded = atob(base64)
    return decodeURIComponent(
      Array.from(decoded)
        .map(c => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    )
  } catch {
    return ''
  }
}

const safeStorage = {
  get(key) {
    try { return localStorage.getItem(key) } catch { return null }
  },
  set(key, value) {
    try { localStorage.setItem(key, value) } catch {}
  },
  remove(key) {
    try { localStorage.removeItem(key) } catch {}
  },
  getJSON(key) {
    try {
      const raw = this.get(key)
      return raw ? JSON.parse(raw) : null
    } catch {
      this.remove(key)
      return null
    }
  }
}

export const useUserStore = defineStore('user', {
  state: () => ({
    token: safeStorage.get('token') || '',
    userInfo: safeStorage.getJSON('userInfo')
  }),
  actions: {
    setLogin({ token, userInfo }) {
      this.token = token
      this.userInfo = userInfo
      safeStorage.set('token', token)
      safeStorage.set('userInfo', JSON.stringify(userInfo))
    },
    logout() {
      this.token = ''
      this.userInfo = null
      safeStorage.remove('token')
      safeStorage.remove('userInfo')
    },
    isTokenExpired() {
      if (!this.token) return true
      try {
        const segments = this.token.split('.')
        if (segments.length !== 3) return true
        const payload = JSON.parse(base64UrlDecode(segments[1]))
        return (payload.exp * 1000) < (Date.now() - 30000)
      } catch {
        return true
      }
    }
  }
})