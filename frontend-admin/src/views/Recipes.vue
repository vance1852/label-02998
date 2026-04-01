<template>
  <div class="recipes">
    <div class="page-header">
      <h1>菜谱管理</h1>
    </div>
    
    <div class="search-bar">
      <a-input-search
        v-model:value="keyword"
        placeholder="搜索菜谱标题"
        style="width: 300px"
        @search="loadRecipes"
      />
      <a-select v-model:value="statusFilter" style="width: 120px" @change="loadRecipes" allowClear placeholder="状态">
        <a-select-option :value="1">正常</a-select-option>
        <a-select-option :value="0">下架</a-select-option>
        <a-select-option :value="2">待审核</a-select-option>
      </a-select>
      <a-select v-model:value="sortBy" style="width: 150px" @change="loadRecipes" allowClear placeholder="排序方式">
        <a-select-option value="rating">按评分排序</a-select-option>
      </a-select>
      <a-select v-model:value="sortOrder" style="width: 100px" @change="loadRecipes" :disabled="!sortBy">
        <a-select-option value="desc">降序</a-select-option>
        <a-select-option value="asc">升序</a-select-option>
      </a-select>
    </div>
    
    <a-table :dataSource="recipes" :columns="columns" :pagination="pagination" @change="handleTableChange" rowKey="id" :scroll="{ x: 'max-content' }">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'cover'">
          <img v-if="record.coverImage" :src="record.coverImage" style="width: 60px; height: 45px; object-fit: cover; border-radius: 4px" />
          <div v-else style="width: 60px; height: 45px; background: #f5f5f5; border-radius: 4px; display: flex; align-items: center; justify-content: center; font-size: 20px">🍳</div>
        </template>
        <template v-if="column.key === 'author'">
          {{ record.author?.nickname }}
        </template>
        <template v-if="column.key === 'category'">
          {{ record.category?.name }}
        </template>
        <template v-if="column.key === 'rating'">
          <a-rate :value="Math.round(record.ratingAvg || 0)" disabled :count="5" style="font-size: 14px" />
          <div style="font-size: 12px; color: #666">{{ record.ratingAvg || 0 }}</div>
        </template>
        <template v-if="column.key === 'status'">
          <a-tag :color="statusColors[record.status]">
            {{ statusTexts[record.status] }}
          </a-tag>
        </template>
        <template v-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="handleStatus(record, 1)" v-if="record.status !== 1">上架</a-button>
            <a-button type="link" size="small" danger @click="handleStatus(record, 0)" v-if="record.status === 1">下架</a-button>
          </a-space>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { getRecipes, updateRecipeStatus } from '../api'

const recipes = ref([])
const keyword = ref('')
const statusFilter = ref(null)
const pagination = ref({ current: 1, pageSize: 10, total: 0 })
const sortBy = ref(null)
const sortOrder = ref('desc')

const statusTexts = { 0: '下架', 1: '正常', 2: '待审核' }
const statusColors = { 0: 'default', 1: 'green', 2: 'orange' }

const columns = [
  { title: '封面', key: 'cover', width: 76 },
  { title: '标题', dataIndex: 'title', ellipsis: true },
  { title: '作者', key: 'author', width: 90, ellipsis: true },
  { title: '分类', key: 'category', width: 80, align: 'center' },
  { title: '浏览', dataIndex: 'viewCount', width: 70, align: 'center' },
  { title: '收藏', dataIndex: 'favoriteCount', width: 70, align: 'center' },
  { title: '评分', key: 'rating', width: 100, align: 'center' },
  { title: '评分人数', dataIndex: 'ratingCount', width: 80, align: 'center' },
  { title: '状态', key: 'status', width: 80, align: 'center' },
  { title: '操作', key: 'action', width: 80, align: 'center' }
]

const loadRecipes = async () => {
  const res = await getRecipes({
    page: pagination.value.current,
    size: pagination.value.pageSize,
    keyword: keyword.value,
    status: statusFilter.value,
    sortBy: sortBy.value,
    sortOrder: sortOrder.value
  })
  recipes.value = res.records
  pagination.value.total = res.total
}

const handleTableChange = (pag) => {
  pagination.value.current = pag.current
  loadRecipes()
}

const handleStatus = async (record, status) => {
  await updateRecipeStatus(record.id, status)
  record.status = status
  message.success('状态更新成功')
}

onMounted(loadRecipes)
</script>
