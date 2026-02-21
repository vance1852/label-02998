<template>
  <div class="home container">
    <!-- 分类导航 -->
    <section class="categories card">
      <div class="category-list">
        <div
          v-for="cat in categories"
          :key="cat.id"
          class="category-item"
          :class="{ active: selectedCategory === cat.id }"
          @click="selectCategory(cat.id)"
        >
          <span class="cat-icon">{{ cat.icon }}</span>
          <span class="cat-name">{{ cat.name }}</span>
        </div>
      </div>
    </section>

    <!-- 热门菜谱 -->
    <section class="section">
      <div class="section-header">
        <h2 class="section-title">🔥 热门菜谱</h2>
        <router-link to="/search?sort=hot" class="more-link">查看更多</router-link>
      </div>
      <div class="recipe-grid" v-if="hotRecipes.length">
        <RecipeCard v-for="recipe in hotRecipes" :key="recipe.id" :recipe="recipe" />
      </div>
      <div v-else class="empty-state" style="padding: 32px">
        <div class="empty-icon">🔥</div>
        <div class="empty-title">暂无热门菜谱</div>
      </div>
    </section>

    <!-- 最新菜谱 -->
    <section class="section">
      <div class="section-header">
        <h2 class="section-title">✨ 最新菜谱</h2>
      </div>
      <div class="recipe-grid" v-if="recipes.length">
        <RecipeCard v-for="recipe in recipes" :key="recipe.id" :recipe="recipe" />
      </div>
      <div v-else class="empty-state" style="padding: 32px">
        <div class="empty-icon">✨</div>
        <div class="empty-title">暂无菜谱</div>
        <div class="empty-desc">快来发布第一道菜谱吧</div>
      </div>
      <div class="pagination-wrap">
        <a-pagination
          v-model:current="page"
          :total="total"
          :pageSize="12"
          @change="loadRecipes"
          show-less-items
        />
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCategories, getRecipes, getHotRecipes } from '../api'
import RecipeCard from '../components/RecipeCard.vue'

const categories = ref([])
const hotRecipes = ref([])
const recipes = ref([])
const selectedCategory = ref(null)
const page = ref(1)
const total = ref(0)

const loadCategories = async () => {
  categories.value = await getCategories()
}

const loadHotRecipes = async () => {
  const res = await getHotRecipes({ page: 1, size: 4 })
  hotRecipes.value = res.records
}

const loadRecipes = async () => {
  const res = await getRecipes({
    page: page.value,
    size: 12,
    categoryId: selectedCategory.value
  })
  recipes.value = res.records
  total.value = res.total
}

const selectCategory = (id) => {
  selectedCategory.value = selectedCategory.value === id ? null : id
  page.value = 1
  loadRecipes()
}

onMounted(() => {
  loadCategories()
  loadHotRecipes()
  loadRecipes()
})
</script>

<style lang="scss" scoped>
.categories {
  padding: 16px 24px;
  margin-bottom: 24px;
}

.category-list {
  display: flex;
  gap: 16px;
  overflow-x: auto;
  
  &::-webkit-scrollbar {
    display: none;
  }
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  white-space: nowrap;
  
  &:hover {
    background: rgba(255, 107, 53, 0.1);
  }
  
  &.active {
    background: var(--primary-color);
    color: white;
  }
  
  .cat-icon {
    font-size: 24px;
  }
  
  .cat-name {
    font-size: 13px;
  }
}

.section {
  margin-bottom: 32px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
}

.more-link {
  color: var(--primary-color);
  font-size: 14px;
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
