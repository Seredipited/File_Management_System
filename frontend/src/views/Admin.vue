<template>
  <div class="admin-page" v-if="userStore.isAdmin">
    <div class="page-header">
      <h2><el-icon><Setting /></el-icon> 管理后台</h2>
      <p>用户管理 · 文件管理 · 系统统计</p>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-row">
      <div class="stat-card glass-card">
        <div class="stat-icon" style="background: linear-gradient(135deg,#E8734A,#F4A460)">
          <el-icon :size="24"><User /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.totalUsers || 0 }}</span>
          <span class="stat-label">总用户数</span>
        </div>
      </div>
      <div class="stat-card glass-card">
        <div class="stat-icon" style="background: linear-gradient(135deg,#F2C94C,#F8D979)">
          <el-icon :size="24"><Document /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.totalFiles || 0 }}</span>
          <span class="stat-label">总文件数</span>
        </div>
      </div>
      <div class="stat-card glass-card">
        <div class="stat-icon" style="background: linear-gradient(135deg,#68B87A,#8CD790)">
          <el-icon :size="24"><UserFilled /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.activeUsers || 0 }}</span>
          <span class="stat-label">活跃用户</span>
        </div>
      </div>
    </div>

    <!-- Tab切换 -->
    <el-tabs v-model="activeTab" type="border-card" class="admin-tabs">
      <!-- 用户管理 -->
      <el-tab-pane label="用户管理" name="users">
        <div class="tab-toolbar">
          <el-input v-model="userKeyword" placeholder="搜索用户名/昵称/邮箱" style="width:300px" clearable @input="loadUsers">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </div>

        <el-table :data="users" v-loading="userLoading" style="width:100%" :header-cell-style="{ background: 'var(--bg-secondary)', color: 'var(--text-secondary)' }" row-class-name="table-row">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="username" label="用户名" />
          <el-table-column prop="nickname" label="昵称" />
          <el-table-column prop="email" label="邮箱" />
          <el-table-column prop="role" label="角色" width="100">
            <template #default="{ row }">
              <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'primary'" size="small">{{ row.role }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                {{ row.status === 1 ? '正常' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="空间" width="180">
            <template #default="{ row }">
              <span style="font-size:12px;color:var(--text-muted)">
                {{ formatSize(row.usedSpace) }} / {{ formatSize(row.totalSpace) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="300" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="showSpaceDialog(row)">分配空间</el-button>
              <el-button size="small" :type="row.status === 1 ? 'warning' : 'success'" @click="toggleStatus(row)">
                {{ row.status === 1 ? '禁用' : '启用' }}
              </el-button>
              <el-button v-if="row.role !== 'ADMIN'" size="small" type="danger" @click="handleDeleteUser(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
          v-model:current-page="userPage"
          :total="userTotal"
          :page-size="10"
          layout="total, prev, pager, next"
          @current-change="loadUsers"
          style="margin-top:16px;justify-content:center"
        />
      </el-tab-pane>

      <!-- 文件管理 -->
      <el-tab-pane label="文件管理" name="files">
        <div class="tab-toolbar">
          <el-input v-model="fileKeyword" placeholder="搜索文件名" style="width:300px" clearable @input="loadFiles">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </div>

        <el-table :data="allFiles" v-loading="fileLoading" style="width:100%" :header-cell-style="{ background: 'var(--bg-secondary)', color: 'var(--text-secondary)' }" row-class-name="table-row">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="fileName" label="文件名" show-overflow-tooltip />
          <el-table-column prop="userId" label="用户ID" width="100" />
          <el-table-column prop="suffix" label="类型" width="80" />
          <el-table-column label="大小" width="120">
            <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
          </el-table-column>
          <el-table-column prop="category" label="分类" width="80" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.isDeleted === 0 ? 'success' : row.isDeleted === 1 ? 'warning' : 'danger'" size="small">
                {{ row.isDeleted === 0 ? '正常' : row.isDeleted === 1 ? '回收站' : '已删除' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="上传时间" width="170" />
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
              <el-button size="small" type="danger" @click="handleDeleteFile(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
          v-model:current-page="filePage"
          :total="fileTotal"
          :page-size="20"
          layout="total, prev, pager, next"
          @current-change="loadFiles"
          style="margin-top:16px;justify-content:center"
        />
      </el-tab-pane>
    </el-tabs>

    <!-- 分配空间弹窗 -->
    <el-dialog v-model="spaceDialogVisible" title="分配存储空间" width="400px">
      <el-form>
        <el-form-item label="用户">{{ spaceTarget?.username }}</el-form-item>
        <el-form-item label="当前空间">{{ formatSize(spaceTarget?.totalSpace) }}</el-form-item>
        <el-form-item label="新空间大小">
          <el-select v-model="newSpaceSize">
            <el-option :value="1073741824" label="1 GB" />
            <el-option :value="5368709120" label="5 GB" />
            <el-option :value="10737418240" label="10 GB" />
            <el-option :value="21474836480" label="20 GB" />
            <el-option :value="53687091200" label="50 GB" />
            <el-option :value="107374182400" label="100 GB" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="spaceDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAllocateSpace">确定分配</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { listUsers, allocateSpace, toggleUserStatus, deleteUser, listAllFiles, adminDeleteFile, getStats } from '@/api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const activeTab = ref('users')

// 统计
const stats = reactive({ totalUsers: 0, totalFiles: 0, activeUsers: 0 })

// 用户管理
const users = ref([])
const userLoading = ref(false)
const userPage = ref(1)
const userTotal = ref(0)
const userKeyword = ref('')

// 文件管理
const allFiles = ref([])
const fileLoading = ref(false)
const filePage = ref(1)
const fileTotal = ref(0)
const fileKeyword = ref('')

// 空间分配
const spaceDialogVisible = ref(false)
const spaceTarget = ref(null)
const newSpaceSize = ref(5368709120)

onMounted(() => {
  loadStats()
  loadUsers()
})

async function loadStats() {
  try {
    const res = await getStats()
    Object.assign(stats, res.data)
  } catch (e) {}
}

async function loadUsers() {
  userLoading.value = true
  try {
    const res = await listUsers({ page: userPage.value, size: 10, keyword: userKeyword.value || undefined })
    users.value = res.data.records || []
    userTotal.value = res.data.total || 0
  } catch (e) {} finally { userLoading.value = false }
}

async function loadFiles() {
  fileLoading.value = true
  try {
    const res = await listAllFiles({ page: filePage.value, size: 20, keyword: fileKeyword.value || undefined })
    allFiles.value = res.data.records || []
    fileTotal.value = res.data.total || 0
  } catch (e) {} finally { fileLoading.value = false }
}

function showSpaceDialog(user) {
  spaceTarget.value = user
  newSpaceSize.value = user.totalSpace
  spaceDialogVisible.value = true
}

async function handleAllocateSpace() {
  try {
    await allocateSpace(spaceTarget.value.id, { spaceSize: newSpaceSize.value })
    ElMessage.success('空间分配成功')
    spaceDialogVisible.value = false
    loadUsers()
  } catch (e) {}
}

async function toggleStatus(user) {
  const newStatus = user.status === 1 ? 0 : 1
  try {
    await toggleUserStatus(user.id, { status: newStatus })
    ElMessage.success(newStatus === 1 ? '已启用' : '已禁用')
    loadUsers()
  } catch (e) {}
}

async function handleDeleteUser(userId) {
  try {
    await ElMessageBox.confirm('确定删除该用户吗？此操作不可逆', '确认删除', { type: 'error' })
    await deleteUser(userId)
    ElMessage.success('用户已删除')
    loadUsers()
    loadStats()
  } catch (e) {}
}

async function handleDeleteFile(fileId) {
  try {
    await ElMessageBox.confirm('确定删除该文件吗？', '确认删除', { type: 'warning' })
    await adminDeleteFile(fileId)
    ElMessage.success('文件已删除')
    loadFiles()
    loadStats()
  } catch (e) {}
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
.admin-page { max-width: 1300px; margin: 0 auto; }
.page-header { margin-bottom: 24px; }
.page-header h2 {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 24px;
  font-weight: 700;
}
.page-header p { color: var(--text-secondary); font-size: 14px; margin-top: 6px; }

.stats-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}
.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 24px;
}
.stat-icon {
  width: 52px; height: 52px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}
.stat-value { font-size: 28px; font-weight: 700; display: block; }
.stat-label { font-size: 13px; color: var(--text-secondary); }

.admin-tabs {
  background: transparent;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
}
.tab-toolbar { margin-bottom: 16px; }

:deep(.table-row) { background: transparent !important; }
:deep(.el-table) {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: var(--bg-secondary);
  --el-table-row-hover-bg-color: rgba(232,115,74,0.08);
  --el-table-border-color: var(--border-color);
  --el-table-text-color: var(--text-primary);
}
:deep(.el-tabs__content) { padding: 20px; }
:deep(.el-tabs__header) {
  background: var(--bg-secondary);
  border-bottom: 1px solid var(--border-color);
}
:deep(.el-tabs__item) { color: var(--text-secondary); }
:deep(.el-tabs__item.is-active) { color: var(--primary-light); }
</style>
