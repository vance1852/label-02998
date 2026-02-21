<template>
  <div class="categories">
    <div class="page-header">
      <h1>分类管理</h1>
    </div>
    
    <div class="search-bar">
      <a-button type="primary" @click="showModal()">添加分类</a-button>
    </div>
    
    <a-table :dataSource="categories" :columns="columns" :pagination="pagination" @change="handleTableChange" rowKey="id" :scroll="{ x: 'max-content' }">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'icon'">
          <span style="font-size: 24px">{{ record.icon }}</span>
        </template>
        <template v-if="column.key === 'status'">
          <a-tag :color="record.status === 1 ? 'green' : 'default'">
            {{ record.status === 1 ? '启用' : '禁用' }}
          </a-tag>
        </template>
        <template v-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="showModal(record)">编辑</a-button>
            <a-popconfirm title="确定删除吗？" @confirm="handleDelete(record.id)">
              <a-button type="link" size="small" danger>删除</a-button>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>
    
    <a-modal v-model:open="modalVisible" :title="editingId ? '编辑分类' : '添加分类'" @ok="handleSave">
      <a-form :model="form" layout="vertical">
        <a-form-item label="名称">
          <a-input v-model:value="form.name" />
        </a-form-item>
        <a-form-item label="图标 (Emoji)">
          <a-input v-model:value="form.icon" />
        </a-form-item>
        <a-form-item label="排序">
          <a-input-number v-model:value="form.sortOrder" :min="0" style="width: 100%" />
        </a-form-item>
        <a-form-item label="状态">
          <a-switch v-model:checked="form.status" :checkedValue="1" :unCheckedValue="0" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { getCategories, createCategory, updateCategory, deleteCategory } from '../api'

const categories = ref([])
const pagination = ref({ current: 1, pageSize: 10, total: 0 })
const modalVisible = ref(false)
const editingId = ref(null)
const form = ref({ name: '', icon: '', sortOrder: 0, status: 1 })

const columns = [
  { title: '图标', key: 'icon', width: 60, align: 'center' },
  { title: '名称', dataIndex: 'name', ellipsis: true },
  { title: '排序', dataIndex: 'sortOrder', width: 70, align: 'center' },
  { title: '菜谱数', dataIndex: 'recipeCount', width: 80, align: 'center' },
  { title: '状态', key: 'status', width: 80, align: 'center' },
  { title: '操作', key: 'action', width: 130 }
]

const loadCategories = async () => {
  const res = await getCategories({
    page: pagination.value.current,
    size: pagination.value.pageSize
  })
  categories.value = res.records
  pagination.value.total = res.total
}

const handleTableChange = (pag) => {
  pagination.value.current = pag.current
  loadCategories()
}

const showModal = (record = null) => {
  if (record) {
    editingId.value = record.id
    form.value = { ...record }
  } else {
    editingId.value = null
    form.value = { name: '', icon: '', sortOrder: 0, status: 1 }
  }
  modalVisible.value = true
}

const handleSave = async () => {
  if (!form.value.name) {
    message.warning('请输入名称')
    return
  }
  
  if (editingId.value) {
    await updateCategory(editingId.value, form.value)
    message.success('更新成功')
  } else {
    await createCategory(form.value)
    message.success('添加成功')
  }
  
  modalVisible.value = false
  loadCategories()
}

const handleDelete = async (id) => {
  await deleteCategory(id)
  message.success('删除成功')
  loadCategories()
}

onMounted(loadCategories)
</script>
