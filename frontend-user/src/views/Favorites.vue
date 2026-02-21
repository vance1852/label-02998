<template>
  <div class="favorites-page container">
    <div class="page-header">
      <h1>❤️ 我的收藏</h1>
    </div>
    
    <div class="recipe-grid" v-if="recipes.length">
      <RecipeCard v-for="recipe in recipes" :key="recipe.id" :recipe="recipe" />
    </div>
    
    <div v-else class="empty-state">
      <div class="empty-icon">💝</div>
      <div class="empty-title">还没有收藏任何菜谱</div>
      <div class="empty-desc">去首页逛逛，发现你喜欢的美食吧</div>
      <a-button type="primary" @click="$router.push('/')">去逛逛</a-button>
    </div>
    
    <div class="pagination-wrap" v-if="total > 0">
      <a-pagination
        v-model:current="page"
        :total="total"
        :pageSize="12"
        @change="loadFavorites"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getFavorites } from '../api'
import RecipeCard from '../components/RecipeCard.vue'

const recipes = ref([])
const page = ref(1)
const total = ref(0)

const loadFavorites = async () => {
  const res = await getFavorites({ page: page.value, size: 12 })
  recipes.value = res.records
  total.value = res.total
}

onMounted(loadFavorites)
</script>

<style lang="scss" scoped>
.page-header {
  margin-bottom: 24px;
  
  h1 {
    font-size: 24px;
    font-weight: 600;
  }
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
