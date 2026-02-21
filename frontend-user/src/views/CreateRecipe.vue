<template>
  <div class="create-recipe container">
    <div class="page-header">
      <h1>{{ isEdit ? '编辑菜谱' : '发布菜谱' }}</h1>
    </div>

    <div class="form-card card">
      <a-form :model="form" layout="vertical" @finish="handleSubmit">
        <a-form-item label="菜谱标题" name="title" :rules="[{ required: true, message: '请输入标题' }]">
          <a-input v-model:value="form.title" placeholder="给你的菜谱起个名字" />
        </a-form-item>

        <a-form-item label="分类" name="categoryId" :rules="[{ required: true, message: '请选择分类' }]">
          <a-select v-model:value="form.categoryId" placeholder="选择分类">
            <a-select-option v-for="cat in categories" :key="cat.id" :value="cat.id">
              {{ cat.icon }} {{ cat.name }}
            </a-select-option>
          </a-select>
        </a-form-item>

        <a-form-item label="封面图片">
          <div class="cover-upload">
            <div v-if="form.coverImage" class="cover-preview">
              <img :src="form.coverImage" alt="封面" />
              <div class="cover-mask" @click="form.coverImage = ''">
                <DeleteOutlined style="font-size: 20px" />
                <span>移除封面</span>
              </div>
            </div>
            <a-upload
              v-else
              :showUploadList="false"
              :customRequest="(info) => handleUpload(info.file, 'cover')"
              accept="image/*"
              class="cover-uploader"
            >
              <div class="upload-trigger">
                <div class="upload-icon">
                  <CameraOutlined />
                </div>
                <span class="upload-text">点击上传封面图片</span>
                <span class="upload-hint">建议尺寸 800×500，支持 JPG / PNG，最大 5MB</span>
              </div>
            </a-upload>
          </div>
        </a-form-item>

        <a-form-item label="简介">
          <a-textarea v-model:value="form.description" placeholder="介绍一下这道菜" :rows="3" />
        </a-form-item>

        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="难度">
              <a-select v-model:value="form.difficulty">
                <a-select-option value="简单">简单</a-select-option>
                <a-select-option value="中等">中等</a-select-option>
                <a-select-option value="困难">困难</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="烹饪时间（分钟）">
              <a-input-number v-model:value="form.cookTime" :min="1" style="width: 100%" />
            </a-form-item>
          </a-col>
        </a-row>

        <a-divider>食材清单</a-divider>

        <div class="ingredients-list">
          <div v-for="(ing, index) in form.ingredients" :key="index" class="ingredient-row">
            <a-input v-model:value="ing.name" placeholder="食材名称" style="flex: 1" />
            <a-input v-model:value="ing.amount" placeholder="用量" style="width: 120px" />
            <a-button type="text" danger @click="removeIngredient(index)">
              <DeleteOutlined />
            </a-button>
          </div>
          <a-button type="dashed" block @click="addIngredient">
            <PlusOutlined /> 添加食材
          </a-button>
        </div>

        <a-divider>烹饪步骤</a-divider>

        <div class="steps-list">
          <div v-for="(step, index) in form.steps" :key="index" class="step-row">
            <div class="step-number">{{ index + 1 }}</div>
            <div class="step-inputs">
              <a-textarea v-model:value="step.description" placeholder="描述这一步骤" :rows="2" />
              <div class="step-img-area">
                <div v-if="step.image" class="step-img-preview">
                  <img :src="step.image" alt="步骤图" />
                  <span class="step-img-remove" @click="step.image = ''"><DeleteOutlined /></span>
                </div>
                <a-upload
                  v-else
                  :showUploadList="false"
                  :customRequest="(info) => handleUpload(info.file, 'step', index)"
                  accept="image/*"
                >
                  <a-button size="small"><CameraOutlined /> 步骤图片</a-button>
                </a-upload>
              </div>
            </div>
            <a-button type="text" danger @click="removeStep(index)">
              <DeleteOutlined />
            </a-button>
          </div>
          <a-button type="dashed" block @click="addStep">
            <PlusOutlined /> 添加步骤
          </a-button>
        </div>

        <a-form-item style="margin-top: 24px">
          <a-button type="primary" html-type="submit" size="large" :loading="loading">
            {{ isEdit ? '保存修改' : '发布菜谱' }}
          </a-button>
        </a-form-item>
      </a-form>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { PlusOutlined, DeleteOutlined, CameraOutlined } from '@ant-design/icons-vue'
import { getCategories, getRecipe, createRecipe, updateRecipe, uploadImage } from '../api'

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => route.name === 'EditRecipe')
const categories = ref([])
const loading = ref(false)

const form = ref({
  title: '',
  categoryId: null,
  coverImage: '',
  description: '',
  difficulty: '简单',
  cookTime: 30,
  ingredients: [{ name: '', amount: '' }],
  steps: [{ description: '', image: '' }]
})

const handleUpload = async (file, type, index) => {
  if (file.size > 5 * 1024 * 1024) {
    message.error('图片大小不能超过 5MB')
    return
  }
  const hide = message.loading('上传中...', 0)
  try {
    const url = await uploadImage(file)
    if (type === 'cover') {
      form.value.coverImage = url
    } else if (type === 'step') {
      form.value.steps[index].image = url
    }
    message.success('上传成功')
  } catch {
    message.error('上传失败')
  } finally {
    hide()
  }
}

const addIngredient = () => {
  form.value.ingredients.push({ name: '', amount: '' })
}
const removeIngredient = (index) => {
  if (form.value.ingredients.length > 1) form.value.ingredients.splice(index, 1)
}
const addStep = () => {
  form.value.steps.push({ description: '', image: '' })
}
const removeStep = (index) => {
  if (form.value.steps.length > 1) form.value.steps.splice(index, 1)
}

const handleSubmit = async () => {
  const data = {
    ...form.value,
    ingredients: form.value.ingredients.filter(i => i.name),
    steps: form.value.steps.filter(s => s.description)
  }
  if (data.ingredients.length === 0) { message.warning('请至少添加一个食材'); return }
  if (data.steps.length === 0) { message.warning('请至少添加一个步骤'); return }

  loading.value = true
  try {
    if (isEdit.value) {
      await updateRecipe(route.params.id, data)
      message.success('修改成功')
      router.push(`/recipe/${route.params.id}`)
    } else {
      const recipe = await createRecipe(data)
      message.success('发布成功')
      router.push(`/recipe/${recipe.id}`)
    }
  } finally {
    loading.value = false
  }
}

const loadRecipe = async () => {
  if (isEdit.value && route.params.id) {
    const recipe = await getRecipe(route.params.id)
    form.value = {
      title: recipe.title,
      categoryId: recipe.categoryId,
      coverImage: recipe.coverImage,
      description: recipe.description,
      difficulty: recipe.difficulty,
      cookTime: recipe.cookTime,
      ingredients: recipe.ingredients?.length ? recipe.ingredients : [{ name: '', amount: '' }],
      steps: recipe.steps?.length ? recipe.steps : [{ description: '', image: '' }]
    }
  }
}

onMounted(async () => {
  categories.value = await getCategories()
  loadRecipe()
})
</script>

<style lang="scss" scoped>
.create-recipe {
  max-width: 800px;
}
.page-header {
  margin-bottom: 24px;
  h1 { font-size: 24px; font-weight: 600; }
}
.form-card { padding: 32px; }

/* 封面上传 */
.cover-upload {
  width: 100%;
  max-width: 480px;
}
.cover-uploader {
  display: block;
  width: 100%;
}
.cover-uploader :deep(.ant-upload) {
  display: block;
  width: 100%;
}
.cover-preview {
  position: relative;
  width: 100%;
  aspect-ratio: 16/10;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
  img { width: 100%; height: 100%; object-fit: cover; }
}
.cover-mask {
  position: absolute;
  inset: 0;
  background: rgba(0,0,0,0.45);
  color: #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 14px;
  opacity: 0;
  cursor: pointer;
  transition: opacity 0.25s;
  &:hover { opacity: 1; }
}
.upload-trigger {
  width: 100%;
  aspect-ratio: 16/10;
  border: 2px dashed #d9d9d9;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  cursor: pointer;
  background: #fafafa;
  transition: all 0.25s;
  &:hover {
    border-color: var(--primary-color);
    background: rgba(255, 107, 53, 0.04);
    .upload-icon { color: var(--primary-color); background: rgba(255, 107, 53, 0.1); }
    .upload-text { color: var(--primary-color); }
  }
}
.upload-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  color: #999;
  transition: all 0.25s;
}
.upload-text {
  font-size: 15px;
  color: #666;
  font-weight: 500;
  transition: color 0.25s;
}
.upload-hint {
  font-size: 12px;
  color: #bbb;
}

/* 步骤图片 */
.step-img-area {
  margin-top: 4px;
}
.step-img-preview {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  img { width: 80px; height: 60px; object-fit: cover; border-radius: 4px; }
}
.step-img-remove {
  cursor: pointer;
  color: #ff4d4f;
  &:hover { color: #cf1322; }
}

.ingredients-list, .steps-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.ingredient-row {
  display: flex;
  gap: 12px;
  align-items: center;
}
.step-row {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}
.step-number {
  width: 28px;
  height: 28px;
  background: var(--primary-color);
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  flex-shrink: 0;
}
.step-inputs {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
</style>
