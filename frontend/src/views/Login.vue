<template>
  <div class="auth-page">
    <div class="auth-container">
      <!-- 左侧品牌 -->
      <div class="auth-brand">
        <div class="brand-content">
          <div class="brand-logo">
            <svg viewBox="0 0 60 60" width="60" height="60">
              <defs>
                <linearGradient id="authGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                  <stop offset="0%" style="stop-color:#E8734A"/>
                  <stop offset="100%" style="stop-color:#F2C94C"/>
                </linearGradient>
              </defs>
              <path d="M30 6L54 18V42L30 54L6 42V18L30 6Z" fill="url(#authGrad)" opacity="0.9"/>
              <path d="M30 15L45 22.5V37.5L30 45L15 37.5V22.5L30 15Z" fill="white" opacity="0.3"/>
              <circle cx="30" cy="30" r="5" fill="white"/>
            </svg>
          </div>
          <h1>StudyCloud</h1>
          <p>个人学习资料分享系统</p>
          <div class="brand-tags">
            <span>考公</span><span>考编</span><span>考研</span><span>就业</span>
          </div>
        </div>
      </div>

      <!-- 右侧表单 -->
      <div class="auth-form-section">
        <div class="form-wrapper">
          <h2>欢迎回来</h2>
          <p class="form-subtitle">登录你的StudyCloud账号</p>

          <el-form ref="formRef" :model="form" :rules="rules" size="large" class="auth-form">
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="用户名">
                <template #prefix><el-icon><User /></el-icon></template>
              </el-input>
            </el-form-item>

            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" placeholder="密码" show-password @keyup.enter="handleLogin">
                <template #prefix><el-icon><Lock /></el-icon></template>
              </el-input>
            </el-form-item>

            <el-form-item>
              <el-button type="primary" class="submit-btn gradient-btn" :loading="loading" @click="handleLogin" style="width:100%">
                登 录
              </el-button>
            </el-form-item>
          </el-form>

          <div class="divider"><span>或</span></div>

          <div class="social-login">
            <div class="social-btn" @click="thirdPartyLogin('wechat')">
              <el-icon :size="20"><ChatDotSquare /></el-icon>
              <span>微信登录</span>
            </div>
            <div class="social-btn" @click="thirdPartyLogin('qq')">
              <el-icon :size="20"><ChatLineSquare /></el-icon>
              <span>QQ登录</span>
            </div>
            <div class="social-btn" @click="thirdPartyLogin('github')">
              <el-icon :size="20"><Platform /></el-icon>
              <span>GitHub</span>
            </div>
          </div>

          <p class="switch-link">
            还没有账号？<router-link to="/register">立即注册</router-link>
          </p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { login, thirdPartyLogin as thirdPartyLoginApi } from '@/api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await login(form)
    userStore.setToken(res.data.token)
    userStore.setUserInfo(res.data)
    ElMessage.success('登录成功！')
    router.push('/files')
  } catch (e) {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}

async function thirdPartyLogin(type) {
  try {
    const openId = 'mock_' + Date.now()
    const res = await thirdPartyLoginApi({ type, openId, nickname: type + '_用户' })
    userStore.setToken(res.data.token)
    userStore.setUserInfo(res.data)
    ElMessage.success('登录成功！')
    router.push('/files')
  } catch (e) {}
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-primary);
  padding: 24px;
}
.auth-container {
  display: flex;
  width: 100%;
  max-width: 960px;
  min-height: 580px;
  background: var(--bg-card);
  border-radius: var(--radius-xl);
  border: 1px solid var(--border-color);
  overflow: hidden;
  box-shadow: var(--shadow-lg);
}
.auth-brand {
  flex: 1;
  background: linear-gradient(135deg, rgba(232,115,74,0.15) 0%, rgba(242,201,76,0.1) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px;
}
.brand-content {
  text-align: center;
}
.brand-logo { margin-bottom: 20px; }
.brand-content h1 {
  font-size: 28px;
  font-weight: 800;
  margin-bottom: 8px;
}
.brand-content > p {
  color: var(--text-secondary);
  font-size: 14px;
  margin-bottom: 20px;
}
.brand-tags {
  display: flex;
  gap: 8px;
  justify-content: center;
}
.brand-tags span {
  padding: 4px 12px;
  background: rgba(232,115,74,0.15);
  border-radius: 50px;
  font-size: 12px;
  color: var(--primary-light);
}
.auth-form-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px;
}
.form-wrapper {
  width: 100%;
  max-width: 360px;
}
.form-wrapper h2 {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 4px;
}
.form-subtitle {
  color: var(--text-secondary);
  font-size: 14px;
  margin-bottom: 28px;
}
.submit-btn {
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 4px;
}
.divider {
  display: flex;
  align-items: center;
  margin: 24px 0;
  color: var(--text-muted);
  font-size: 13px;
}
.divider::before, .divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: var(--border-color);
}
.divider span { padding: 0 16px; }
.social-login {
  display: flex;
  gap: 12px;
}
.social-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 10px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  cursor: pointer;
  font-size: 13px;
  color: var(--text-secondary);
  transition: all 0.3s;
}
.social-btn:hover {
  border-color: var(--primary);
  color: var(--text-primary);
  background: rgba(232,115,74,0.1);
}
.switch-link {
  text-align: center;
  margin-top: 24px;
  font-size: 14px;
  color: var(--text-secondary);
}

@media (max-width: 768px) {
  .auth-brand { display: none; }
  .auth-container { max-width: 420px; }
}
</style>
