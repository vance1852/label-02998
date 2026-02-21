<template>
  <div class="layout">
    <header class="header">
      <div class="container header-content">
        <router-link to="/" class="logo">
          <span class="logo-icon">🍳</span>
          <span class="logo-text">美食菜谱</span>
        </router-link>
        
        <div class="search-box">
          <a-input-search
            v-model:value="searchKeyword"
            placeholder="搜索菜谱..."
            allow-clear
            @search="handleSearch"
            style="width: 300px"
          />
        </div>
        
        <nav class="nav">
          <router-link to="/" class="nav-item">首页</router-link>
          <router-link to="/recipe/create" class="nav-item" v-if="userStore.isLoggedIn()">发布菜谱</router-link>
          <router-link to="/favorites" class="nav-item" v-if="userStore.isLoggedIn()">我的收藏</router-link>
          
          <template v-if="userStore.isLoggedIn()">
            <a-dropdown>
              <div class="user-info">
                <a-avatar :src="userStore.user?.avatar" :size="32">
                  {{ userStore.user?.nickname?.charAt(0) }}
                </a-avatar>
                <span class="username">{{ userStore.user?.nickname }}</span>
              </div>
              <template #overlay>
                <a-menu>
                  <a-menu-item @click="$router.push('/profile')">个人中心</a-menu-item>
                  <a-menu-item @click="userStore.logout()">退出登录</a-menu-item>
                </a-menu>
              </template>
            </a-dropdown>
          </template>
          <template v-else>
            <router-link to="/login" class="nav-item">登录</router-link>
            <router-link to="/register" class="nav-item btn-register">注册</router-link>
          </template>
        </nav>
      </div>
    </header>
    
    <main class="main">
      <router-view />
    </main>
    
    <footer class="footer">
      <div class="container">
        <p style="margin: 0; line-height: 24px;">© 2024 美食菜谱 - 发现美味生活</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const searchKeyword = ref('')

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/search', query: { keyword: searchKeyword.value } })
  } else {
    router.push('/')
  }
}
</script>

<style lang="scss" scoped>
.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: var(--card-bg);
  box-shadow: var(--shadow);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: 600;
  color: var(--primary-color);
  
  .logo-icon {
    font-size: 28px;
  }
}

.nav {
  display: flex;
  align-items: center;
  gap: 24px;
}

.nav-item {
  color: var(--text-secondary);
  transition: color 0.3s;
  
  &:hover {
    color: var(--primary-color);
  }
  
  &.btn-register {
    background: var(--primary-color);
    color: white;
    padding: 6px 16px;
    border-radius: 4px;
    
    &:hover {
      opacity: 0.9;
    }
  }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  
  .username {
    color: var(--text-primary);
  }
}

.main {
  flex: 1;
  padding: 24px 0;
}

.footer {
  background: var(--card-bg);
  padding: 24px 0;
  text-align: center;
  color: var(--text-secondary);
  margin-top: auto;
}
</style>
