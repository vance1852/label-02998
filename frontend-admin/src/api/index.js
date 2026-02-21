import axios from 'axios'
import { message } from 'ant-design-vue'
import router from '../router'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('admin_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      message.error(res.message || '请求失败')
      if (res.code === 401) {
        localStorage.removeItem('admin_token')
        router.push('/login')
      }
      return Promise.reject(res)
    }
    return res.data
  },
  error => {
    message.error(error.response?.data?.message || '网络错误')
    return Promise.reject(error)
  }
)

// Auth
export const adminLogin = data => api.post('/auth/admin/login', data)
export const getAdminInfo = () => api.get('/auth/info')

// Admin APIs
export const getUsers = params => api.get('/admin/user/list', { params })
export const updateUserStatus = (id, status) => api.put(`/admin/user/${id}/status`, null, { params: { status } })

export const getRecipes = params => api.get('/admin/recipe/list', { params })
export const updateRecipeStatus = (id, status) => api.put(`/admin/recipe/${id}/status`, null, { params: { status } })

export const getCategories = params => api.get('/admin/category/list', { params })
export const createCategory = data => api.post('/admin/category', data)
export const updateCategory = (id, data) => api.put(`/admin/category/${id}`, data)
export const deleteCategory = id => api.delete(`/admin/category/${id}`)

export const getLogs = params => api.get('/admin/log/list', { params })
export const getStats = () => api.get('/admin/stats')

export const getComments = params => api.get('/admin/comment/list', { params })
export const deleteComment = id => api.delete(`/admin/comment/${id}`)

export default api
