<template>
  <div class="login-page">
    <!-- 动态背景粒子 -->
    <div class="bg-particles">
      <span v-for="i in 20" :key="i" class="particle" />
    </div>

    <div class="login-container">
      <!-- 左侧品牌区 -->
      <div class="brand-panel">
        <div class="brand-content">
          <div class="brand-icon">🍳</div>
          <h1>菜谱管理后台</h1>
          <p class="brand-desc">高效管理菜谱内容、用户数据与平台运营</p>
          <div class="brand-features">
            <div class="feature-item">
              <span class="feature-dot" />
              <span>菜谱内容审核与管理</span>
            </div>
            <div class="feature-item">
              <span class="feature-dot" />
              <span>用户数据统计分析</span>
            </div>
            <div class="feature-item">
              <span class="feature-dot" />
              <span>分类与标签体系维护</span>
            </div>
          </div>
        </div>
        <div class="brand-footer">© 2026 菜谱平台</div>
      </div>

      <!-- 右侧登录区 -->
      <div class="login-panel">
        <div class="login-inner">
          <div class="login-header">
            <h2>欢迎回来</h2>
            <p>请登录管理员账号以继续</p>
          </div>

          <a-form :model="form" @finish="handleLogin" layout="vertical" class="login-form">
            <a-form-item name="username" :rules="[{ required: true, message: '请输入用户名' }]">
              <a-input
                v-model:value="form.username"
                placeholder="管理员用户名"
                size="large"
                class="custom-input"
              >
                <template #prefix>
                  <UserOutlined class="input-icon" />
                </template>
              </a-input>
            </a-form-item>

            <a-form-item name="password" :rules="[{ required: true, message: '请输入密码' }]">
              <a-input-password
                v-model:value="form.password"
                placeholder="登录密码"
                size="large"
                class="custom-input"
              >
                <template #prefix>
                  <LockOutlined class="input-icon" />
                </template>
              </a-input-password>
            </a-form-item>

            <a-form-item>
              <a-button
                type="primary"
                html-type="submit"
                size="large"
                block
                :loading="loading"
                class="login-btn"
              >
                <template #icon><LoginOutlined /></template>
                登 录
              </a-button>
            </a-form-item>
          </a-form>

          <div class="login-footer">
            <span class="security-badge">
              <SafetyCertificateOutlined /> 安全加密连接
            </span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  UserOutlined,
  LockOutlined,
  LoginOutlined,
  SafetyCertificateOutlined
} from '@ant-design/icons-vue'
import { adminLogin } from '../api'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const form = ref({ username: '', password: '' })
const loading = ref(false)

const handleLogin = async () => {
  loading.value = true
  try {
    const res = await adminLogin(form.value)
    userStore.setToken(res.token)
    userStore.setUser(res.user)
    message.success('登录成功')
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #0f172a;
  position: relative;
  overflow: hidden;
}

/* ── 动态背景粒子 ── */
.bg-particles {
  position: absolute;
  inset: 0;
  overflow: hidden;
  z-index: 0;
}

.particle {
  position: absolute;
  width: 6px;
  height: 6px;
  background: rgba(255, 107, 53, 0.3);
  border-radius: 50%;
  animation: float-up linear infinite;

  &:nth-child(1)  { left: 5%;  width: 4px; height: 4px; animation-duration: 10s; animation-delay: -2s; opacity: 0.25; }
  &:nth-child(2)  { left: 12%; width: 6px; height: 6px; animation-duration: 14s; animation-delay: -5s; opacity: 0.3; }
  &:nth-child(3)  { left: 20%; width: 3px; height: 3px; animation-duration: 9s;  animation-delay: -1s; opacity: 0.2; }
  &:nth-child(4)  { left: 28%; width: 5px; height: 5px; animation-duration: 16s; animation-delay: -8s; opacity: 0.35; }
  &:nth-child(5)  { left: 35%; width: 7px; height: 7px; animation-duration: 11s; animation-delay: -3s; opacity: 0.2; }
  &:nth-child(6)  { left: 42%; width: 4px; height: 4px; animation-duration: 18s; animation-delay: -6s; opacity: 0.4; }
  &:nth-child(7)  { left: 50%; width: 6px; height: 6px; animation-duration: 12s; animation-delay: -9s; opacity: 0.25; }
  &:nth-child(8)  { left: 58%; width: 3px; height: 3px; animation-duration: 15s; animation-delay: -4s; opacity: 0.3; }
  &:nth-child(9)  { left: 65%; width: 5px; height: 5px; animation-duration: 10s; animation-delay: -7s; opacity: 0.2; }
  &:nth-child(10) { left: 72%; width: 8px; height: 8px; animation-duration: 19s; animation-delay: -2s; opacity: 0.35; }
  &:nth-child(11) { left: 78%; width: 4px; height: 4px; animation-duration: 13s; animation-delay: -5s; opacity: 0.25; }
  &:nth-child(12) { left: 85%; width: 6px; height: 6px; animation-duration: 17s; animation-delay: -1s; opacity: 0.3; }
  &:nth-child(13) { left: 90%; width: 3px; height: 3px; animation-duration: 11s; animation-delay: -8s; opacity: 0.2; }
  &:nth-child(14) { left: 95%; width: 5px; height: 5px; animation-duration: 14s; animation-delay: -3s; opacity: 0.4; }
  &:nth-child(15) { left: 8%;  width: 7px; height: 7px; animation-duration: 16s; animation-delay: -6s; opacity: 0.2; }
  &:nth-child(16) { left: 32%; width: 4px; height: 4px; animation-duration: 9s;  animation-delay: -9s; opacity: 0.35; }
  &:nth-child(17) { left: 48%; width: 5px; height: 5px; animation-duration: 18s; animation-delay: -4s; opacity: 0.25; }
  &:nth-child(18) { left: 62%; width: 3px; height: 3px; animation-duration: 12s; animation-delay: -7s; opacity: 0.3; }
  &:nth-child(19) { left: 75%; width: 6px; height: 6px; animation-duration: 15s; animation-delay: -2s; opacity: 0.2; }
  &:nth-child(20) { left: 88%; width: 4px; height: 4px; animation-duration: 10s; animation-delay: -5s; opacity: 0.35; }
}

@keyframes float-up {
  0% {
    transform: translateY(100vh) scale(0);
    opacity: 0;
  }
  10% {
    opacity: 1;
  }
  90% {
    opacity: 1;
  }
  100% {
    transform: translateY(-10vh) scale(1);
    opacity: 0;
  }
}

/* ── 主容器 ── */
.login-container {
  position: relative;
  z-index: 1;
  display: flex;
  width: 880px;
  min-height: 520px;
  border-radius: 20px;
  overflow: hidden;
  box-shadow:
    0 25px 60px rgba(0, 0, 0, 0.4),
    0 0 0 1px rgba(255, 255, 255, 0.05);
  animation: card-in 0.6s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes card-in {
  from {
    opacity: 0;
    transform: translateY(30px) scale(0.96);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

/* ── 左侧品牌区 ── */
.brand-panel {
  flex: 1;
  background: linear-gradient(160deg, #ff6b35 0%, #e84520 50%, #c7301a 100%);
  padding: 48px 40px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: -60%;
    right: -40%;
    width: 100%;
    height: 200%;
    background: radial-gradient(circle, rgba(255, 255, 255, 0.08) 0%, transparent 60%);
    pointer-events: none;
  }

  &::after {
    content: '';
    position: absolute;
    bottom: -20%;
    left: -20%;
    width: 80%;
    height: 80%;
    background: radial-gradient(circle, rgba(0, 0, 0, 0.1) 0%, transparent 60%);
    pointer-events: none;
  }
}

.brand-content {
  position: relative;
  z-index: 1;
}

.brand-icon {
  font-size: 48px;
  margin-bottom: 20px;
  filter: drop-shadow(0 4px 12px rgba(0, 0, 0, 0.2));
  animation: icon-bounce 2s ease-in-out infinite;
}

@keyframes icon-bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-6px); }
}

.brand-panel h1 {
  font-size: 28px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 12px;
  letter-spacing: 1px;
}

.brand-desc {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.6;
  margin-bottom: 36px;
}

.brand-features {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 10px;
  color: rgba(255, 255, 255, 0.9);
  font-size: 13px;
}

.feature-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.7);
  flex-shrink: 0;
}

.brand-footer {
  position: relative;
  z-index: 1;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

/* ── 右侧登录区 ── */
.login-panel {
  flex: 1;
  background: #1e293b;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px 44px;
}

.login-inner {
  width: 100%;
  max-width: 320px;
}

.login-header {
  margin-bottom: 36px;

  h2 {
    font-size: 24px;
    font-weight: 700;
    color: #f1f5f9;
    margin-bottom: 8px;
  }

  p {
    font-size: 14px;
    color: #94a3b8;
  }
}

/* ── 表单样式覆盖 ── */
.login-form {
  :deep(.ant-form-item) {
    margin-bottom: 24px;
  }

  :deep(.ant-form-item-label > label) {
    color: #cbd5e1;
  }

  /* 校验错误文字 */
  :deep(.ant-form-item-explain-error) {
    color: #fb923c;
    font-size: 12px;
    margin-top: 6px;
  }

  /* 错误状态边框 */
  :deep(.ant-form-item-has-error .ant-input-affix-wrapper),
  :deep(.ant-form-item-has-error .ant-input) {
    border-color: #fb923c !important;
  }

  /* ── 独立 input（用户名框） ── */
  :deep(.ant-input:not(.ant-input-affix-wrapper > .ant-input)) {
    background: #0f172a !important;
    border: 1.5px solid #334155 !important;
    border-radius: 10px !important;
    color: #f1f5f9 !important;
    height: 48px;
    padding: 0 14px;
    transition: border-color 0.25s, box-shadow 0.25s;
  }

  :deep(.ant-input:not(.ant-input-affix-wrapper > .ant-input)):hover {
    border-color: #ff6b35 !important;
  }

  :deep(.ant-input:not(.ant-input-affix-wrapper > .ant-input)):focus {
    border-color: #ff6b35 !important;
    box-shadow: 0 0 0 3px rgba(255, 107, 53, 0.12) !important;
    outline: none !important;
  }

  /* ── affix-wrapper 外壳（密码框） ── */
  :deep(.ant-input-affix-wrapper) {
    background: #0f172a !important;
    border: 1.5px solid #334155 !important;
    border-radius: 10px !important;
    height: 48px;
    padding: 0 14px;
    transition: border-color 0.25s, box-shadow 0.25s;
  }

  :deep(.ant-input-affix-wrapper:hover) {
    border-color: #ff6b35 !important;
  }

  :deep(.ant-input-affix-wrapper-focused) {
    border-color: #ff6b35 !important;
    box-shadow: 0 0 0 3px rgba(255, 107, 53, 0.12) !important;
  }

  /* ── affix-wrapper 内部 input（继承透明背景，去掉自身边框） ── */
  :deep(.ant-input-affix-wrapper > .ant-input) {
    background: transparent !important;
    border: none !important;
    box-shadow: none !important;
    outline: none !important;
    color: #f1f5f9 !important;
    height: 100%;
    padding: 0;
  }

  /* placeholder */
  :deep(.ant-input::placeholder) {
    color: #475569 !important;
  }

  /* 密码眼睛图标 */
  :deep(.ant-input-suffix) {
    color: #64748b !important;
    cursor: pointer;
  }

  :deep(.ant-input-suffix:hover) {
    color: #94a3b8 !important;
  }

  .input-icon {
    color: #64748b;
    font-size: 16px;
    margin-right: 6px;
  }
}

.login-btn {
  height: 48px !important;
  border-radius: 10px !important;
  font-size: 16px !important;
  font-weight: 600 !important;
  letter-spacing: 4px;
  background: linear-gradient(135deg, #ff6b35 0%, #e84520 100%) !important;
  border: none !important;
  box-shadow: 0 4px 16px rgba(255, 107, 53, 0.35) !important;
  transition: all 0.3s ease !important;

  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 6px 24px rgba(255, 107, 53, 0.45) !important;
  }

  &:active {
    transform: translateY(0);
  }
}

.login-footer {
  margin-top: 28px;
  text-align: center;
}

.security-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #475569;
}

/* ── 响应式 ── */
@media (max-width: 768px) {
  .login-container {
    flex-direction: column;
    width: 92vw;
    min-height: auto;
  }

  .brand-panel {
    padding: 32px 28px;

    h1 { font-size: 22px; }
  }

  .brand-features { display: none; }

  .login-panel {
    padding: 32px 28px;
  }
}
</style>
