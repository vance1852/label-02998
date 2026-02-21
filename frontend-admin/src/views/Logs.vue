<template>
  <div class="logs">
    <div class="page-header">
      <h1>操作日志</h1>
    </div>
    
    <a-table :dataSource="logs" :columns="columns" :pagination="pagination" @change="handleTableChange" rowKey="id" :scroll="{ x: 'max-content' }">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'params'">
          <a-tooltip :title="record.params">
            <span class="params-text">{{ record.params?.substring(0, 50) }}...</span>
          </a-tooltip>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getLogs } from '../api'

const logs = ref([])
const pagination = ref({ current: 1, pageSize: 20, total: 0 })

const columns = [
  { title: '用户', dataIndex: 'username', width: 100, ellipsis: true },
  { title: '模块', dataIndex: 'module', width: 90 },
  { title: '操作', dataIndex: 'action', width: 90 },
  { title: '参数', key: 'params', ellipsis: true },
  { title: 'IP', dataIndex: 'ip', width: 130 },
  { title: '时间', dataIndex: 'createdAt', width: 170 }
]

const loadLogs = async () => {
  const res = await getLogs({
    page: pagination.value.current,
    size: pagination.value.pageSize
  })
  logs.value = res.records
  pagination.value.total = res.total
}

const handleTableChange = (pag) => {
  pagination.value.current = pag.current
  loadLogs()
}

onMounted(loadLogs)
</script>

<style lang="scss" scoped>
.params-text {
  color: #666;
  font-size: 12px;
}
</style>
