<template>
  <div class="home-page">
    <!-- 英雄区域 -->
    <section class="hero" data-animate="fade-up">
      <div class="hero-bg">
        <div class="orb orb-1"></div>
        <div class="orb orb-2"></div>
        <div class="orb orb-3"></div>
        <div class="grid-pattern"></div>
      </div>
      <div class="hero-content">
        <div class="hero-badge animate__animated animate__fadeInDown">
          <span class="badge-dot"></span>
          专为大学生打造的学习资料分享平台
        </div>
        <h1 class="hero-title animate__animated animate__fadeInUp">
          你的学习资料<br/>
          <span class="gradient-text">云端知识库</span>
        </h1>
        <p class="hero-desc animate__animated animate__fadeInUp animate__delay-1s">
          支持考公·考编·考研·就业等学习资料上传、分享、在线预览。<br/>
          分片上传、断点续传、秒传，让资料管理更高效。
        </p>
        <div class="hero-actions animate__animated animate__fadeInUp animate__delay-2s">
          <router-link v-if="!userStore.isLoggedIn" to="/register" class="hero-btn-primary gradient-btn">
            免费开始使用
            <el-icon><ArrowRight /></el-icon>
          </router-link>
          <router-link v-else to="/files" class="hero-btn-primary gradient-btn">
            进入我的文件
            <el-icon><ArrowRight /></el-icon>
          </router-link>
          <router-link to="/files" class="hero-btn-secondary">
            浏览公开资料
          </router-link>
        </div>

        <!-- 上传限制提示 -->
        <div class="limit-tags">
          <div class="limit-tag">
            <el-icon><User /></el-icon>
            <span>游客上传限制: <strong>500MB</strong></span>
          </div>
          <div class="limit-tag login-tag">
            <el-icon><UserFilled /></el-icon>
            <span>登录用户限制: <strong>5GB</strong></span>
          </div>
        </div>
      </div>
    </section>

    <!-- 功能特色 -->
    <section class="features" data-animate="fade-up">
      <h2 class="section-title">强大功能 <span class="gradient-text">一站俱全</span></h2>
      <p class="section-desc">为大学生量身定制的学习资料管理体验</p>

      <div class="feature-grid">
        <div class="feature-card glass-card" v-for="(feat, i) in features" :key="i">
          <div class="feature-icon" :style="{ background: feat.gradient }">
            <el-icon :size="28"><component :is="feat.icon" /></el-icon>
          </div>
          <h3>{{ feat.title }}</h3>
          <p>{{ feat.desc }}</p>
        </div>
      </div>
    </section>

    <!-- 支持格式 -->
    <section class="formats" data-animate="fade-up">
      <h2 class="section-title">全格式<span class="gradient-text">在线预览</span></h2>
      <div class="format-list">
        <div class="format-item" v-for="fmt in formats" :key="fmt.name">
          <div class="format-icon" :style="{ background: fmt.color }">
            <el-icon :size="24"><component :is="fmt.icon" /></el-icon>
          </div>
          <span>{{ fmt.name }}</span>
        </div>
      </div>
    </section>

    <!-- CTA区域 -->
    <section class="cta" data-animate="fade-up">
      <div class="cta-card glass-card">
        <h2>准备好管理你的学习资料了吗？</h2>
        <p>支持考公、考编、考研、就业等各方向资料，随时随地在线预览</p>
        <router-link v-if="!userStore.isLoggedIn" to="/register" class="gradient-btn cta-btn">
          立即注册，免费使用
        </router-link>
      </div>
    </section>
  </div>
</template>

<script setup>
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const features = [
  { icon: 'Upload', title: '分片上传', desc: '支持超大文件分片上传，5MB每片，断点续传不丢失进度', gradient: 'linear-gradient(135deg, #E8734A, #F4A460)' },
  { icon: 'Lightning', title: '秒传功能', desc: '相同文件智能识别，无需重复上传，节省时间和存储空间', gradient: 'linear-gradient(135deg, #F2C94C, #F8D979)' },
  { icon: 'View', title: '在线预览', desc: '支持文本、图片、视频、音频、Office文档、PDF等格式在线预览', gradient: 'linear-gradient(135deg, #ED8936, #F4A460)' },
  { icon: 'Share', title: '文件分享', desc: '生成分享链接和提取码，轻松与同学分享学习资料', gradient: 'linear-gradient(135deg, #E07060, #E8734A)' },
  { icon: 'Folder', title: '目录管理', desc: '新建文件夹、重命名、移动文件，灵活组织你的资料库', gradient: 'linear-gradient(135deg, #F4A460, #E8734A)' },
  { icon: 'Delete', title: '回收站', desc: '30天内可还原误删文件，彻底删除释放存储空间', gradient: 'linear-gradient(135deg, #E07060, #D4652F)' }
]

const formats = [
  { name: 'TXT/MD', icon: 'Document', color: 'linear-gradient(135deg, #E8734A, #F4A460)' },
  { name: 'JPG/PNG/GIF', icon: 'Picture', color: 'linear-gradient(135deg, #ED8936, #F4A460)' },
  { name: 'MP4/MKV', icon: 'VideoCamera', color: 'linear-gradient(135deg, #E07060, #E8734A)' },
  { name: 'MP3/WAV', icon: 'Headset', color: 'linear-gradient(135deg, #F2C94C, #F8D979)' },
  { name: 'Word/Excel', icon: 'Grid', color: 'linear-gradient(135deg, #D4652F, #E8734A)' },
  { name: 'PPT/PDF', icon: 'DataAnalysis', color: 'linear-gradient(135deg, #E07060, #D4652F)' }
]
</script>

<style scoped>
.home-page { max-width: 1200px; margin: 0 auto; }

/* Hero */
.hero {
  position: relative;
  padding: 80px 0 60px;
  text-align: center;
  overflow: hidden;
}
.hero-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
}
.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.3;
}
.orb-1 { width: 400px; height: 400px; background: #E8734A; top: -100px; left: -100px; }
.orb-2 { width: 300px; height: 300px; background: #F2C94C; bottom: -50px; right: -50px; }
.orb-3 { width: 250px; height: 250px; background: #ED8936; top: 50%; right: 10%; }
.grid-pattern {
  position: absolute;
  inset: 0;
  background-image: radial-gradient(circle, rgba(232,115,74,0.1) 1px, transparent 1px);
  background-size: 30px 30px;
}
.hero-content {
  position: relative;
  z-index: 1;
}
.hero-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 20px;
  background: rgba(232, 115, 74, 0.15);
  border: 1px solid rgba(232, 115, 74, 0.3);
  border-radius: 50px;
  font-size: 14px;
  color: var(--primary-light);
  margin-bottom: 24px;
}
.badge-dot {
  width: 8px; height: 8px;
  border-radius: 50%;
  background: var(--accent);
  animation: pulse 2s infinite;
}
@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.5; transform: scale(1.5); }
}
.hero-title {
  font-size: 56px;
  font-weight: 800;
  line-height: 1.2;
  margin-bottom: 20px;
  letter-spacing: -1px;
}
.hero-desc {
  font-size: 18px;
  color: var(--text-secondary);
  line-height: 1.8;
  margin-bottom: 36px;
}
.hero-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-bottom: 36px;
}
.hero-btn-primary {
  padding: 14px 32px;
  border-radius: 50px;
  font-size: 16px;
  font-weight: 600;
  text-decoration: none;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}
.hero-btn-secondary {
  padding: 14px 32px;
  border-radius: 50px;
  font-size: 16px;
  font-weight: 500;
  text-decoration: none;
  color: var(--text-primary);
  border: 1px solid var(--border-color);
  transition: all 0.3s;
}
.hero-btn-secondary:hover {
  border-color: var(--primary);
  background: rgba(232, 115, 74, 0.1);
}

.limit-tags {
  display: flex;
  justify-content: center;
  gap: 16px;
}
.limit-tag {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 16px;
  background: rgba(255,255,255,0.03);
  border: 1px solid var(--border-color);
  border-radius: 50px;
  font-size: 13px;
  color: var(--text-muted);
}
.limit-tag strong {
  color: var(--warning);
}
.limit-tag.login-tag strong {
  color: var(--accent);
}

/* Features */
.features {
  padding: 60px 0;
}
.section-title {
  font-size: 36px;
  font-weight: 700;
  text-align: center;
  margin-bottom: 12px;
}
.section-desc {
  text-align: center;
  color: var(--text-secondary);
  font-size: 16px;
  margin-bottom: 48px;
}
.feature-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}
.feature-card {
  padding: 32px;
  text-align: center;
  transition: all 0.4s;
}
.feature-card:hover {
  transform: translateY(-6px);
}
.feature-icon {
  width: 60px; height: 60px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  color: white;
}
.feature-card h3 {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
}
.feature-card p {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.6;
}

/* Formats */
.formats {
  padding: 60px 0;
}
.format-list {
  display: flex;
  justify-content: center;
  gap: 20px;
  flex-wrap: wrap;
}
.format-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}
.format-icon {
  width: 56px; height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}
.format-item span {
  font-size: 13px;
  color: var(--text-secondary);
}

/* CTA */
.cta {
  padding: 60px 0 40px;
}
.cta-card {
  padding: 60px;
  text-align: center;
}
.cta-card h2 {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 12px;
}
.cta-card p {
  font-size: 16px;
  color: var(--text-secondary);
  margin-bottom: 28px;
}
.cta-btn {
  display: inline-block;
  padding: 14px 40px;
  border-radius: 50px;
  font-size: 16px;
  font-weight: 600;
  text-decoration: none;
}

@media (max-width: 768px) {
  .hero-title { font-size: 32px; }
  .feature-grid { grid-template-columns: 1fr; }
  .hero-actions { flex-direction: column; align-items: center; }
  .limit-tags { flex-direction: column; align-items: center; }
  .cta-card { padding: 32px 24px; }
}
</style>
