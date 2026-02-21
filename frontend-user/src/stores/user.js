import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getUserInfo } from '../api'
import router from '../router'

export const useUserStore = defineStore('user', () => {
  const user = ref(null)
  const token = ref(localStorage.getItem('token') || '')

  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUser = (newUser) => {
    user.value = newUser
  }

  const fetchUser = async () => {
    if (!token.value) return
    try {
      const data = await getUserInfo()
      user.value = data
    } catch (e) {
      logout()
    }
  }

  const logout = () => {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    router.push('/login')
  }

  const isLoggedIn = () => !!token.value

  return { user, token, setToken, setUser, fetchUser, logout, isLoggedIn }
})
