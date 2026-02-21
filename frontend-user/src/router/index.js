import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    children: [
      { path: '', name: 'Home', component: () => import('../views/Home.vue') },
      { path: 'category/:id', name: 'Category', component: () => import('../views/Category.vue') },
      { path: 'recipe/:id', name: 'RecipeDetail', component: () => import('../views/RecipeDetail.vue') },
      { path: 'recipe/create', name: 'CreateRecipe', component: () => import('../views/CreateRecipe.vue'), meta: { auth: true } },
      { path: 'recipe/edit/:id', name: 'EditRecipe', component: () => import('../views/CreateRecipe.vue'), meta: { auth: true } },
      { path: 'user/:id', name: 'UserProfile', component: () => import('../views/UserProfile.vue') },
      { path: 'favorites', name: 'Favorites', component: () => import('../views/Favorites.vue'), meta: { auth: true } },
      { path: 'search', name: 'Search', component: () => import('../views/Search.vue') },
      { path: 'profile', name: 'MyProfile', component: () => import('../views/MyProfile.vue'), meta: { auth: true } }
    ]
  },
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
  { path: '/register', name: 'Register', component: () => import('../views/Register.vue') }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.auth && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
