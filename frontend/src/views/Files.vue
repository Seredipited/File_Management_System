<template>
  <div class="files-page">
    <!-- 面包屑和工具栏 -->
    <div class="files-toolbar">
      <div class="breadcrumb">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item @click="goToRoot">
            <el-icon><HomeFilled /></el-icon> 根目录
          </el-breadcrumb-item>
          <el-breadcrumb-item v-if="currentParentId > 0">
            {{ currentPathName }}
          </el-breadcrumb-item>
        </el-breadcrumb>
      </div>

      <div class="toolbar-actions">
        <el-upload
          ref="uploadRef"
          class="upload-trigger"
          :show-file-list="false"
          :http-request="handleUpload"
          :before-upload="beforeUpload"
          multiple
        >
          <el-button type="primary" class="gradient-btn">
            <el-icon><Upload /></el-icon> 上传文件
          </el-button>
        </el-upload>

        <el-button @click="showCreateFolder = true">
          <el-icon><FolderAdd /></el-icon> 新建文件夹
        </el-button>

        <el-button @click="loadFiles" :icon="'Refresh'" circle />
      </div>
    </div>

    <!-- 上传限制提示 -->
    <div class="upload-limit-banner" v-if="!userStore.isLoggedIn">
      <el-icon><Warning /></el-icon>
      <span>游客模式下单文件上传限制为 <strong>500MB</strong>，<router-link to="/login">登录</router-link>后可提升至 <strong>5GB</strong></span>
    </div>

    <!-- 文件列表 -->
    <div class="file-list" v-loading="loading">
      <div v-if="files.length === 0 && !loading" class="empty-state">
        <el-icon :size="64" color="#4A3B2E"><FolderOpened /></el-icon>
        <p>此目录为空</p>
        <span>上传文件或创建文件夹开始使用</span>
      </div>

      <div class="file-grid">
        <div
          v-for="file in files"
          :key="file.id"
          class="file-card glass-card"
          :class="{ selected: selectedFile?.id === file.id }"
          @click="handleFileClick(file)"
          @contextmenu.prevent="showContextMenu($event, file)"
        >
          <!-- 文件夹 -->
          <template v-if="file.fileType === 'folder'">
            <div class="file-icon folder-icon">
              <el-icon :size="40"><Folder /></el-icon>
            </div>
            <div class="file-name">{{ file.fileName }}</div>
            <div class="file-meta">{{ file.updateTime }}</div>
          </template>
          <!-- 文件 -->
          <template v-else>
            <div class="file-icon" :class="'category-' + file.category">
              <el-icon :size="40"><component :is="getFileIcon(file)" /></el-icon>
            </div>
            <div class="file-name" :title="file.fileName">{{ file.fileName }}</div>
            <div class="file-meta">{{ file.fileSizeStr }}</div>
          </template>
        </div>
      </div>
    </div>

    <!-- 右键菜单 -->
    <div
      v-if="contextMenu.visible"
      class="context-menu glass-card"
      :style="{ top: contextMenu.y + 'px', left: contextMenu.x + 'px' }"
    >
      <div class="menu-item" @click="handlePreview"><el-icon><View /></el-icon> 预览</div>
      <div class="menu-item" @click="handleDownload"><el-icon><Download /></el-icon> 下载</div>
      <div class="menu-item" @click="showRenameDialog = true"><el-icon><Edit /></el-icon> 重命名</div>
      <div class="menu-item" @click="openMoveDialog"><el-icon><Rank /></el-icon> 移动到...</div>
      <div class="menu-item" @click="showShareDialog = true"><el-icon><Share /></el-icon> 分享</div>
      <div class="menu-item danger" @click="handleDelete"><el-icon><Delete /></el-icon> 删除</div>
    </div>

    <!-- 预览弹窗 -->
    <el-dialog v-model="showPreview" title="文件预览" width="80%" top="5vh" destroy-on-close>
      <div class="preview-container">
        <!-- 图片预览 -->
        <div v-if="previewCategory === 'image'" class="preview-image">
          <img :src="previewUrl" alt="preview" />
        </div>
        <!-- 视频预览 -->
        <div v-else-if="previewCategory === 'video'" class="preview-video">
          <video :src="previewUrl" controls autoplay style="width:100%;max-height:70vh;"></video>
        </div>
        <!-- 音频预览 -->
        <div v-else-if="previewCategory === 'audio'" class="preview-audio">
          <div class="audio-visualizer">
            <div class="audio-wave" v-for="i in 40" :key="i" :style="{ animationDelay: i * 0.05 + 's' }"></div>
          </div>
          <audio :src="previewUrl" controls style="width:100%;margin-top:24px;"></audio>
        </div>
        <!-- PDF预览 -->
        <div v-else-if="previewCategory === 'office' && previewFileInfo?.suffix === 'pdf'" class="preview-pdf">
          <iframe :src="streamUrl" width="100%" height="600px" frameborder="0"></iframe>
        </div>
        <!-- Office文档预览（Word/Excel/PPT）-->
        <div v-else-if="previewCategory === 'office'" class="preview-office">
          <div class="office-preview-notice">
            <el-icon :size="48"><Document /></el-icon>
            <p class="notice-title">Office 文档预览</p>
            <p class="notice-desc">{{ previewFileInfo?.suffix?.toUpperCase() }} 格式文件</p>
            <p class="notice-hint">点击下方按钮在新窗口打开或下载后查看</p>
            <div class="notice-actions">
              <el-button type="primary" @click="openStreamUrl">
                <el-icon><View /></el-icon> 新窗口打开
              </el-button>
              <el-button @click="handleDownload">
                <el-icon><Download /></el-icon> 下载文件
              </el-button>
            </div>
          </div>
        </div>
        <!-- 文本预览 -->
        <div v-else class="preview-text">
          <pre>{{ textContent || '加载中...' }}</pre>
        </div>
      </div>
    </el-dialog>

    <!-- 新建文件夹 -->
    <el-dialog v-model="showCreateFolder" title="新建文件夹" width="400px">
      <el-input v-model="newFolderName" placeholder="请输入文件夹名称" @keyup.enter="handleCreateFolder" />
      <template #footer>
        <el-button @click="showCreateFolder = false">取消</el-button>
        <el-button type="primary" @click="handleCreateFolder">确定</el-button>
      </template>
    </el-dialog>

    <!-- 重命名 -->
    <el-dialog v-model="showRenameDialog" title="重命名" width="400px">
      <el-input v-model="renameValue" placeholder="请输入新名称" @keyup.enter="handleRename" />
      <template #footer>
        <el-button @click="showRenameDialog = false">取消</el-button>
        <el-button type="primary" @click="handleRename">确定</el-button>
      </template>
    </el-dialog>

    <!-- 移动 -->
    <el-dialog v-model="showMoveDialog" title="移动到..." width="450px">
      <div class="move-tree">
        <el-tree
          :data="folderTree"
          :props="{ label: 'fileName', children: 'children' }"
          node-key="id"
          default-expand-all
          highlight-current
          @node-click="handleMoveSelect"
        />
      </div>
      <template #footer>
        <el-button @click="showMoveDialog = false">取消</el-button>
        <el-button type="primary" @click="handleMove" :disabled="!moveTargetId && moveTargetId !== 0">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分享弹窗 -->
    <el-dialog v-model="showShareDialog" title="分享文件" width="450px">
      <el-form label-width="80px">
        <el-form-item label="文件名">{{ selectedFile?.fileName }}</el-form-item>
        <el-form-item label="过期天数">
          <el-select v-model="shareExpireDays">
            <el-option :value="1" label="1天" />
            <el-option :value="7" label="7天" />
            <el-option :value="30" label="30天" />
            <el-option :value="90" label="90天" />
          </el-select>
        </el-form-item>
      </el-form>
      <div v-if="shareResult" class="share-result">
        <p>分享链接: <el-tag>{{ shareResult.shareUrl }}</el-tag></p>
        <p>提取码: <el-tag type="success">{{ shareResult.extractCode }}</el-tag></p>
        <el-button type="primary" size="small" @click="copyShareLink">复制链接</el-button>
      </div>
      <template #footer>
        <el-button @click="showShareDialog = false">关闭</el-button>
        <el-button v-if="!shareResult" type="primary" @click="handleShare" :loading="sharing">生成分享链接</el-button>
      </template>
    </el-dialog>

    <!-- 上传进度 -->
    <el-dialog v-model="showUploadProgress" title="文件上传中" width="500px" :close-on-click-modal="false">
      <div class="upload-progress">
        <el-progress :percentage="uploadProgress" :stroke-width="12"
          :color="isPaused ? '#ED8936' : (uploadProgress === 100 ? 'var(--success)' : 'var(--gradient-1)')" />
        <p style="margin-top:12px;color:var(--text-secondary)">{{ uploadStatus }}</p>
        <p v-if="uploadProgress > 0 && uploadProgress < 100" style="margin-top:4px;font-size:12px;color:var(--text-muted);">
          已上传 {{ resumeState.uploadedChunks?.length || 0 }} / {{ resumeState.totalChunks }} 片
        </p>
      </div>
      <template #footer>
        <span v-if="uploadProgress < 100" class="upload-footer">
          <el-button v-if="!isPaused" type="warning" @click="pauseUpload" :icon="'VideoPause'">
            暂停上传
          </el-button>
          <el-button v-else type="primary" @click="resumeUpload" :icon="'VideoPlay'">
            继续上传
          </el-button>
        </span>
        <span v-else>
          <el-button type="success" @click="showUploadProgress = false">完成</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 断点续传恢复弹窗 -->
    <el-dialog v-model="showResumeDialog" title="发现未完成的上传" width="480px" :close-on-click-modal="false">
      <div class="resume-content">
        <div class="resume-info">
          <el-icon :size="40" color="#E8734A"><WarningFilled /></el-icon>
          <div class="resume-text">
            <p class="resume-filename">{{ resumeState.fileName }}</p>
            <p class="resume-detail">文件大小: {{ formatFileSize(resumeState.fileSize) }}</p>
            <p class="resume-detail">上传进度: {{ resumeState.progress }}% ({{ resumeState.uploadedChunks?.length || 0 }}/{{ resumeState.totalChunks }} 片已上传)</p>
            <p class="resume-hint">上一次上传未完成，是否从断点处继续？</p>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="cancelResume">放弃，重新上传</el-button>
        <el-button type="primary" @click="confirmResume">从断点继续上传</el-button>
      </template>
    </el-dialog>

    <!-- 上传失败弹窗（可续传） -->
    <el-dialog v-model="showRetryDialog" title="上传中断" width="450px" :close-on-click-modal="false">
      <div class="resume-content">
        <el-icon :size="40" color="#ED8936"><WarningFilled /></el-icon>
        <p style="margin-top:12px;color:var(--text-secondary);text-align:center;">
          上传过程中网络出现异常，已完成 <strong>{{ uploadProgress }}%</strong><br/>
          是否从断点处继续上传？
        </p>
      </div>
      <template #footer>
        <el-button @click="showRetryDialog = false; showUploadProgress = false">取消</el-button>
        <el-button type="primary" @click="retryUpload">从断点继续上传</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, computed, nextTick, watch } from 'vue'
import { useUserStore } from '@/stores/user'
import { listFiles, createFolder, renameFile, moveFile, deleteFile, checkFile, chunkUpload, mergeChunks, instantUpload, previewFile, downloadFile, getStreamUrl, getFolderTree } from '@/api/file'
import { createShare as createShareApi } from '@/api/share'
import { ElMessage, ElMessageBox } from 'element-plus'
import SparkMD5 from 'spark-md5'

const userStore = useUserStore()
const loading = ref(false)
const files = ref([])
const currentParentId = ref(0)
const currentPathName = ref('')

// 选择
const selectedFile = ref(null)
const contextMenu = reactive({ visible: false, x: 0, y: 0 })

// 对话框
const showCreateFolder = ref(false)
const newFolderName = ref('')
const showRenameDialog = ref(false)
const renameValue = ref('')
const showMoveDialog = ref(false)
const moveTargetId = ref(null)
const folderTree = ref([])
const showShareDialog = ref(false)
const shareExpireDays = ref(7)
const shareResult = ref(null)
const sharing = ref(false)

// 预览
const showPreview = ref(false)
const previewUrl = ref('')
const streamUrl = ref('')
const previewCategory = ref('')
const previewFileInfo = ref(null)
const textContent = ref('')

// 上传
const showUploadProgress = ref(false)
const uploadProgress = ref(0)
const uploadStatus = ref('')

// ============ 暂停/继续控制 ============
const isPaused = ref(false)
let pausePromise = null        // Promise，暂停时一直 pending，继续时 resolve
let pauseResolve = null        // 暂停 Promise 的 resolve 回调
let currentUploadAbort = null  // 当前上传流程的 AbortController（用于取消）

// ============ 断点续传状态管理 ============
const showResumeDialog = ref(false)
const showRetryDialog = ref(false)
const RESUME_KEY = 'file_upload_resume_state'

// 续传状态快照
const resumeState = reactive({
  md5: '',
  fileName: '',
  fileSize: 0,
  totalChunks: 0,
  uploadedChunks: [],
  progress: 0,
  parentId: 0,
  file: null,       // File 对象引用（仅内存中，不持久化）
  timestamp: 0
})

// 页面加载时检查是否有未完成的上传（localStorage 持久化）
onMounted(() => {
  loadFiles()
  document.addEventListener('click', closeContextMenu)
  checkSavedResumeState()
})

// 持久化续传状态到 localStorage
function saveResumeState(state) {
  try {
    const data = {
      md5: state.md5,
      fileName: state.fileName,
      fileSize: state.fileSize,
      totalChunks: state.totalChunks,
      uploadedChunks: state.uploadedChunks,
      progress: state.progress,
      parentId: state.parentId,
      timestamp: Date.now()
    }
    localStorage.setItem(RESUME_KEY, JSON.stringify(data))
  } catch (e) {
    console.warn('保存续传状态失败:', e)
  }
}

// 清除持久化的续传状态
function clearResumeState() {
  try {
    localStorage.removeItem(RESUME_KEY)
  } catch (e) {}
  resumeState.md5 = ''
  resumeState.fileName = ''
  resumeState.fileSize = 0
  resumeState.totalChunks = 0
  resumeState.uploadedChunks = []
  resumeState.progress = 0
  resumeState.parentId = 0
  resumeState.file = null
}

// 检查是否有未完成的上传
function checkSavedResumeState() {
  try {
    const raw = localStorage.getItem(RESUME_KEY)
    if (!raw) return
    const data = JSON.parse(raw)
    // 超过 24 小时的状态自动过期
    if (Date.now() - data.timestamp > 24 * 60 * 60 * 1000) {
      localStorage.removeItem(RESUME_KEY)
      return
    }
    // 恢复状态到 resumeState
    resumeState.md5 = data.md5
    resumeState.fileName = data.fileName
    resumeState.fileSize = data.fileSize
    resumeState.totalChunks = data.totalChunks
    resumeState.uploadedChunks = data.uploadedChunks || []
    resumeState.progress = data.progress
    resumeState.parentId = data.parentId
    resumeState.timestamp = data.timestamp

    // 有未完成的上传，但需要用户重新选择文件
    showResumeDialog.value = true
  } catch (e) {
    console.warn('读取续传状态失败:', e)
  }
}

// 用户确认续传
function confirmResume() {
  showResumeDialog.value = false
  // 提示用户重新选择同一个文件
  ElMessage.info('请重新选择同一个文件以继续上传')
  // 触发文件选择
  const uploadEl = document.querySelector('.upload-trigger input[type="file"]')
  if (uploadEl) {
    uploadEl.click()
  }
}

// 用户放弃续传
function cancelResume() {
  showResumeDialog.value = false
  clearResumeState()
  ElMessage.info('已清除上传进度，请重新选择文件')
}

// 上传失败后重试
async function retryUpload() {
  showRetryDialog.value = false
  if (!resumeState.file) {
    ElMessage.error('无法恢复上传，请重新选择文件')
    showUploadProgress.value = false
    clearResumeState()
    return
  }
  showUploadProgress.value = true
  uploadProgress.value = resumeState.progress
  try {
    await doUploadChunks(resumeState)
  } catch (e) {
    console.error('续传失败:', e)
  }
}

onBeforeUnmount(() => {
  document.removeEventListener('click', closeContextMenu)
})

// ============ 文件列表 ============
async function loadFiles() {
  loading.value = true
  try {
    const res = await listFiles({ parentId: currentParentId.value || undefined })
    files.value = res.data || []
  } catch (e) {} finally { loading.value = false }
}

function goToRoot() {
  currentParentId.value = 0
  currentPathName.value = ''
  loadFiles()
}

function handleFileClick(file) {
  if (file.fileType === 'folder') {
    currentParentId.value = file.id
    currentPathName.value = file.fileName
    loadFiles()
  } else {
    selectedFile.value = file
  }
}

function getFileIcon(file) {
  const map = {
    text: 'Document', image: 'PictureFilled', video: 'VideoCameraFilled',
    audio: 'Headset', office: 'DataAnalysis'
  }
  return map[file.category] || 'Document'
}

// ============ 右键菜单 ============
function showContextMenu(e, file) {
  selectedFile.value = file
  contextMenu.visible = true
  contextMenu.x = e.clientX
  contextMenu.y = e.clientY
}
function closeContextMenu() { contextMenu.visible = false }

// ============ 文件操作 ============
async function handleCreateFolder() {
  if (!newFolderName.value.trim()) return
  try {
    await createFolder({ folderName: newFolderName.value, parentId: currentParentId.value || undefined })
    ElMessage.success('文件夹创建成功')
    showCreateFolder.value = false
    newFolderName.value = ''
    loadFiles()
  } catch (e) {}
}

async function handleRename() {
  if (!renameValue.value.trim() || !selectedFile.value) return
  try {
    await renameFile(selectedFile.value.id, { newName: renameValue.value })
    ElMessage.success('重命名成功')
    showRenameDialog.value = false
    loadFiles()
  } catch (e) {}
}

async function openMoveDialog() {
  moveTargetId.value = null
  folderTree.value = []
  showMoveDialog.value = true
  try {
    const res = await getFolderTree()
    folderTree.value = res.data || []
  } catch (e) {
    ElMessage.error('加载文件夹列表失败')
    showMoveDialog.value = false
  }
}

async function handleMove() {
  if (!selectedFile.value || moveTargetId.value === null) return
  try {
    await moveFile(selectedFile.value.id, { targetParentId: moveTargetId.value })
    ElMessage.success('移动成功')
    showMoveDialog.value = false
    moveTargetId.value = null
    loadFiles()
  } catch (e) {}
}
function handleMoveSelect(node) {
  moveTargetId.value = node.id
}

async function handleDelete() {
  if (!selectedFile.value) return
  try {
    await ElMessageBox.confirm('确定删除该文件吗？文件将移至回收站', '确认删除', { type: 'warning' })
    await deleteFile(selectedFile.value.id)
    ElMessage.success('已移至回收站')
    loadFiles()
  } catch (e) {}
}

// ============ 预览 ============
async function handlePreview() {
  if (!selectedFile.value || selectedFile.value.fileType === 'folder') return
  try {
    const file = selectedFile.value
    previewFileInfo.value = file
    previewCategory.value = file.category

    // 设置后端代理流 URL（用于 Office/PDF iframe 预览）
    streamUrl.value = getStreamUrl(file.id)

    if (file.category === 'text') {
      // 文本文件：获取 presigned URL 后 fetch 内容
      const res = await previewFile(file.id)
      previewUrl.value = res.data
      const resp = await fetch(res.data)
      textContent.value = await resp.text()
    } else if (file.category === 'image' || file.category === 'video' || file.category === 'audio') {
      // 图片/视频/音频：使用 presigned URL
      const res = await previewFile(file.id)
      previewUrl.value = res.data
    }
    // Office/PDF 不需要 previewUrl，直接用 streamUrl

    showPreview.value = true
  } catch (e) {
    console.error('预览失败:', e)
  }
}

// ============ 下载 ============
async function handleDownload() {
  if (!selectedFile.value) return
  try {
    const res = await downloadFile(selectedFile.value.id)
    window.open(res.data, '_blank')
  } catch (e) {}
}

function openStreamUrl() {
  if (streamUrl.value) {
    // window.open 新窗口不会走 Vite 代理，需要直接用 Gateway 地址
    // Vite 代理: /api/file/stream/{id} → localhost:8080/file/stream/{id}
    const gatewayUrl = streamUrl.value.replace('/api', 'http://localhost:8080')
    window.open(gatewayUrl, '_blank')
  }
}

// ============ 分享 ============
async function handleShare() {
  if (!selectedFile.value) return
  sharing.value = true
  try {
    const res = await createShareApi({
      fileId: selectedFile.value.id,
      fileName: selectedFile.value.fileName,
      fileSize: selectedFile.value.fileSize,
      expireDays: shareExpireDays.value
    })
    shareResult.value = res.data
    ElMessage.success('分享链接已生成')
  } catch (e) {} finally { sharing.value = false }
}

function copyShareLink() {
  const link = window.location.origin + shareResult.value.shareUrl
  navigator.clipboard.writeText(link + '\n提取码: ' + shareResult.value.extractCode)
  ElMessage.success('已复制到剪贴板')
}

// ============ 文件上传（分片+秒传+断点续传+重试） ============
const CHUNK_SIZE = 5 * 1024 * 1024 // 5MB
const MAX_RETRIES = 3 // 单分片最大重试次数
const RETRY_DELAY_MS = 2000 // 重试间隔 2 秒

function formatFileSize(size) {
  if (!size) return '0 B'
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(2) + ' KB'
  if (size < 1024 * 1024 * 1024) return (size / (1024 * 1024)).toFixed(2) + ' MB'
  return (size / (1024 * 1024 * 1024)).toFixed(2) + ' GB'
}

function beforeUpload(file) {
  const limit = userStore.isLoggedIn ? 5 * 1024 * 1024 * 1024 : 500 * 1024 * 1024
  if (file.size > limit) {
    ElMessage.error(`文件大小超出限制（${userStore.isLoggedIn ? '5GB' : '500MB'}）`)
    return false
  }

  // 检查是否有未完成的续传状态与当前文件匹配
  if (resumeState.md5 && resumeState.fileName) {
    // 有续传状态，检查文件名匹配（MD5 需要重新计算才能匹配，此处先做文件名快速判断）
    if (resumeState.fileName === file.name && resumeState.fileSize === file.size) {
      // 可能是续传，等待 MD5 计算后确认
      return true
    }
  }

  return true
}

async function handleUpload({ file }) {
  // 如果有未完成的续传状态且用户刚选择了文件，检查是否要续传
  if (resumeState.md5 && resumeState.fileName === file.name && resumeState.fileSize === file.size) {
    // 可能是续传场景，先计算 MD5 确认
    showUploadProgress.value = true
    uploadProgress.value = resumeState.progress
    uploadStatus.value = '正在计算文件MD5以确认续传...'

    try {
      const md5 = await computeMD5(file)
      if (md5 === resumeState.md5) {
        // MD5 匹配，确认续传
        resumeState.file = file
        uploadStatus.value = '确认续传，正在从断点处继续上传...'
        await doUploadChunks(resumeState)
        return
      }
    } catch (e) {
      console.warn('续传 MD5 校验失败，重新上传:', e)
    }
    // MD5 不匹配或计算失败，清除旧状态重新上传
    clearResumeState()
  }

  showUploadProgress.value = true
  uploadProgress.value = 0
  uploadStatus.value = '正在计算文件MD5...'

  try {
    // 计算MD5
    const md5 = await computeMD5(file)
    const totalChunks = Math.ceil(file.size / CHUNK_SIZE)

    // 检查文件（秒传/断点续传）—— 失败不影响上传，降级为普通分片上传
    let uploadedChunks = []
    try {
      uploadStatus.value = '正在检查文件...'
      const checkRes = await checkFile({ md5, fileName: file.name })

      if (checkRes && checkRes.data && checkRes.data.exist) {
        // 秒传
        uploadStatus.value = '秒传中...'
        await instantUpload({
          md5, fileName: file.name,
          parentId: currentParentId.value || undefined
        })
        uploadProgress.value = 100
        ElMessage.success('秒传成功！')
        showUploadProgress.value = false
        clearResumeState()
        loadFiles()
        return
      }

      // 获取已上传的分片（断点续传）
      if (checkRes && checkRes.data && checkRes.data.uploadedChunks) {
        uploadedChunks = checkRes.data.uploadedChunks
      }
    } catch (checkErr) {
      // checkFile 失败时降级为普通分片上传，不阻断上传流程
      console.warn('文件检查失败，将进行普通分片上传:', checkErr)
      uploadedChunks = []
    }

    // 构建续传状态
    resumeState.md5 = md5
    resumeState.fileName = file.name
    resumeState.fileSize = file.size
    resumeState.totalChunks = totalChunks
    resumeState.uploadedChunks = uploadedChunks
    resumeState.progress = uploadedChunks.length > 0
      ? Math.round(uploadedChunks.length / totalChunks * 90)
      : 0
    resumeState.parentId = currentParentId.value || 0
    resumeState.file = file
    resumeState.timestamp = Date.now()

    // 持久化续传状态
    saveResumeState(resumeState)

    await doUploadChunks(resumeState)
  } catch (e) {
    console.error('文件上传失败:', e)
    // 上传失败但保留状态，让用户可以续传
    handleUploadError(e)
  }
}

// 上传失败处理：显示重试弹窗
function handleUploadError(e) {
  if (resumeState.md5 && resumeState.progress > 0) {
    // 有进度则保留弹窗，提示续传
    saveResumeState(resumeState)
    showRetryDialog.value = true
  } else {
    ElMessage.error('文件上传失败，请稍后重试')
    showUploadProgress.value = false
    clearResumeState()
  }
}

// 核心分片上传逻辑（可被续传复用，支持暂停/继续）
async function doUploadChunks(state) {
  const { md5, fileName, file, totalChunks, parentId } = state
  const uploadedChunks = state.uploadedChunks

  isPaused.value = false
  currentUploadAbort = null

  for (let i = 0; i < totalChunks; i++) {
    // ========== 暂停检查点 ==========
    if (isPaused.value) {
      uploadStatus.value = '上传已暂停，点击"继续上传"恢复...'
      saveResumeState(state)
      // 等待用户点击"继续上传"
      await new Promise(resolve => { pauseResolve = resolve })
      // 恢复后更新状态
      isPaused.value = false
      uploadStatus.value = '正在恢复上传...'
      // 继续循环（当前分片 i 还未上传，会重新上传）
    }

    // 跳过已上传的分片
    if (uploadedChunks.includes(i)) {
      state.progress = Math.round((i + 1) / totalChunks * 90)
      uploadProgress.value = state.progress
      uploadStatus.value = `已跳过 ${i + 1}/${totalChunks} 片（已上传），正在上传后续分片...`
      saveResumeState(state)
      continue
    }

    const start = i * CHUNK_SIZE
    const end = Math.min(start + CHUNK_SIZE, file.size)
    const chunk = file.slice(start, end)

    const formData = new FormData()
    formData.append('file', chunk)
    formData.append('md5', md5)
    formData.append('chunkIndex', i)
    formData.append('totalChunks', totalChunks)

    uploadStatus.value = `正在上传第 ${i + 1}/${totalChunks} 片...`

    // 单分片重试机制
    let success = false
    let lastError = null
    for (let retry = 0; retry <= MAX_RETRIES; retry++) {
      // 重试前也检查是否被暂停
      if (isPaused.value) {
        uploadStatus.value = '上传已暂停...'
        saveResumeState(state)
        await new Promise(resolve => { pauseResolve = resolve })
        isPaused.value = false
        uploadStatus.value = '正在恢复上传...'
      }

      try {
        if (retry > 0) {
          uploadStatus.value = `第 ${i + 1}/${totalChunks} 片重试第 ${retry} 次...`
          await sleep(RETRY_DELAY_MS)
        }
        await chunkUpload(formData)
        success = true
        break
      } catch (err) {
        lastError = err
        if (retry < MAX_RETRIES) {
          console.warn(`分片 ${i} 上传失败，准备第 ${retry + 1} 次重试:`, err)
        }
      }
    }

    if (!success) {
      // 所有重试都失败，保存状态并抛出
      saveResumeState(state)
      throw lastError || new Error(`分片 ${i} 上传失败`)
    }

    // 分片上传成功，更新进度
    uploadedChunks.push(i)
    state.progress = Math.round((i + 1) / totalChunks * 90)
    uploadProgress.value = state.progress
    saveResumeState(state)
  }

  // 合并分片
  uploadStatus.value = '正在合并文件...'
  uploadProgress.value = 95
  await mergeChunks({
    md5, fileName,
    parentId: parentId || undefined
  })

  uploadProgress.value = 100
  uploadStatus.value = '上传完成！'
  isPaused.value = false
  ElMessage.success('上传成功！')
  showUploadProgress.value = false
  clearResumeState()
  loadFiles()
}

function sleep(ms) {
  return new Promise(resolve => setTimeout(resolve, ms))
}

// ============ 暂停/继续上传 ============
function pauseUpload() {
  isPaused.value = true
  uploadStatus.value = '上传已暂停，等待继续...'
  ElMessage.info('上传已暂停，可随时点击"继续上传"恢复')
}

function resumeUpload() {
  if (!isPaused.value) return
  // 触发暂停等待的 Promise 解除
  if (pauseResolve) {
    pauseResolve()
    pauseResolve = null
  }
  uploadStatus.value = '正在继续上传...'
  ElMessage.success('继续上传中...')
}

function computeMD5(file) {
  return new Promise((resolve) => {
    const chunkSize = 2 * 1024 * 1024
    const chunks = Math.ceil(file.size / chunkSize)
    const spark = new SparkMD5.ArrayBuffer()
    const reader = new FileReader()
    let currentChunk = 0

    reader.onload = (e) => {
      spark.append(e.target.result)
      currentChunk++
      if (currentChunk < chunks) {
        loadNext()
      } else {
        resolve(spark.end())
      }
    }

    function loadNext() {
      const start = currentChunk * chunkSize
      const end = Math.min(start + chunkSize, file.size)
      reader.readAsArrayBuffer(file.slice(start, end))
    }
    loadNext()
  })
}
</script>

<style scoped>
.files-page { max-width: 1400px; margin: 0 auto; }

.files-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 12px;
}
.breadcrumb { flex: 1; }
.toolbar-actions {
  display: flex;
  gap: 8px;
}

.upload-limit-banner {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  background: rgba(237, 137, 54, 0.1);
  border: 1px solid rgba(237, 137, 54, 0.2);
  border-radius: var(--radius-sm);
  margin-bottom: 16px;
  font-size: 13px;
  color: var(--warning);
}

.file-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 16px;
}
.file-card {
  padding: 20px;
  cursor: pointer;
  text-align: center;
  transition: all 0.3s;
  position: relative;
}
.file-card:hover {
  transform: translateY(-4px);
  border-color: var(--primary) !important;
}
.file-card.selected {
  border-color: var(--primary) !important;
  box-shadow: var(--shadow-glow);
}
.file-icon {
  margin-bottom: 12px;
  color: var(--text-secondary);
  transition: color 0.3s;
}
.folder-icon { color: #F2C94C; }
.category-image { color: #ED8936; }
.category-video { color: #E8734A; }
.category-audio { color: #F4A460; }
.category-office { color: #D4652F; }
.category-text { color: #F8D979; }
.file-name {
  font-size: 13px;
  font-weight: 500;
  word-break: break-all;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 6px;
}
.file-meta {
  font-size: 11px;
  color: var(--text-muted);
}

.empty-state {
  text-align: center;
  padding: 80px 0;
  color: var(--text-muted);
}
.empty-state p { font-size: 18px; margin: 16px 0 8px; }

/* 右键菜单 */
.context-menu {
  position: fixed;
  z-index: 2000;
  min-width: 160px;
  padding: 6px;
  border: 1px solid var(--border-color);
}
.menu-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  cursor: pointer;
  border-radius: 6px;
  font-size: 14px;
  transition: background 0.2s;
}
.menu-item:hover { background: rgba(232,115,74,0.15); }
.menu-item.danger { color: var(--danger); }
.menu-item.danger:hover { background: rgba(224,112,96,0.15); }

/* 预览 */
.preview-container { text-align: center; }
.preview-image img { max-width: 100%; max-height: 70vh; border-radius: var(--radius-md); }
.preview-video video { border-radius: var(--radius-md); }
.preview-text pre {
  text-align: left;
  background: var(--bg-secondary);
  padding: 24px;
  border-radius: var(--radius-md);
  overflow-x: auto;
  max-height: 60vh;
  font-size: 13px;
  color: var(--text-secondary);
}

/* Office 预览提示 */
.office-preview-notice {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: var(--text-secondary);
}
.office-preview-notice .notice-title {
  font-size: 18px;
  font-weight: 600;
  margin: 16px 0 8px;
  color: var(--text-primary);
}
.office-preview-notice .notice-desc {
  font-size: 14px;
  margin-bottom: 4px;
}
.office-preview-notice .notice-hint {
  font-size: 13px;
  color: var(--text-muted);
  margin-bottom: 20px;
}
.office-preview-notice .notice-actions {
  display: flex;
  gap: 12px;
}

.audio-visualizer {
  display: flex;
  align-items: flex-end;
  justify-content: center;
  gap: 3px;
  height: 80px;
}
.audio-wave {
  width: 4px;
  background: var(--gradient-1);
  border-radius: 2px;
  animation: wave 0.8s ease-in-out infinite alternate;
}
@keyframes wave {
  from { height: 10px; }
  to { height: 60px; }
}

/* 移动树 */
.move-tree {
  max-height: 300px;
  overflow-y: auto;
}

/* 分享结果 */
.share-result {
  margin-top: 16px;
  padding: 16px;
  background: rgba(232,115,74,0.08);
  border-radius: var(--radius-sm);
}
.share-result p { margin-bottom: 8px; font-size: 14px; }

.upload-progress { padding: 20px; }

.upload-footer {
  display: flex;
  justify-content: center;
  gap: 8px;
}

/* 续传/重试弹窗 */
.resume-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 10px 0;
}
.resume-info {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  width: 100%;
}
.resume-text {
  flex: 1;
}
.resume-filename {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 6px;
  word-break: break-all;
}
.resume-detail {
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 4px;
}
.resume-hint {
  font-size: 13px;
  color: var(--warning);
  margin-top: 8px;
}
</style>
