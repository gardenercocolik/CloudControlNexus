import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import axios from '@/utils/axios'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const refreshToken = ref(localStorage.getItem('refreshToken') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  const isAuthenticated = computed(() => !!token.value)

  const initialize = () => {
    const storedToken = localStorage.getItem('token')
    const storedRefreshToken = localStorage.getItem('refreshToken')
    const storedUser = localStorage.getItem('user')

    if (storedToken) {
      token.value = storedToken
    }
    if (storedRefreshToken) {
      refreshToken.value = storedRefreshToken
    }
    if (storedUser) {
      user.value = JSON.parse(storedUser)
    }
  }
  
  // 保持旧方法名兼容性
  const initializeAuth = initialize

  const login = async (usernameOrEmail: string, password: string) => {
    try {
      const response = await axios.post('/users/auth/login', {
        log: usernameOrEmail,  // 后端需要log字段
        pwd: password          // 后端需要pwd字段
      })

      const { token: newToken, refreshToken: newRefreshToken, user: userData } = response.data.data

      token.value = newToken
      refreshToken.value = newRefreshToken
      user.value = userData

      localStorage.setItem('token', newToken)
      localStorage.setItem('refreshToken', newRefreshToken)
      localStorage.setItem('user', JSON.stringify(userData))

      return response.data
    } catch (error) {
      throw error
    }
  }

  const logout = () => {
    token.value = ''
    refreshToken.value = ''
    user.value = null

    localStorage.removeItem('token')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('user')
  }

  const refreshAuthToken = async () => {
    try {
      const response = await axios.post('/users/auth/refresh', {
        refreshToken: refreshToken.value
      })

      const { token: newToken, refreshToken: newRefreshToken } = response.data.data

      token.value = newToken
      refreshToken.value = newRefreshToken

      localStorage.setItem('token', newToken)
      localStorage.setItem('refreshToken', newRefreshToken)

      return newToken
    } catch (error) {
      logout()
      throw error
    }
  }

  return {
    token,
    refreshToken,
    user,
    isAuthenticated,
    initialize,
    initializeAuth,
    login,
    logout,
    refreshAuthToken
  }
}, {
  persist: true
})
