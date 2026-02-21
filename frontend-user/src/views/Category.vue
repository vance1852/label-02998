<template>
  <div class="category-page container">
    <div class="page-header">
      <h1>{{ category?.icon }} {{ category?.name }}</h1>
      <p>共 {{ total }} 个菜谱</p>
    </div>
    
    <div class="recipe-grid" v-if="recipes.length">
      <RecipeCard v-for="recipe in recipes" :key="recipe.id" :recipe="recipe" />
    </div>
    
    <div v-else class="empty-state">
      <div class="empty-icon">📂</div>
      <div class="empty-title">该分类暂无菜谱</div>
      <div class="empty-desc">快来发布第一道菜谱吧</div>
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
import { getCategories, getCategoryRecipes } from '../api'
import RecipeCard from '../components/RecipeCard.vue'

const route = useRoute()
const category = ref(null)
const recipes = ref([])
const page = ref(1)
const total = ref(0)

const loadCategory = async () => {
  const categories = await getCategories()
  category.value = categories.find(c => c.id == route.params.id)
}

const loadRecipes = async () => {
  const res = await getCategoryRecipes(route.params.id, {
    page: page.value,
    size: 12
  })
  recipes.value = res.records
  total.value = res.total
}

watch(() => route.params.id, () => {
  page.value = 1
  loadCategory()
  loadRecipes()
})

onMounted(() => {
  loadCategory()
  loadRecipes()
})
</script>

<style lang="scss" scoped>
.page-header {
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
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}
</style>
