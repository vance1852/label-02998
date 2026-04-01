<template>
  <div class="recipe-detail container" v-if="recipe">
    <div class="main-content">
      <!-- 头部信息 -->
      <div class="header card">
        <div class="cover">
          <img v-if="recipe.coverImage" :src="recipe.coverImage" :alt="recipe.title" />
          <div v-else class="cover-empty">🍳</div>
        </div>
        <div class="info">
          <h1 class="title">{{ recipe.title }}</h1>
          <p class="desc">{{ recipe.description }}</p>
          
          <div class="meta-row">
            <span class="meta-item"><ClockCircleOutlined /> {{ recipe.cookTime }}分钟</span>
            <span class="meta-item"><FireOutlined /> {{ recipe.difficulty }}</span>
            <span class="meta-item"><EyeOutlined /> {{ recipe.viewCount }}浏览</span>
            <span class="meta-item"><HeartOutlined /> {{ recipe.favoriteCount }}收藏</span>
            <span class="meta-item">
              <StarFilled style="color: #faad14" /> 
              {{ recipe.ratingAvg || 0 }}分 ({{ recipe.ratingCount }}人评价)
            </span>
          </div>
          
          <div class="actions">
            <a-button
              type="primary"
              :icon="h(recipe.isFavorited ? HeartFilled : HeartOutlined)"
              @click="toggleFavorite"
              :loading="favoriteLoading"
            >
              {{ recipe.isFavorited ? '已收藏' : '收藏' }}
            </a-button>
            
            <div class="rating-wrapper" v-if="userStore.isLoggedIn()">
              <span class="rating-label">给这道菜评分：</span>
              <span class="stars">
                <StarFilled
                  v-for="i in 5"
                  :key="i"
                  :class="{ active: currentRating >= i, interactive: true }"
                  @mouseenter="hoverRating = i"
                  @mouseleave="hoverRating = 0"
                  @click="handleRating(i)"
                />
              </span>
              <span class="rating-tip" v-if="recipe.userRating">您已打{{ recipe.userRating }}星</span>
            </div>
            <div class="rating-wrapper" v-else>
              <router-link to="/login" class="login-tip-link">登录后评分</router-link>
            </div>
          </div>
          
          <div class="author-info" v-if="recipe.author">
            <router-link :to="`/user/${recipe.author.id}`" class="author-link">
              <a-avatar :src="recipe.author.avatar" :size="40">
                {{ recipe.author.nickname?.charAt(0) }}
              </a-avatar>
              <div class="author-text">
                <span class="author-name">{{ recipe.author.nickname }}</span>
                <span class="author-bio">{{ recipe.author.bio || '这个人很懒，什么都没写' }}</span>
              </div>
            </router-link>
          </div>
        </div>
      </div>

      <!-- 食材 -->
      <div class="section card">
        <h2 class="section-title">🥬 食材清单</h2>
        <div class="ingredients">
          <div v-for="ing in recipe.ingredients" :key="ing.id" class="ingredient-item">
            <span class="ing-name">{{ ing.name }}</span>
            <span class="ing-amount">{{ ing.amount }}</span>
          </div>
        </div>
      </div>

      <!-- 步骤 -->
      <div class="section card">
        <h2 class="section-title">👨‍🍳 烹饪步骤</h2>
        <div class="steps">
          <div v-for="step in recipe.steps" :key="step.id" class="step-item">
            <div class="step-number">{{ step.stepNumber }}</div>
            <div class="step-content">
              <p class="step-desc">{{ step.description }}</p>
              <img v-if="step.image" :src="step.image" class="step-image" />
            </div>
          </div>
        </div>
      </div>

      <!-- 评论 -->
      <div class="section card">
        <h2 class="section-title">💬 评论 ({{ recipe.commentCount }})</h2>
        
        <div class="comment-form" v-if="userStore.isLoggedIn()">
          <a-textarea
            v-model:value="commentContent"
            placeholder="说说你的看法..."
            :rows="3"
          />
          <a-button type="primary" @click="submitComment" :loading="commentLoading">
            发表评论
          </a-button>
        </div>
        <div class="login-tip" v-else>
          <router-link to="/login">登录</router-link> 后发表评论
        </div>
        
        <div class="comment-list">
          <div v-for="comment in comments" :key="comment.id" class="comment-item">
            <a-avatar :src="comment.user?.avatar" :size="36">
              {{ comment.user?.nickname?.charAt(0) }}
            </a-avatar>
            <div class="comment-content">
              <div class="comment-header">
                <span class="comment-author">{{ comment.user?.nickname }}</span>
                <span class="comment-time">{{ formatTime(comment.createdAt) }}</span>
              </div>
              <p class="comment-text">{{ comment.content }}</p>
            </div>
          </div>
          
          <a-empty v-if="comments.length === 0" description="暂无评论，快来抢沙发 🛋️" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, h, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  ClockCircleOutlined,
  FireOutlined,
  EyeOutlined,
  HeartOutlined,
  HeartFilled,
  StarFilled
} from '@ant-design/icons-vue'
import { getRecipe, addFavorite, removeFavorite, getComments, createComment, submitRating as submitRatingApi } from '../api'
import { useUserStore } from '../stores/user'

const route = useRoute()
const userStore = useUserStore()

const recipe = ref(null)
const comments = ref([])
const commentContent = ref('')
const favoriteLoading = ref(false)
const commentLoading = ref(false)
const hoverRating = ref(0)
const ratingLoading = ref(false)

const currentRating = computed(() => {
  return hoverRating.value || recipe.value?.userRating || 0
})

const loadRecipe = async () => {
  recipe.value = await getRecipe(route.params.id)
}

const loadComments = async () => {
  const res = await getComments(route.params.id, { page: 1, size: 20 })
  comments.value = res.records
}

const toggleFavorite = async () => {
  if (!userStore.isLoggedIn()) {
    message.warning('请先登录')
    return
  }
  
  favoriteLoading.value = true
  try {
    if (recipe.value.isFavorited) {
      await removeFavorite(recipe.value.id)
      recipe.value.isFavorited = false
      recipe.value.favoriteCount--
      message.success('已取消收藏')
    } else {
      await addFavorite(recipe.value.id)
      recipe.value.isFavorited = true
      recipe.value.favoriteCount++
      message.success('收藏成功')
    }
  } finally {
    favoriteLoading.value = false
  }
}

const submitComment = async () => {
  if (!commentContent.value.trim()) {
    message.warning('请输入评论内容')
    return
  }
  
  commentLoading.value = true
  try {
    const comment = await createComment({
      recipeId: recipe.value.id,
      content: commentContent.value
    })
    comments.value.unshift(comment)
    commentContent.value = ''
    recipe.value.commentCount++
    message.success('评论成功')
  } finally {
    commentLoading.value = false
  }
}

const handleRating = async (score) => {
  if (ratingLoading.value) return
  
  ratingLoading.value = true
  try {
    await submitRatingApi(recipe.value.id, score)
    recipe.value.userRating = score
    
    await loadRecipe()
    message.success('评分成功')
  } finally {
    ratingLoading.value = false
  }
}

const formatTime = (time) => {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}

onMounted(() => {
  loadRecipe()
  loadComments()
})
</script>

<style lang="scss" scoped>
.recipe-detail {
  max-width: 800px;
}

.header {
  display: flex;
  gap: 24px;
  padding: 24px;
  margin-bottom: 24px;
  
  @media (max-width: 768px) {
    flex-direction: column;
  }
}

.cover {
  width: 300px;
  flex-shrink: 0;
  
  img {
    width: 100%;
    border-radius: 8px;
  }
  
  @media (max-width: 768px) {
    width: 100%;
  }
}

.cover-empty {
  width: 100%;
  aspect-ratio: 4/3;
  background: #f5f5f5;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 48px;
}

.info {
  flex: 1;
}

.title {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 12px;
}

.desc {
  color: var(--text-secondary);
  margin-bottom: 16px;
}

.meta-row {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 16px;
  
  .meta-item {
    color: var(--text-secondary);
    font-size: 14px;
  }
}

.actions {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 24px;
  flex-wrap: wrap;
}

.rating-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
}

.rating-label {
  font-size: 14px;
  color: var(--text-secondary);
}

.stars {
  display: flex;
  gap: 2px;
}

.stars :deep(.anticon) {
  font-size: 20px;
  color: #d9d9d9;
  transition: all 0.2s;
  
  &.active {
    color: #faad14;
  }
  
  &.interactive {
    cursor: pointer;
    
    &:hover {
      transform: scale(1.1);
    }
  }
}

.rating-tip {
  font-size: 12px;
  color: var(--text-secondary);
  margin-left: 4px;
}

.login-tip-link {
  color: var(--primary-color);
  font-size: 14px;
}

.author-info {
  padding-top: 16px;
  border-top: 1px solid var(--border-color);
}

.author-link {
  display: flex;
  align-items: center;
  gap: 12px;
}

.author-text {
  display: flex;
  flex-direction: column;
}

.author-name {
  font-weight: 500;
}

.author-bio {
  font-size: 12px;
  color: var(--text-secondary);
}

.section {
  padding: 24px;
  margin-bottom: 24px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 20px;
}

.ingredients {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.ingredient-item {
  display: flex;
  justify-content: space-between;
  padding: 12px;
  background: var(--bg-color);
  border-radius: 6px;
  
  .ing-amount {
    color: var(--text-secondary);
  }
}

.steps {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.step-item {
  display: flex;
  gap: 16px;
}

.step-number {
  width: 32px;
  height: 32px;
  background: var(--primary-color);
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  flex-shrink: 0;
}

.step-content {
  flex: 1;
}

.step-desc {
  margin-bottom: 12px;
  line-height: 1.8;
}

.step-image {
  max-width: 100%;
  border-radius: 8px;
}

.comment-form {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 24px;
  
  .ant-btn {
    align-self: flex-end;
  }
}

.login-tip {
  text-align: center;
  padding: 20px;
  background: var(--bg-color);
  border-radius: 8px;
  margin-bottom: 24px;
  
  a {
    color: var(--primary-color);
  }
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.comment-item {
  display: flex;
  gap: 12px;
}

.comment-content {
  flex: 1;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
}

.comment-author {
  font-weight: 500;
}

.comment-time {
  font-size: 12px;
  color: var(--text-secondary);
}

.comment-text {
  color: var(--text-secondary);
}
</style>
