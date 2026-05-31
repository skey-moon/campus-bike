import { defineStore } from 'pinia'
import type { UserDto } from '@/types'

type AuthState = {
  token: string | null
  currentUser: UserDto | null
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    token: null,
    currentUser: null
  }),
  getters: {
    isAuthenticated: (s) => Boolean(s.token && s.currentUser)
  },
  actions: {
    hydrate() {
      if (this.token && this.currentUser) return
      try {
        const token = localStorage.getItem('token')
        const user = localStorage.getItem('currentUser')
        this.token = token
        this.currentUser = user ? (JSON.parse(user) as UserDto) : null
      } catch {
        this.token = null
        this.currentUser = null
        localStorage.removeItem('token')
        localStorage.removeItem('currentUser')
      }
    },
    setSession(token: string, user: UserDto) {
      this.token = token
      this.currentUser = user
      localStorage.setItem('token', token)
      localStorage.setItem('currentUser', JSON.stringify(user))
    },
    setUser(user: UserDto) {
      this.currentUser = user
      localStorage.setItem('currentUser', JSON.stringify(user))
    },
    clear() {
      this.token = null
      this.currentUser = null
      localStorage.removeItem('token')
      localStorage.removeItem('currentUser')
    }
  }
})
