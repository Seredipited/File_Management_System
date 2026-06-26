<template>
  <div class="auth-page">
    <div class="auth-container">
      <div class="auth-form-section">
        <div class="form-wrapper">
          <h2>创建账号</h2>
          <p class="form-subtitle">注册StudyCloud，开始管理你的学习资料</p>

          <el-form ref="formRef" :model="form" :rules="rules" size="large" class="auth-form">
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="用户名（3-20位）">
                <template #prefix><el-icon><User /></el-icon></template>
              </el-input>
            </el-form-item>

            <el-form-item prop="nickname">
              <el-input v-model="form.nickname" placeholder="昵称（选填）">
                <template #prefix><el-icon><Postcard /></el-icon></template>
              </el-input>
            </el-form-item>

            <el-form-item prop="email">
              <el-input v-model="form.email" placeholder="邮箱（选填）">
                <template #prefix><el-icon><Message /></el-icon></template>
              </el-input>
            </el-form-item>

            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" placeholder="密码（6-20位）" show-password>
                <template #prefix><el-icon><Lock /></el-icon></template>
              </el-input>
            </el-form-item>

            <el-form-item prop="confirmPassword">
              <el-input v-model="form.confirmPassword" type="password" placeholder="确认密码" show-password @keyup.enter="handleRegister">
                <template #prefix><el-icon><Lock /></el-icon></template>
              </el-input>
            </el-form-item>

            <el-form-item>
              <el-button type="primary" class="submit-btn gradient-btn" :loading="loading" @click="handleRegister" style="width:100%">
                注 册
              </el-button>
            </el-form-item>
          </el-form>

          <p class="switch-link">
            已有账号？<router-link to="/login">立即登录</router-link>
          </p>

          <!-- 注册权益 -->
          <div class="register-benefits">
            <div class="benefit-item">
              <el-icon><Check /></el-icon>
              <span>注册即享 <strong>5GB</strong> 免费存储空间</span>
            </div>
            <div class="benefit-item">
              <el-icon><Check /></el-icon>
              <span>支持单文件最大 <strong>5GB</strong> 上传</span>
            </div>
            <div class="benefit-item">
              <el-icon><Check /></el-icon>
              <span>全格式文件在线预览</span>
            </div>
          </div>
        </div>
      </div>

      <div class="auth-brand">
        <div class="brand-content">
          <div class="brand-logo">
            <svg viewBox="0 0 60 60" width="60" height="60">
              <defs>
                <linearGradient id="regGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                  <stop offset="0%" style="stop-color:#E8734A"/>
                  <stop offset="100%" style="stop-color:#F2C94C"/>
                </linearGradient>
              </defs>
              <path d="M30 6L54 18V42L30 54L6 42V18L30 6Z" fill="url(#regGrad)" opacity="0.9"/>
              <path d="M30 15L45 22.5V37.5L30 45L15 37.5V22.5L30 15Z" fill="white" opacity="0.3"/>
              <circle cx="30" cy="30" r="5" fill="white"/>
            </svg>
          </div>
          <h1>加入我们</h1>
          <p>与万千大学生一起<br/>高效管理学习资料</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { register } from '@/api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  nickname: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const validatePass = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度3-20位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validatePass, trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}

async function handleRegister() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await register({
      username: form.username,
      password: form.password,
      nickname: form.nickname || form.username,
      email: form.email || undefined
    })
    if (res && res.code === 200) {
      userStore.setToken(res.data.token)
      userStore.setUserInfo(res.data)
      ElMessage.success('注册成功！已自动登录')
      router.push('/files')
    }
  } catch (e) {
    console.error('注册失败:', e)
  } finally { loading.value = false }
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
  min-height: 620px;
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
.brand-content { text-align: center; }
.brand-logo { margin-bottom: 20px; }
.brand-content h1 { font-size: 28px; font-weight: 800; margin-bottom: 8px; }
.brand-content > p { color: var(--text-secondary); font-size: 15px; line-height: 1.8; }
.auth-form-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px;
}
.form-wrapper { width: 100%; max-width: 360px; }
.form-wrapper h2 { font-size: 28px; font-weight: 700; margin-bottom: 4px; }
.form-subtitle { color: var(--text-secondary); font-size: 14px; margin-bottom: 24px; }
.submit-btn { height: 48px; font-size: 16px; font-weight: 600; letter-spacing: 4px; }
.switch-link { text-align: center; margin-top: 20px; font-size: 14px; color: var(--text-secondary); }
.register-benefits {
  margin-top: 24px;
  padding: 16px;
  background: rgba(232,115,74,0.05);
  border-radius: var(--radius-sm);
  border: 1px solid rgba(232,115,74,0.15);
}
.benefit-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 0;
  font-size: 13px;
  color: var(--text-secondary);
}
.benefit-item .el-icon { color: var(--accent); }
.benefit-item strong { color: var(--primary-light); }
@media (max-width: 768px) {
  .auth-brand { display: none; }
  .auth-container { max-width: 420px; }
}
</style>
