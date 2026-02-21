<template>
  <div class="auth-page">
    <div class="auth-card card">
      <div class="auth-header">
        <h1>🍳 美食菜谱</h1>
        <p>创建新账号</p>
      </div>
      
      <a-form
        :model="form"
        @finish="handleRegister"
        layout="vertical"
      >
        <a-form-item
          name="username"
          :rules="[
            { required: true, message: '请输入用户名' },
            { min: 3, max: 20, message: '用户名长度3-20个字符' }
          ]"
        >
          <a-input
            v-model:value="form.username"
            placeholder="用户名"
            size="large"
            :prefix="h(UserOutlined)"
          />
        </a-form-item>
        
        <a-form-item
          name="nickname"
        >
          <a-input
            v-model:value="form.nickname"
            placeholder="昵称（选填）"
            size="large"
            :prefix="h(SmileOutlined)"
          />
        </a-form-item>
        
        <a-form-item
          name="password"
          :rules="[
            { required: true, message: '请输入密码' },
            { min: 6, max: 20, message: '密码长度6-20个字符' }
          ]"
        >
          <a-input-password
            v-model:value="form.password"
            placeholder="密码"
            size="large"
            :prefix="h(LockOutlined)"
          />
        </a-form-item>
        
        <a-form-item>
          <a-button
            type="primary"
            html-type="submit"
            size="large"
            block
            :loading="loading"
          >
            注册
          </a-button>
        </a-form-item>
      </a-form>
      
      <div class="auth-footer">
        已有账号？<router-link to="/login">立即登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, h } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { UserOutlined, LockOutlined, SmileOutlined } from '@ant-design/icons-vue'
import { register } from '../api'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()

const form = ref({
  username: '',
  nickname: '',
  password: ''
})
const loading = ref(false)

const handleRegister = async () => {
  loading.value = true
  try {
    const res = await register(form.value)
    userStore.setToken(res.token)
    userStore.setUser(res.user)
    message.success('注册成功')
    router.push('/')
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-color);
  padding: 24px;
}

.auth-card {
  width: 100%;
  max-width: 400px;
  padding: 40px;
}

.auth-header {
  text-align: center;
  margin-bottom: 32px;
  
  h1 {
    font-size: 28px;
    margin-bottom: 8px;
  }
  
  p {
    color: var(--text-secondary);
  }
}

.auth-footer {
  text-align: center;
  color: var(--text-secondary);
  
  a {
    color: var(--primary-color);
  }
}
</style>
