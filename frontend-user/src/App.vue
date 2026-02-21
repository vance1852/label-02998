<template>
  <a-config-provider :theme="{ token: { colorPrimary: '#FF6B35' } }">
    <router-view />
  </a-config-provider>
</template>

<script setup>
import { onMounted } from 'vue'
import { useUserStore } from './stores/user'

const userStore = useUserStore()

onMounted(() => {
  if (userStore.token) {
    userStore.fetchUser()
  }
})
</script>
