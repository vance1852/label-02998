<template>
  <div class="dashboard">
    <div class="page-header">
      <h1>仪表盘</h1>
    </div>
    
    <a-row :gutter="16">
      <a-col :span="6">
        <a-card>
          <a-statistic title="用户总数" :value="stats.userCount" :value-style="{ color: '#FF6B35' }">
            <template #prefix><UserOutlined /></template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card>
          <a-statistic title="菜谱总数" :value="stats.recipeCount" :value-style="{ color: '#52c41a' }">
            <template #prefix><FileTextOutlined /></template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card>
          <a-statistic title="分类数量" :value="stats.categoryCount" :value-style="{ color: '#1890ff' }">
            <template #prefix><AppstoreOutlined /></template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card>
          <a-statistic title="评论总数" :value="stats.commentCount" :value-style="{ color: '#722ed1' }">
            <template #prefix><MessageOutlined /></template>
          </a-statistic>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { UserOutlined, FileTextOutlined, AppstoreOutlined, MessageOutlined } from '@ant-design/icons-vue'
import { getStats } from '../api'

const stats = ref({
  userCount: 0,
  recipeCount: 0,
  categoryCount: 0,
  commentCount: 0
})

onMounted(async () => {
  stats.value = await getStats()
})
</script>

<style lang="scss" scoped>
.ant-card {
  border-radius: 8px;
}
</style>
