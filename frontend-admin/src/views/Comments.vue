<template>
  <div class="comments">
    <div class="page-header">
      <h1>评论管理</h1>
    </div>

    <div class="search-bar">
      <a-input-search
        v-model:value="keyword"
        placeholder="搜索评论内容"
        style="width: 300px"
        @search="loadComments"
      />
    </div>

    <a-table :dataSource="comments" :columns="columns" :pagination="pagination" @change="handleTableChange" rowKey="id" :scroll="{ x: 'max-content' }">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'user'">
          <div style="display: flex; align-items: center; gap: 8px">
            <a-avatar :size="28" :src="record.user?.avatar">{{ record.user?.nickname?.charAt(0) }}</a-avatar>
            <span>{{ record.user?.nickname }}</span>
          </div>
        </template>
        <template v-if="column.key === 'content'">
          <span>{{ record.content }}</span>
        </template>
        <template v-if="column.key === 'action'">
          <a-popconfirm title="确定删除该评论？" @confirm="handleDelete(record)">
            <a-button type="link" size="small" danger>删除</a-button>
          </a-popconfirm>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { getComments, deleteComment } from '../api'

const comments = ref([])
const keyword = ref('')
const pagination = ref({ current: 1, pageSize: 10, total: 0 })

const columns = [
  { title: 'ID', dataIndex: 'id', width: 60, align: 'center' },
  { title: '评论者', key: 'user', width: 140 },
  { title: '评论内容', key: 'content', ellipsis: true },
  { title: '菜谱', dataIndex: 'recipeTitle', width: 140, ellipsis: true },
  { title: '评论时间', dataIndex: 'createdAt', width: 170 },
  { title: '操作', key: 'action', width: 70, align: 'center' }
]

const loadComments = async () => {
  const res = await getComments({
    page: pagination.value.current,
    size: pagination.value.pageSize,
    keyword: keyword.value
  })
  comments.value = res.records
  pagination.value.total = res.total
}

const handleTableChange = (pag) => {
  pagination.value.current = pag.current
  loadComments()
}

const handleDelete = async (record) => {
  await deleteComment(record.id)
  message.success('删除成功')
  loadComments()
}

onMounted(loadComments)
</script>
