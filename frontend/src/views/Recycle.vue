<template>
  <div class="recycle-page">
    <div class="page-header">
      <h2><el-icon><Delete /></el-icon> 回收站</h2>
      <p>文件删除后保留30天，可在此期间还原</p>
    </div>

    <div v-loading="loading">
      <div v-if="files.length === 0 && !loading" class="empty-state">
        <el-icon :size="64" color="#4A3B2E"><Delete /></el-icon>
        <p>回收站为空</p>
      </div>

      <div class="recycle-list">
        <div v-for="file in files" :key="file.id" class="recycle-card glass-card">
          <div class="file-info">
            <el-icon :size="28" color="#8B7355"><Document /></el-icon>
            <div class="file-detail">
              <p class="file-name">{{ file.fileName }}</p>
              <p class="file-meta">
                {{ file.fileSizeStr }} · 删除于 {{ file.updateTime }}
              </p>
            </div>
          </div>
          <div class="actions">
            <el-button size="small" type="primary" @click="handleRestore(file.id)">
              <el-icon><RefreshRight /></el-icon> 还原
            </el-button>
            <el-button size="small" type="danger" @click="handlePermanentDelete(file.id)">
              <el-icon><DeleteFilled /></el-icon> 彻底删除
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { recycleList, restoreFile, permanentDelete } from '@/api/file'
import { ElMessage, ElMessageBox } from 'element-plus'

const files = ref([])
const loading = ref(false)

onMounted(loadRecycle)

async function loadRecycle() {
  loading.value = true
  try {
    const res = await recycleList()
    files.value = res.data || []
  } catch (e) {} finally { loading.value = false }
}

async function handleRestore(fileId) {
  try {
    await restoreFile(fileId)
    ElMessage.success('文件已还原')
    loadRecycle()
  } catch (e) {}
}

async function handlePermanentDelete(fileId) {
  try {
    await ElMessageBox.confirm('彻底删除后无法恢复，确定吗？', '危险操作', {
      type: 'error', confirmButtonClass: 'el-button--danger'
    })
    await permanentDelete(fileId)
    ElMessage.success('文件已彻底删除')
    loadRecycle()
  } catch (e) {}
}
</script>

<style scoped>
.recycle-page { max-width: 900px; margin: 0 auto; }
.page-header { margin-bottom: 28px; }
.page-header h2 {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 24px;
  font-weight: 700;
}
.page-header p { color: var(--text-secondary); font-size: 14px; margin-top: 6px; }

.recycle-list { display: flex; flex-direction: column; gap: 12px; }
.recycle-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 24px;
}
.file-info { display: flex; align-items: center; gap: 14px; }
.file-name { font-size: 15px; font-weight: 500; margin-bottom: 4px; }
.file-meta { font-size: 12px; color: var(--text-muted); }
.actions { display: flex; gap: 8px; }

.empty-state { text-align: center; padding: 80px 0; color: var(--text-muted); }
.empty-state p { font-size: 18px; margin: 16px 0 8px; }
</style>
