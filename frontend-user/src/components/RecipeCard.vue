<template>
  <router-link :to="`/recipe/${recipe.id}`" class="recipe-card card">
    <div class="cover">
      <img v-if="recipe.coverImage" :src="recipe.coverImage" :alt="recipe.title" />
      <div v-else class="cover-empty">🍳</div>
      <div class="stats">
        <span><EyeOutlined /> {{ recipe.viewCount }}</span>
        <span><HeartOutlined /> {{ recipe.favoriteCount }}</span>
        <span class="rating" v-if="recipe.ratingAvg > 0"><StarFilled /> {{ recipe.ratingAvg }}</span>
      </div>
    </div>
    <div class="content">
      <h3 class="title">{{ recipe.title }}</h3>
      <div class="meta">
        <div class="author" v-if="recipe.author">
          <a-avatar :src="recipe.author.avatar" :size="20">
            {{ recipe.author.nickname?.charAt(0) }}
          </a-avatar>
          <span>{{ recipe.author.nickname }}</span>
        </div>
        <div class="info">
          <span v-if="recipe.difficulty">{{ recipe.difficulty }}</span>
          <span v-if="recipe.cookTime">{{ recipe.cookTime }}分钟</span>
        </div>
      </div>
    </div>
  </router-link>
</template>

<script setup>
import { EyeOutlined, HeartOutlined, StarFilled } from '@ant-design/icons-vue'

defineProps({
  recipe: {
    type: Object,
    required: true
  }
})
</script>

<style lang="scss" scoped>
.recipe-card {
  display: block;
  overflow: hidden;
  transition: transform 0.3s;
  
  &:hover {
    transform: translateY(-4px);
    
    .cover img {
      transform: scale(1.05);
    }
  }
}

.cover {
  position: relative;
  aspect-ratio: 4/3;
  overflow: hidden;
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 0.3s;
  }
  
  .stats {
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    padding: 8px 12px;
    background: linear-gradient(transparent, rgba(0, 0, 0, 0.6));
    display: flex;
    gap: 12px;
    color: white;
    font-size: 12px;
  }

  .rating {
    color: #faad14;
  }
}

.cover-empty {
  width: 100%;
  height: 100%;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40px;
}

.content {
  padding: 12px;
}

.title {
  font-size: 15px;
  font-weight: 500;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: var(--text-secondary);
}

.author {
  display: flex;
  align-items: center;
  gap: 6px;
}

.info {
  display: flex;
  gap: 8px;
}
</style>
