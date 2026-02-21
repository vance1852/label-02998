import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getAdminInfo } from '../api'
import router from '../router'

export const useUserStore = defineStore('user', () => {
  const user = ref(null)
  const token = ref(localStorage.getItem('admin_token') || '')

  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('admin_token', newToken)
  }

  const setUser = (newUser) => {
    user.value = newUser
  }

  const fetchUser = async () => {
    if (!token.value) return
    try {
      const data = await getAdminInfo()
      user.value = data
    } catch (e) {
      logout()
    }
  }

  const logout = () => {
    token.value = ''
    user.value = null
    localStorage.removeItem('admin_token')
    router.push('/login')
  }

  return { user, token, setToken, setUser, fetchUser, logout }
})
