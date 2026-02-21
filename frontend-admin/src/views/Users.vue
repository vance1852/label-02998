<template>
  <div class="users">
    <div class="page-header">
      <h1>用户管理</h1>
    </div>
    
    <div class="search-bar">
      <a-input-search
        v-model:value="keyword"
        placeholder="搜索用户名/昵称"
        style="width: 300px"
        @search="loadUsers"
      />
    </div>
    
    <a-table :dataSource="users" :columns="columns" :pagination="pagination" @change="handleTableChange" rowKey="id" :scroll="{ x: 'max-content' }">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'avatar'">
          <a-avatar :src="record.avatar">{{ record.nickname?.charAt(0) }}</a-avatar>
        </template>
        <template v-if="column.key === 'role'">
          <a-tag :color="record.role === 1 ? 'red' : 'blue'">
            {{ record.role === 1 ? '管理员' : '普通用户' }}
          </a-tag>
        </template>
        <template v-if="column.key === 'status'">
          <a-tag :color="record.status === 1 ? 'green' : 'default'">
            {{ record.status === 1 ? '正常' : '禁用' }}
          </a-tag>
        </template>
        <template v-if="column.key === 'action'">
          <a-switch
            v-if="record.role !== 1"
            :checked="record.status === 1"
            @change="handleStatusChange(record)"
            checked-children="启用"
            un-checked-children="禁用"
          />
          <a-tag v-else color="red">管理员</a-tag>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { getUsers, updateUserStatus } from '../api'

const users = ref([])
const keyword = ref('')
const pagination = ref({ current: 1, pageSize: 10, total: 0 })

const columns = [
  { title: '头像', key: 'avatar', width: 60, align: 'center' },
  { title: '用户名', dataIndex: 'username', width: 120, ellipsis: true },
  { title: '昵称', dataIndex: 'nickname', ellipsis: true },
  { title: '角色', key: 'role', width: 90, align: 'center' },
  { title: '状态', key: 'status', width: 70, align: 'center' },
  { title: '注册时间', dataIndex: 'createdAt', width: 170 },
  { title: '操作', key: 'action', width: 90, align: 'center' }
]

const loadUsers = async () => {
  const res = await getUsers({
    page: pagination.value.current,
    size: pagination.value.pageSize,
    keyword: keyword.value
  })
  users.value = res.records
  pagination.value.total = res.total
}

const handleTableChange = (pag) => {
  pagination.value.current = pag.current
  loadUsers()
}

const handleStatusChange = async (record) => {
  const newStatus = record.status === 1 ? 0 : 1
  await updateUserStatus(record.id, newStatus)
  record.status = newStatus
  message.success('状态更新成功')
}

onMounted(loadUsers)
</script>
