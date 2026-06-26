<template>
  <div class="share-view-page">
    <div class="share-view-card glass-card" v-if="shareInfo && !verified">
      <div class="share-icon-wrap">
        <div class="share-icon-circle">
          <el-icon :size="48"><Share /></el-icon>
        </div>
      </div>
      <h2>你收到了一份学习资料</h2>
      <p class="share-desc">{{ shareInfo.fileName || '文件分享' }}</p>
      <p class="share-meta">
        浏览 {{ shareInfo.viewCount }} 次 · 下载 {{ shareInfo.downloadCount }} 次
      </p>

      <div class="extract-section" v-if="shareInfo.extractCode">
        <p>需要提取码才能访问</p>
        <div class="extract-input">
          <el-input v-model="extractCode" placeholder="请输入提取码" size="large" maxlength="4" @keyup.enter="handleVerify" />
          <el-button type="primary" class="gradient-btn" size="large" @click="handleVerify" :loading="verifying">
            验证
          </el-button>
        </div>
      </div>

      <div v-else class="no-extract">
        <el-button type="primary" class="gradient-btn" size="large" @click="verified = true">
          查看文件
        </el-button>
      </div>
    </div>

    <div class="share-view-card glass-card" v-if="verified">
      <div class="share-success">
        <div class="share-icon-circle success">
          <el-icon :size="48"><Check /></el-icon>
        </div>
        <h2>验证成功</h2>
        <div class="file-info-box">
          <p><strong>文件名:</strong> {{ shareInfo.fileName }}</p>
          <p><strong>分享者:</strong> {{ shareInfo.userId }}</p>
          <p v-if="shareInfo.fileSize"><strong>大小:</strong> {{ formatSize(shareInfo.fileSize) }}</p>
        </div>
        <div class="action-btns">
          <el-button type="primary" size="large" @click="handlePreview" :loading="loadingAction">
            <el-icon><View /></el-icon> 在线预览
          </el-button>
          <el-button size="large" @click="handleDownload" :loading="loadingAction">
            <el-icon><Download /></el-icon> 下载文件
          </el-button>
        </div>
      </div>
    </div>

    <div v-if="errorMsg" class="error-card glass-card">
      <el-icon :size="48" color="#E07060"><WarningFilled /></el-icon>
      <p>{{ errorMsg }}</p>
      <router-link to="/">返回首页</router-link>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getShareByCode, verifyExtractCode } from '@/api/share'
import { previewFile, downloadFile } from '@/api/file'
import { ElMessage } from 'element-plus'

const route = useRoute()
const shareInfo = ref(null)
const extractCode = ref('')
const verified = ref(false)
const verifying = ref(false)
const loadingAction = ref(false)
const errorMsg = ref('')

onMounted(async () => {
  const code = route.params.code
  if (!code) {
    errorMsg.value = '无效的分享链接'
    return
  }
  try {
    const res = await getShareByCode(code)
    shareInfo.value = res.data
    if (!res.data.extractCode) {
      verified.value = true
    }
  } catch (e) {
    errorMsg.value = '分享不存在或已过期'
  }
})

async function handleVerify() {
  if (!extractCode.value.trim()) {
    ElMessage.warning('请输入提取码')
    return
  }
  verifying.value = true
  try {
    await verifyExtractCode({ shareCode: route.params.code, extractCode: extractCode.value })
    verified.value = true
  } catch (e) {} finally { verifying.value = false }
}

async function handlePreview() {
  loadingAction.value = true
  try {
    const res = await previewFile(shareInfo.value.fileId)
    window.open(res.data, '_blank')
  } catch (e) {} finally { loadingAction.value = false }
}

async function handleDownload() {
  loadingAction.value = true
  try {
    const res = await downloadFile(shareInfo.value.fileId)
    window.open(res.data, '_blank')
  } catch (e) {} finally { loadingAction.value = false }
}

function formatSize(size) {
  if (!size) return '0 B'
  if (size < 1024) return size + ' B'
  if (size < 1048576) return (size / 1024).toFixed(1) + ' KB'
  if (size < 1073741824) return (size / 1048576).toFixed(1) + ' MB'
  return (size / 1073741824).toFixed(2) + ' GB'
}
</script>

<style scoped>
.share-view-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-primary);
  padding: 24px;
}
.share-view-card {
  width: 100%;
  max-width: 480px;
  padding: 48px;
  text-align: center;
}
.share-icon-wrap { margin-bottom: 20px; }
.share-icon-circle {
  width: 88px; height: 88px;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(232,115,74,0.2), rgba(242,201,76,0.2));
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: var(--primary-light);
}
.share-icon-circle.success { color: var(--success); background: rgba(104,184,122,0.15); }
h2 { font-size: 22px; font-weight: 700; margin-bottom: 8px; }
.share-desc { color: var(--text-secondary); font-size: 15px; }
.share-meta { color: var(--text-muted); font-size: 13px; margin-top: 8px; }
.extract-section { margin-top: 28px; }
.extract-section > p { color: var(--text-secondary); font-size: 14px; margin-bottom: 12px; }
.extract-input {
  display: flex;
  gap: 10px;
  max-width: 280px;
  margin: 0 auto;
}
.file-info-box {
  text-align: left;
  background: rgba(232,115,74,0.05);
  border-radius: var(--radius-sm);
  padding: 16px;
  margin: 20px 0;
}
.file-info-box p { margin-bottom: 6px; font-size: 14px; color: var(--text-secondary); }
.file-info-box strong { color: var(--text-primary); }
.action-btns { display: flex; gap: 12px; justify-content: center; margin-top: 20px; }

.error-card {
  padding: 48px;
  text-align: center;
  max-width: 420px;
}
.error-card p { margin: 16px 0; color: var(--text-secondary); font-size: 16px; }
</style>
