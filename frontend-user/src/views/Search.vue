<template>
  <div class="search-page container">
    <div class="search-header">
      <h1>{{ isHot ? '🔥 热门菜谱' : '搜索结果' }}</h1>
      <p v-if="keyword">关键词：{{ keyword }}</p>
    </div>
    
    <div class="recipe-grid" v-if="recipes.length">
      <RecipeCard v-for="recipe in recipes" :key="recipe.id" :recipe="recipe" />
    </div>
    
    <div v-else class="empty-state">
      <div class="empty-icon">🔍</div>
      <div class="empty-title">没有找到相关菜谱</div>
      <div class="empty-desc">换个关键词试试吧</div>
    </div>
    
    <div class="pagination-wrap" v-if="total > 0">
      <a-pagination
        v-model:current="page"
        :total="total"
        :pageSize="12"
        @change="loadRecipes"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { searchRecipes, getHotRecipes } from '../api'
import RecipeCard from '../components/RecipeCard.vue'

const route = useRoute()
const keyword = ref('')
const isHot = ref(false)
const recipes = ref([])
const page = ref(1)
const total = ref(0)

const loadRecipes = async () => {
  let res
  if (isHot.value) {
    res = await getHotRecipes({ page: page.value, size: 12 })
  } else {
    if (!keyword.value) return
    res = await searchRecipes({ keyword: keyword.value, page: page.value, size: 12 })
  }
  recipes.value = res.records
  total.value = res.total
}

const syncRoute = () => {
  keyword.value = route.query.keyword || ''
  isHot.value = route.query.sort === 'hot'
  page.value = 1
  loadRecipes()
}

watch(() => [route.query.keyword, route.query.sort], syncRoute, { immediate: true })

onMounted(syncRoute)
</script>

<style lang="scss" scoped>
.search-header {
  margin-bottom: 24px;
  
  h1 {
    font-size: 24px;
    font-weight: 600;
    margin-bottom: 8px;
  }
  
  p {
    color: var(--text-secondary);
  }
}

.recipe-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  
  @media (max-width: 1024px) {
    grid-template-columns: repeat(3, 1fr);
  }
  
  @media (max-width: 768px) {
    grid-template-columns: repeat(2, 1fr);
  }
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}
</style>
