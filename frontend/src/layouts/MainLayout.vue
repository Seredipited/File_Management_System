<template>
  <div class="main-layout">
    <!-- 顶部导航 -->
    <header class="navbar">
      <div class="nav-inner">
        <router-link to="/" class="logo">
          <div class="logo-icon">
            <svg viewBox="0 0 40 40" width="40" height="40">
              <defs>
                <linearGradient id="logoGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                  <stop offset="0%" style="stop-color:#E8734A"/>
                  <stop offset="100%" style="stop-color:#F2C94C"/>
                </linearGradient>
              </defs>
              <path d="M20 4L36 12V28L20 36L4 28V12L20 4Z" fill="url(#logoGrad)" opacity="0.9"/>
              <path d="M20 10L30 15V25L20 30L10 25V15L20 10Z" fill="white" opacity="0.3"/>
              <circle cx="20" cy="20" r="3" fill="white"/>
            </svg>
          </div>
          <span class="logo-text">Study<span class="accent">Cloud</span></span>
        </router-link>

        <nav class="nav-links">
          <router-link to="/files" class="nav-link" active-class="active">
            <el-icon><FolderOpened /></el-icon>
            <span>我的文件</span>
          </router-link>
          <router-link to="/share" class="nav-link" active-class="active">
            <el-icon><Share /></el-icon>
            <span>我的分享</span>
          </router-link>
          <router-link to="/recycle" class="nav-link" active-class="active">
            <el-icon><Delete /></el-icon>
            <span>回收站</span>
          </router-link>
          <router-link v-if="userStore.isAdmin" to="/admin" class="nav-link admin-link" active-class="active">
            <el-icon><Setting /></el-icon>
            <span>管理后台</span>
          </router-link>
        </nav>

        <div class="nav-right">
          <!-- 空间使用 -->
          <div v-if="userStore.isLoggedIn" class="space-info">
            <div class="space-bar">
              <div class="space-used" :style="{ width: spacePercent + '%' }"></div>
            </div>
            <span class="space-text">{{ formatSize(userStore.usedSpace) }} / {{ formatSize(userStore.totalSpace) }}</span>
          </div>

          <!-- 用户菜单 -->
          <template v-if="userStore.isLoggedIn">
            <el-dropdown trigger="click">
              <div class="user-avatar">
                <el-avatar :size="36" :style="{ background: 'var(--gradient-1)' }">
                  {{ userStore.username.charAt(0).toUpperCase() }}
                </el-avatar>
                <span class="username">{{ userStore.username }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item disabled>
                    <div class="user-info-drop">
                      <strong>{{ userStore.userInfo?.nickname || userStore.username }}</strong>
                      <span>{{ userStore.userInfo?.email || '' }}</span>
                    </div>
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">
                    <el-icon><SwitchButton /></el-icon> 退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <router-link to="/login" class="btn-login">登录</router-link>
            <router-link to="/register" class="btn-register gradient-btn">免费注册</router-link>
          </template>
        </div>
      </div>
    </header>

    <!-- 主内容 -->
    <main class="main-content">
      <router-view />
    </main>

    <!-- 底部 -->
    <footer class="footer">
      <p>© 2026 StudyCloud - 个人学习资料分享系统 | 考公·考编·考研·就业</p>
    </footer>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const spacePercent = computed(() => {
  if (!userStore.totalSpace || userStore.totalSpace === 0) return 0
  return Math.min((userStore.usedSpace / userStore.totalSpace) * 100, 100)
})

function formatSize(size) {
  if (!size) return '0 B'
  if (size < 1024) return size + ' B'
  if (size < 1048576) return (size / 1024).toFixed(1) + ' KB'
  if (size < 1073741824) return (size / 1048576).toFixed(1) + ' MB'
  return (size / 1073741824).toFixed(2) + ' GB'
}

function handleLogout() {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}
</script>

<style scoped>
.main-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.navbar {
  position: sticky;
  top: 0;
  z-index: 1000;
  background: rgba(26, 20, 16, 0.85);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(232, 115, 74, 0.15);
}

.nav-inner {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  height: 64px;
  display: flex;
  align-items: center;
  gap: 32px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
}
.logo-icon {
  display: flex;
  align-items: center;
}
.logo-text {
  font-size: 22px;
  font-weight: 800;
  color: var(--text-primary);
  letter-spacing: -0.5px;
}
.logo-text .accent {
  background: var(--gradient-1);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.nav-links {
  display: flex;
  gap: 4px;
  flex: 1;
}
.nav-link {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: var(--radius-sm);
  color: var(--text-secondary);
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s;
}
.nav-link:hover {
  color: var(--text-primary);
  background: rgba(232, 115, 74, 0.1);
}
.nav-link.active {
  color: var(--primary-light);
  background: rgba(232, 115, 74, 0.15);
}
.nav-link.admin-link {
  border: 1px dashed rgba(232, 115, 74, 0.3);
}
.nav-link.admin-link:hover {
  border-color: rgba(232, 115, 74, 0.6);
}

.nav-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.space-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
}
.space-bar {
  width: 100px;
  height: 4px;
  background: var(--bg-secondary);
  border-radius: 2px;
  overflow: hidden;
}
.space-used {
  height: 100%;
  background: var(--gradient-1);
  border-radius: 2px;
  transition: width 0.5s;
}
.space-text {
  font-size: 11px;
  color: var(--text-muted);
}

.user-avatar {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: var(--radius-sm);
  transition: background 0.3s;
}
.user-avatar:hover {
  background: rgba(232, 115, 74, 0.1);
}
.username {
  font-size: 14px;
  color: var(--text-primary);
  font-weight: 500;
}

.user-info-drop {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 4px 0;
}
.user-info-drop span {
  font-size: 12px;
  color: var(--text-muted);
}

.btn-login {
  padding: 8px 20px;
  border-radius: var(--radius-sm);
  color: var(--text-primary);
  font-size: 14px;
  font-weight: 500;
  text-decoration: none;
  transition: all 0.3s;
}
.btn-login:hover {
  background: rgba(255, 255, 255, 0.05);
}

.btn-register {
  padding: 8px 20px;
  border-radius: var(--radius-sm);
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
}

.main-content {
  flex: 1;
  max-width: 1400px;
  width: 100%;
  margin: 0 auto;
  padding: 24px;
}

.footer {
  text-align: center;
  padding: 24px;
  color: var(--text-muted);
  font-size: 13px;
  border-top: 1px solid var(--border-color);
}

@media (max-width: 768px) {
  .nav-links { display: none; }
  .space-info { display: none; }
}
</style>
