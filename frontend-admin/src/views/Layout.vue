<template>
  <a-layout class="layout">
    <a-layout-sider v-model:collapsed="collapsed" collapsible theme="light">
      <div class="logo">
        <span v-if="!collapsed">🍳 菜谱管理</span>
        <span v-else>🍳</span>
      </div>
      <a-menu v-model:selectedKeys="selectedKeys" mode="inline">
        <a-menu-item key="dashboard" @click="$router.push('/dashboard')">
          <template #icon><DashboardOutlined /></template>
          <span>仪表盘</span>
        </a-menu-item>
        <a-menu-item key="users" @click="$router.push('/users')">
          <template #icon><UserOutlined /></template>
          <span>用户管理</span>
        </a-menu-item>
        <a-menu-item key="recipes" @click="$router.push('/recipes')">
          <template #icon><FileTextOutlined /></template>
          <span>菜谱管理</span>
        </a-menu-item>
        <a-menu-item key="categories" @click="$router.push('/categories')">
          <template #icon><AppstoreOutlined /></template>
          <span>分类管理</span>
        </a-menu-item>
        <a-menu-item key="comments" @click="$router.push('/comments')">
          <template #icon><MessageOutlined /></template>
          <span>评论管理</span>
        </a-menu-item>
        <a-menu-item key="logs" @click="$router.push('/logs')">
          <template #icon><FileSearchOutlined /></template>
          <span>操作日志</span>
        </a-menu-item>
      </a-menu>
    </a-layout-sider>
    
    <a-layout>
      <a-layout-header class="header">
        <div class="header-right">
          <a-dropdown>
            <div class="user-info">
              <a-avatar :size="32">{{ userStore.user?.nickname?.charAt(0) }}</a-avatar>
              <span>{{ userStore.user?.nickname }}</span>
            </div>
            <template #overlay>
              <a-menu>
                <a-menu-item @click="userStore.logout()">退出登录</a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </div>
      </a-layout-header>
      
      <a-layout-content class="content">
        <router-view />
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import {
  DashboardOutlined,
  UserOutlined,
  FileTextOutlined,
  AppstoreOutlined,
  MessageOutlined,
  FileSearchOutlined
} from '@ant-design/icons-vue'
import { useUserStore } from '../stores/user'

const route = useRoute()
const userStore = useUserStore()
const collapsed = ref(false)
const selectedKeys = ref(['dashboard'])

watch(() => route.path, (path) => {
  const key = path.split('/')[1] || 'dashboard'
  selectedKeys.value = [key]
}, { immediate: true })
</script>

<style lang="scss" scoped>
.layout {
  min-height: 100vh;
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 600;
  color: #FF6B35;
  border-bottom: 1px solid #f0f0f0;
}

.header {
  background: #fff;
  padding: 0 24px;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.content {
  margin: 24px;
  padding: 24px;
  background: #fff;
  border-radius: 8px;
  min-height: calc(100vh - 112px);
}
</style>
