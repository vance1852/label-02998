import axios from 'axios'
import { message } from 'ant-design-vue'
import { useUserStore } from '../stores/user'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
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
        const userStore = useUserStore()
        userStore.logout()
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
export const login = data => api.post('/auth/login', data)
export const register = data => api.post('/auth/register', data)
export const getUserInfo = () => api.get('/auth/info')

// Recipe
export const getRecipes = params => api.get('/recipe/list', { params })
export const getRecipe = id => api.get(`/recipe/${id}`)
export const createRecipe = data => api.post('/recipe', data)
export const updateRecipe = (id, data) => api.put(`/recipe/${id}`, data)
export const deleteRecipe = id => api.delete(`/recipe/${id}`)
export const getHotRecipes = params => api.get('/recipe/hot', { params })
export const searchRecipes = params => api.get('/recipe/search', { params })
export const getUserRecipes = (userId, params) => api.get(`/recipe/user/${userId}`, { params })

// Category
export const getCategories = () => api.get('/category/list')
export const getCategoryRecipes = (id, params) => api.get(`/category/${id}/recipes`, { params })

// Favorite
export const addFavorite = recipeId => api.post(`/favorite/${recipeId}`)
export const removeFavorite = recipeId => api.delete(`/favorite/${recipeId}`)
export const getFavorites = params => api.get('/favorite/list', { params })

// Comment
export const getComments = (recipeId, params) => api.get(`/comment/recipe/${recipeId}`, { params })
export const createComment = data => api.post('/comment', data)
export const deleteComment = id => api.delete(`/comment/${id}`)

// Rating
export const submitRating = (recipeId, score) => api.post(`/rating/${recipeId}`, null, { params: { score } })
export const getUserRating = recipeId => api.get(`/rating/${recipeId}/my`)

// User
export const getProfile = id => api.get(`/user/profile/${id}`)
export const updateProfile = data => api.put('/user/profile', data)
export const followUser = id => api.post(`/user/follow/${id}`)
export const unfollowUser = id => api.delete(`/user/follow/${id}`)
export const getFollowers = params => api.get('/user/followers', { params })
export const getFollowing = params => api.get('/user/following', { params })

// Upload
export const uploadImage = file => {
  const formData = new FormData()
  formData.append('file', file)
  return api.post('/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export default api
