<template>
  <div class="share-page">
    <div class="page-header">
      <h2><el-icon><Share /></el-icon> 我的分享</h2>
      <p>管理你创建的所有分享链接</p>
    </div>

    <div v-loading="loading">
      <div v-if="shares.length === 0 && !loading" class="empty-state">
        <el-icon :size="64" color="#4A3B2E"><Share /></el-icon>
        <p>还没有创建分享</p>
        <span>去<router-link to="/files">文件管理</router-link>中右键分享文件</span>
      </div>

      <div class="share-list">
        <div v-for="share in shares" :key="share.id" class="share-card glass-card">
          <div class="share-info">
            <div class="share-code">
              <el-tag type="primary">{{ share.shareCode }}</el-tag>
            </div>
            <div class="share-details">
              <p class="share-file-name">{{ share.fileName || '文件' + share.fileId }}</p>
              <p class="share-meta">
                <span>提取码: <strong>{{ share.extractCode }}</strong></span>
                <span>浏览: {{ share.viewCount }}</span>
                <span>下载: {{ share.downloadCount }}</span>
              </p>
              <p class="share-expire">
                过期时间: {{ share.expireTime || '永久有效' }}
              </p>
            </div>
          </div>
          <div class="share-actions">
            <el-button size="small" @click="copyLink(share)">
              <el-icon><CopyDocument /></el-icon> 复制链接
            </el-button>
            <el-button size="small" type="danger" @click="handleCancel(share.id)">
              <el-icon><Close /></el-icon> 取消分享
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { myShareList, cancelShare } from '@/api/share'
import { ElMessage, ElMessageBox } from 'element-plus'

const shares = ref([])
const loading = ref(false)

onMounted(loadShares)

async function loadShares() {
  loading.value = true
  try {
    const res = await myShareList()
    shares.value = res.data || []
  } catch (e) {} finally { loading.value = false }
}

async function handleCancel(shareId) {
  try {
    await ElMessageBox.confirm('确定取消该分享吗？', '确认取消', { type: 'warning' })
    await cancelShare(shareId)
    ElMessage.success('已取消分享')
    loadShares()
  } catch (e) {}
}

function copyLink(share) {
  const link = window.location.origin + share.shareUrl + '\n提取码: ' + share.extractCode
  navigator.clipboard.writeText(link)
  ElMessage.success('已复制分享链接和提取码')
}
</script>

<style scoped>
.share-page { max-width: 900px; margin: 0 auto; }
.page-header { margin-bottom: 28px; }
.page-header h2 {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 24px;
  font-weight: 700;
}
.page-header p { color: var(--text-secondary); font-size: 14px; margin-top: 6px; }

.share-list { display: flex; flex-direction: column; gap: 12px; }
.share-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
}
.share-info { display: flex; align-items: center; gap: 16px; }
.share-file-name { font-size: 15px; font-weight: 600; margin-bottom: 6px; }
.share-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: var(--text-secondary);
}
.share-meta strong { color: var(--accent); }
.share-expire { font-size: 12px; color: var(--text-muted); margin-top: 4px; }
.share-actions { display: flex; gap: 8px; }

.empty-state { text-align: center; padding: 80px 0; color: var(--text-muted); }
.empty-state p { font-size: 18px; margin: 16px 0 8px; }
</style>
