<template>
  <div class="user-profile container" v-if="user">
    <div class="profile-header card">
      <a-avatar :src="user.avatar" :size="80">
        {{ user.nickname?.charAt(0) }}
      </a-avatar>
      <div class="profile-info">
        <h1 class="nickname">{{ user.nickname }}</h1>
        <p class="bio">{{ user.bio || '这个人很懒，什么都没写' }}</p>
        <div class="stats">
          <div class="stat-item">
            <span class="stat-value">{{ user.recipeCount }}</span>
            <span class="stat-label">菜谱</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">{{ user.followerCount }}</span>
            <span class="stat-label">粉丝</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">{{ user.followingCount }}</span>
            <span class="stat-label">关注</span>
          </div>
        </div>
      </div>
      <div class="profile-actions" v-if="userStore.user?.id !== user.id">
        <a-button
          :type="user.isFollowed ? 'default' : 'primary'"
          @click="toggleFollow"
          :loading="followLoading"
        >
          {{ user.isFollowed ? '已关注' : '关注' }}
        </a-button>
      </div>
    </div>
    
    <div class="recipes-section">
      <h2 class="section-title">Ta 的菜谱</h2>
      <div class="recipe-grid" v-if="recipes.length">
        <RecipeCard v-for="recipe in recipes" :key="recipe.id" :recipe="recipe" />
      </div>
      <div v-else class="empty-state">
        <div class="empty-icon">📝</div>
        <div class="empty-title">还没有发布菜谱</div>
        <div class="empty-desc">Ta 还没有分享任何菜谱</div>
      </div>
      
      <div class="pagination-wrap" v-if="total > 12">
        <a-pagination
          v-model:current="page"
          :total="total"
          :pageSize="12"
          @change="loadRecipes"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import { getProfile, getUserRecipes, followUser, unfollowUser } from '../api'
import { useUserStore } from '../stores/user'
import RecipeCard from '../components/RecipeCard.vue'

const route = useRoute()
const userStore = useUserStore()

const user = ref(null)
const recipes = ref([])
const page = ref(1)
const total = ref(0)
const followLoading = ref(false)

const loadProfile = async () => {
  user.value = await getProfile(route.params.id)
}

const loadRecipes = async () => {
  const res = await getUserRecipes(route.params.id, { page: page.value, size: 12 })
  recipes.value = res.records
  total.value = res.total
}

const toggleFollow = async () => {
  if (!userStore.isLoggedIn()) {
    message.warning('请先登录')
    return
  }
  
  followLoading.value = true
  try {
    if (user.value.isFollowed) {
      await unfollowUser(user.value.id)
      user.value.isFollowed = false
      user.value.followerCount--
      message.success('已取消关注')
    } else {
      await followUser(user.value.id)
      user.value.isFollowed = true
      user.value.followerCount++
      message.success('关注成功')
    }
  } finally {
    followLoading.value = false
  }
}

watch(() => route.params.id, () => {
  page.value = 1
  loadProfile()
  loadRecipes()
})

onMounted(() => {
  loadProfile()
  loadRecipes()
})
</script>

<style lang="scss" scoped>
.profile-header {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 32px;
  margin-bottom: 24px;
}

.profile-info {
  flex: 1;
}

.nickname {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 8px;
}

.bio {
  color: var(--text-secondary);
  margin-bottom: 16px;
}

.stats {
  display: flex;
  gap: 32px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 20px;
  font-weight: 600;
}

.stat-label {
  font-size: 12px;
  color: var(--text-secondary);
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 16px;
}

.recipe-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}
</style>
