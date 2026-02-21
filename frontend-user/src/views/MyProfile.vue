<template>
  <div class="my-profile container">
    <div class="profile-card card">
      <h2>个人资料</h2>
      
      <a-form :model="form" layout="vertical" @finish="handleSave">
        <div class="avatar-section">
          <div class="avatar-upload-wrapper">
            <a-avatar :src="form.avatar" :size="80">
              {{ form.nickname?.charAt(0) }}
            </a-avatar>
            <a-upload
              :showUploadList="false"
              :customRequest="(info) => handleAvatarUpload(info.file)"
              accept="image/*"
            >
              <a-button size="small" class="avatar-btn"><CameraOutlined /> 更换头像</a-button>
            </a-upload>
          </div>
        </div>
        
        <a-form-item label="昵称">
          <a-input v-model:value="form.nickname" />
        </a-form-item>
        
        <a-form-item label="个人简介">
          <a-textarea v-model:value="form.bio" :rows="3" placeholder="介绍一下自己" />
        </a-form-item>
        
        <a-form-item label="邮箱">
          <a-input v-model:value="form.email" />
        </a-form-item>
        
        <a-form-item label="手机">
          <a-input v-model:value="form.phone" />
        </a-form-item>
        
        <a-form-item>
          <a-button type="primary" html-type="submit" :loading="loading">
            保存修改
          </a-button>
        </a-form-item>
      </a-form>
    </div>
    
    <div class="my-recipes card">
      <h2>我的菜谱</h2>
      
      <div class="recipe-list" v-if="recipes.length">
        <div v-for="recipe in recipes" :key="recipe.id" class="recipe-item">
          <img v-if="recipe.coverImage" :src="recipe.coverImage" class="recipe-cover" />
          <div v-else class="recipe-cover recipe-cover-empty">🍳</div>
          <div class="recipe-info">
            <h3>{{ recipe.title }}</h3>
            <p>{{ recipe.viewCount }} 浏览 · {{ recipe.favoriteCount }} 收藏</p>
          </div>
          <div class="recipe-actions">
            <a-button type="link" @click="$router.push(`/recipe/edit/${recipe.id}`)">编辑</a-button>
            <a-popconfirm title="确定删除这个菜谱吗？" @confirm="handleDelete(recipe.id)">
              <a-button type="link" danger>删除</a-button>
            </a-popconfirm>
          </div>
        </div>
      </div>
      
      <div v-else class="empty-state">
        <div class="empty-icon">👨‍🍳</div>
        <div class="empty-title">还没有发布菜谱</div>
        <div class="empty-desc">分享你的拿手好菜，让更多人看到</div>
        <a-button type="primary" @click="$router.push('/recipe/create')">发布菜谱</a-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { CameraOutlined } from '@ant-design/icons-vue'
import { updateProfile, getUserRecipes, deleteRecipe, uploadImage } from '../api'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()

const form = ref({
  nickname: '',
  avatar: '',
  bio: '',
  email: '',
  phone: ''
})
const recipes = ref([])
const loading = ref(false)

const loadProfile = () => {
  if (userStore.user) {
    form.value = {
      nickname: userStore.user.nickname || '',
      avatar: userStore.user.avatar || '',
      bio: userStore.user.bio || '',
      email: userStore.user.email || '',
      phone: userStore.user.phone || ''
    }
  }
}

const loadRecipes = async () => {
  if (userStore.user) {
    const res = await getUserRecipes(userStore.user.id, { page: 1, size: 100 })
    recipes.value = res.records
  }
}

const handleSave = async () => {
  loading.value = true
  try {
    const user = await updateProfile(form.value)
    userStore.setUser({ ...userStore.user, ...user })
    message.success('保存成功')
  } finally {
    loading.value = false
  }
}

const handleAvatarUpload = async (file) => {
  if (file.size > 5 * 1024 * 1024) {
    message.error('图片大小不能超过 5MB')
    return
  }
  const hide = message.loading('上传中...', 0)
  try {
    const url = await uploadImage(file)
    form.value.avatar = url
    message.success('头像上传成功')
  } catch {
    message.error('上传失败')
  } finally {
    hide()
  }
}

const handleDelete = async (id) => {
  await deleteRecipe(id)
  recipes.value = recipes.value.filter(r => r.id !== id)
  message.success('删除成功')
}

onMounted(() => {
  loadProfile()
  loadRecipes()
})
</script>

<style lang="scss" scoped>
.my-profile {
  max-width: 800px;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.profile-card, .my-recipes {
  padding: 24px;
  
  h2 {
    font-size: 18px;
    font-weight: 600;
    margin-bottom: 24px;
  }
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.avatar-upload-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.avatar-btn {
  font-size: 12px;
}

.recipe-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.recipe-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px;
  background: var(--bg-color);
  border-radius: 8px;
}

.recipe-cover {
  width: 80px;
  height: 60px;
  object-fit: cover;
  border-radius: 4px;
}

.recipe-cover-empty {
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.recipe-info {
  flex: 1;
  
  h3 {
    font-size: 15px;
    margin-bottom: 4px;
  }
  
  p {
    font-size: 12px;
    color: var(--text-secondary);
  }
}
</style>
