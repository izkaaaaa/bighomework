import { defineStore } from 'pinia'
import { loginApi, registerApi, type LoginPayload, type RegisterPayload } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') ?? 'null'),
  }),
  getters: {
    isAdmin(state) {
      return state.userInfo?.role === 1
    },
    isLoggedIn(state) {
      return Boolean(state.token)
    },
  },
  actions: {
    async login(payload: LoginPayload) {
      const data = await loginApi(payload)
      this.token = data.token
      this.userInfo = data.user
      localStorage.setItem('token', data.token)
      localStorage.setItem('userInfo', JSON.stringify(data.user))
    },
    async register(payload: RegisterPayload) {
      await registerApi(payload)
    },
    clearToken() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    },
  },
})
