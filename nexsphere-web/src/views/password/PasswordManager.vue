<template>
  <div class="password-manager fade-in">
    <!-- 顶部工具栏 -->
    <div class="search-bar glass-card">
      <div class="search-row">
        <el-input
          v-model="searchForm.keyword"
          placeholder="搜索应用名称/地址/账号"
          clearable
          style="width: 240px"
        />
        <el-select v-model="searchForm.status" placeholder="账号状态" clearable style="width: 140px">
          <el-option label="在用" :value="1" />
          <el-option label="失效" :value="2" />
          <el-option label="密码过期" :value="3" />
          <el-option label="停用" :value="4" />
        </el-select>
        <el-button @click="handleResetSearch">
          <el-icon><RefreshLeft /></el-icon> 重置
        </el-button>
        <div class="spacer" />
        <el-button @click="handleImport">
          <el-icon><Upload /></el-icon> 导入
        </el-button>
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增密码</el-button>
      </div>
    </div>

    <!-- 安全状态提示条 -->
    <div class="security-bar glass-card" :class="{ 'security-locked': isLocked }">
      <el-icon size="16" :color="isLocked ? 'var(--color-danger)' : 'var(--color-success)'">
        <component :is="isLocked ? Lock : Unlock" />
      </el-icon>
      <span>{{ isLocked ? '已锁定 - 密码已加密隐藏' : '已解锁 - 密码可见' }}</span>
      <span class="security-timer" v-if="!isLocked && idleEnabled">
        {{ formatCountdown(idleCountdown) }}
      </span>
      <el-button v-if="isLocked" link type="primary" @click="handleUnlock">点击解锁</el-button>
    </div>

    <!-- 数据表格 -->
    <DataTable
      v-model:page-num="pagination.pageNum"
      v-model:page-size="pagination.pageSize"
      :total="pagination.total"
      :data="tableData"
      :loading="loading"
      @change="loadData"
    >
      <el-table-column type="index" min-width="50" />
      <el-table-column prop="appName" label="应用/网站名称" min-width="140" show-overflow-tooltip />
      <el-table-column prop="appUrl" label="地址" min-width="160" show-overflow-tooltip>
        <template #default="{ row }">
          <a v-if="row.appUrl" :href="normalizeUrl(row.appUrl)" target="_blank" class="link-text">
            {{ row.appUrl }}
          </a>
          <span v-else class="text-muted">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="loginAccount" label="登录账号" min-width="140" show-overflow-tooltip>
        <template #default="{ row }">
          <span class="copyable-text" @click="copyText(row.loginAccount)" :title="'点击复制: ' + row.loginAccount">
            {{ row.loginAccount }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="loginPassword" label="登录密码" min-width="160">
        <template #default="{ row }">
          <div class="password-cell">
            <span v-if="!row._showPlain" class="password-mask">******</span>
            <span v-else class="password-plain">{{ row._decryptedPassword || '加载中...' }}</span>
            <el-button
              v-if="!row._showPlain"
              link
              size="small"
              type="primary"
              @click="handleRevealRow(row)"
            >
              {{ isLocked ? '解锁查看' : '查看' }}
            </el-button>
            <el-button
              v-else-if="!isLocked"
              link
              size="small"
              @click="togglePasswordRow(row)"
            >
              隐藏
            </el-button>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" min-width="90">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)" size="small">
            {{ getStatusLabel(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="160" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </DataTable>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="formVisible"
      :title="isEdit ? '编辑密码' : '新增密码'"
      draggable
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form :model="form" label-width="100px" novalidate>
        <el-form-item label="应用名称" required class="input-focus-flow" :class="{ 'field-shake': shakeFields.includes('appName') }">
          <el-input v-model="form.appName" placeholder="请输入应用或网站名称" />
        </el-form-item>
        <el-form-item label="网站地址">
          <el-input v-model="form.appUrl" placeholder="https://example.com" />
        </el-form-item>
        <el-form-item label="登录账号" required class="input-focus-flow" :class="{ 'field-shake': shakeFields.includes('loginAccount') }">
          <el-input v-model="form.loginAccount" placeholder="请输入登录账号/邮箱/手机号" autocomplete="off" />
        </el-form-item>
        <el-form-item label="登录密码" required class="input-focus-flow" :class="{ 'field-shake': shakeFields.includes('loginPassword') }">
          <el-input v-model="form.loginPassword" placeholder="请输入登录密码" autocomplete="off" />
        </el-form-item>
        <el-form-item label="密码提示">
          <el-input v-model="form.passwordHint" placeholder="可选，帮助回忆密码的提示" />
        </el-form-item>
        <FormSelect v-model="form.status" label="账号状态">
          <el-option label="在用" :value="1" />
          <el-option label="失效" :value="2" />
          <el-option label="密码过期" :value="3" />
          <el-option label="停用" :value="4" />
        </FormSelect>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="可选备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :class="{ 'btn-ripple-active': formDirty }" :loading="submitting" @click="confirmSave($event)">保存</el-button>
      </template>
    </el-dialog>

    <!-- 安全验证弹窗（解锁/编辑/删除确认） -->
    <el-dialog v-model="authVisible" :title="authTitle" draggable :close-on-click-modal="false" destroy-on-close width="400px">
      <div class="auth-dialog-content">
        <el-icon size="32" color="var(--accent-blue)"><Lock /></el-icon>
        <p>{{ authMessage }}</p>
        <el-input
          v-model="authPassword"
          type="password"
          placeholder="请输入平台登录密码"
          show-password
          autocomplete="off"
          @keyup.enter="confirmAuth"
          class="input-focus-flow"
        />
      </div>
      <template #footer>
        <el-button @click="authVisible = false">取消</el-button>
        <el-button type="primary" :loading="authLoading" @click="confirmAuth">确认</el-button>
      </template>
    </el-dialog>

    <!-- 导入弹窗 -->
    <el-dialog v-model="importVisible" title="导入密码" draggable destroy-on-close width="520px">
      <div class="import-dialog-content">
        <p class="import-hint">支持导入谷歌浏览器等浏览器导出的密码文件（CSV格式）</p>
        <el-upload
          ref="uploadRef"
          :auto-upload="false"
          :limit="1"
          accept=".csv"
          :on-change="handleFileChange"
          :on-remove="handleFileRemove"
          drag
        >
          <el-icon size="40"><Upload /></el-icon>
          <div class="el-upload__text">将CSV文件拖到此处，或<em>点击上传</em></div>
          <template #tip>
            <div class="el-upload__tip">仅支持 .csv 格式（Chrome 密码导出格式）</div>
          </template>
        </el-upload>
      </div>
      <template #footer>
        <el-button @click="importVisible = false">取消</el-button>
        <el-button type="primary" :disabled="!importFile" :loading="importLoading" @click="confirmImport">导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, watch, computed, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Upload, Lock, Unlock, RefreshLeft } from '@element-plus/icons-vue'
import {
  getPasswordPage, savePassword, updatePassword, deletePassword, revealPassword
} from '@/api/password'
import type { PasswordEntry, PasswordEntryQueryParams, PageResult } from '@/api/password'
import DataTable from '@/components/DataTable.vue'
import FormSelect from '@/components/FormSelect.vue'
import { triggerSuccessParticles } from '@/utils/animation'
import { appConfig } from '@/config/app'

// ==================== 状态定义 ====================

const loading = ref(false)
const tableData = ref<(PasswordEntry & { _decryptedPassword?: string; _showPlain?: boolean })[]>([])
const formVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const shakeFields = ref<string[]>([])
const formDirty = ref(false)
let formInitial = ''

const searchForm = reactive<PasswordEntryQueryParams>({
  keyword: '',
  status: undefined
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  id: '',
  appName: '',
  appUrl: '',
  loginAccount: '',
  loginPassword: '',
  passwordHint: '',
  status: 1,
  remark: ''
})

// ==================== 安全锁定机制 ====================

const isLocked = ref(true)
const authVisible = ref(false)
const authPassword = ref('')
const authLoading = ref(false)
const authTitle = ref('安全验证')
const authMessage = ref('请输入 NexSphere 平台登录密码以解锁')


// 空闲计时器（从策略配置读取，默认 60 秒）
function getPasswordIdleConfig(): { enabled: boolean; timeout: number } {
  try {
    const stored = localStorage.getItem('nexsphere_password_idle_timeout')
    if (stored) {
      const parsed = JSON.parse(stored)
      return { enabled: parsed.enabled !== false, timeout: Math.max(15, Number(parsed.timeout) || 60) }
    }
  } catch { /* 解析失败使用默认值 */ }
  return { enabled: true, timeout: 60 }
}
const idleConfig = ref<{ enabled: boolean; timeout: number }>(getPasswordIdleConfig())
const idleEnabled = computed(() => idleConfig.value.enabled)
const idleTimeoutMs = computed(() => idleConfig.value.timeout * 1000)
const idleCountdown = ref(idleTimeoutMs.value)
let idleTimer: ReturnType<typeof setInterval> | null = null
let lastActivityTime = Date.now()

function refreshIdleConfig() {
  idleConfig.value = getPasswordIdleConfig()
}

function resetIdleTimer() {
  lastActivityTime = Date.now()
  idleCountdown.value = idleTimeoutMs.value
}

function clearIdleTimer() {
  if (idleTimer) {
    clearInterval(idleTimer)
    idleTimer = null
  }
}

function startIdleMonitor() {
  clearIdleTimer()
  if (!idleEnabled.value) return
  idleTimer = setInterval(() => {
    const elapsed = Date.now() - lastActivityTime
    idleCountdown.value = Math.max(0, idleTimeoutMs.value - elapsed)
    if (idleCountdown.value <= 0 && !isLocked.value) {
      lockPasswords()
      ElMessage.info(`${idleConfig.value.timeout}秒无操作，密码已自动加密隐藏`)
    }
  }, 1000)
}

// 监听策略配置变化（跨标签页同步）
function handleStorageChange(e: StorageEvent) {
  if (e.key === 'nexsphere_password_idle_timeout') {
    refreshIdleConfig()
  }
}

watch(idleEnabled, (enabled) => {
  if (enabled) {
    resetIdleTimer()
    startIdleMonitor()
  } else {
    clearIdleTimer()
  }
})

watch(idleTimeoutMs, () => {
  // 超时时间变更时重置倒计时
  if (idleEnabled.value) {
    resetIdleTimer()
    startIdleMonitor()
  }
})

function lockPasswords() {
  isLocked.value = true
  tableData.value.forEach(entry => {
    entry._decryptedPassword = undefined
    entry._showPlain = false
  })
}



function formatCountdown(ms: number): string {
  const totalSec = Math.floor(ms / 1000)
  const min = Math.floor(totalSec / 60)
  const sec = totalSec % 60
  return `${min}:${sec.toString().padStart(2, '0')}`
}

// 监听用户活动（鼠标、键盘）
function handleUserActivity() {
  if (!isLocked.value) {
    resetIdleTimer()
  }
}

// ==================== 数据加载 ====================

async function loadData() {
  loading.value = true
  try {
    const params: PasswordEntryQueryParams = {
      keyword: searchForm.keyword || undefined,
      status: searchForm.status,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    const res = await getPasswordPage(params) as unknown as PageResult<PasswordEntry>
    tableData.value = res.records.map(entry => ({
      ...entry,
      _decryptedPassword: undefined,
      _showPlain: false
    }))
    pagination.total = Number(res.total) || 0
  } finally {
    loading.value = false
  }
}

// ==================== 搜索 ====================

function handleResetSearch() {
  searchForm.keyword = ''
  searchForm.status = undefined
  pagination.pageNum = 1
  loadData()
}

watch(
  () => [searchForm.keyword, searchForm.status],
  () => {
    pagination.pageNum = 1
    loadData()
  },
  { flush: 'post' }
)

// ==================== 新增/编辑 ====================

function handleAdd() {
  isEdit.value = false
  form.id = ''
  form.appName = ''
  form.appUrl = ''
  form.loginAccount = ''
  form.loginPassword = ''
  form.passwordHint = ''
  form.status = 1
  form.remark = ''
  shakeFields.value = []
  formDirty.value = false
  formInitial = JSON.stringify(form)
  formVisible.value = true
}

function handleEdit(row: any) {
  // 锁定状态需要安全验证
  if (isLocked.value) {
    handleUnlock()
    return
  }
  openEditForm(row)
}

async function openEditForm(row: any) {
  isEdit.value = true
  form.id = row.id
  form.appName = row.appName
  form.appUrl = row.appUrl || ''
  form.loginAccount = row.loginAccount
  form.loginPassword = ''
  form.passwordHint = row.passwordHint || ''
  form.status = row.status
  form.remark = row.remark || ''
  shakeFields.value = []
  formDirty.value = false
  formInitial = JSON.stringify(form)
  formVisible.value = true
  // 回显真实密码（优先使用已解密的缓存，否则调用 reveal 接口获取）
  try {
    const realPassword = row._decryptedPassword || await revealPassword(row.id)
    if (form.id === row.id) {
      form.loginPassword = realPassword
      formInitial = JSON.stringify(form)
    }
  } catch {
    ElMessage.error('获取真实密码失败，保存时将不修改密码')
  }
}

async function confirmSave(e: MouseEvent) {
  const errors: string[] = []
  if (!form.appName) errors.push('appName')
  if (!form.loginAccount) errors.push('loginAccount')
  // 登录密码新增/编辑均必填（编辑时已回显真实密码），避免空密码提交到后端触发文字提示
  if (!form.loginPassword) errors.push('loginPassword')

  if (errors.length > 0) {
    // 先清除再重挂 class，保证连续点击也能重复触发抖动
    shakeFields.value = []
    nextTick(() => {
      shakeFields.value = errors
      setTimeout(() => shakeFields.value = [], 400)
    })
    return
  }

  submitting.value = true
  try {
    if (isEdit.value) {
      await updatePassword({
        id: form.id,
        appName: form.appName,
        appUrl: form.appUrl || undefined,
        loginAccount: form.loginAccount,
        loginPassword: form.loginPassword || undefined,
        passwordHint: form.passwordHint || undefined,
        status: form.status,
        remark: form.remark || undefined
      })
      ElMessage.success('更新成功')
    } else {
      await savePassword({
        appName: form.appName,
        appUrl: form.appUrl || undefined,
        loginAccount: form.loginAccount,
        loginPassword: form.loginPassword,
        passwordHint: form.passwordHint || undefined,
        status: form.status,
        remark: form.remark || undefined
      })
      ElMessage.success('新增成功')
    }
    triggerSuccessParticles(e)
    formVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

// ==================== 删除 ====================

function handleDelete(row: any) {
  // 锁定状态需要安全验证
  if (isLocked.value) {
    handleUnlock()
    return
  }
  doDelete(row)
}

async function doDelete(row: PasswordEntry) {
  try {
    await deletePassword(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch {
    // 错误已在拦截器处理
  }
}

// ==================== 安全验证 ====================

async function confirmAuth() {
  if (!authPassword.value) {
    ElMessage.warning('请输入密码')
    return
  }
  // 校验系统登录密码
  if (authPassword.value !== appConfig.login.password) {
    ElMessage.error('密码错误，请输入 NexSphere 平台登录密码')
    return
  }
  authLoading.value = true
  try {
    authVisible.value = false
    authPassword.value = ''
    // 全局解锁
    isLocked.value = false
    resetIdleTimer()
    startIdleMonitor()
    ElMessage.success('验证成功，密码已解锁')
  } finally {
    authLoading.value = false
  }
}

function handleUnlock() {
  authTitle.value = '安全验证'
  authMessage.value = '请输入 NexSphere 平台登录密码以解锁'
  authPassword.value = ''
  authVisible.value = true
}

// 查看密码（锁定时触发全局解锁）
function handleRevealRow(row: any) {
  // 锁定状态触发全局解锁
  if (isLocked.value) {
    handleUnlock()
    return
  }
  // 已解锁状态直接切换该行显示
  togglePasswordRow(row)
}

async function togglePasswordRow(row: any) {
  if (!row._showPlain && !row._decryptedPassword) {
    // 首次查看，从后端获取真实密码
    try {
      const realPassword = await revealPassword(row.id)
      row._decryptedPassword = realPassword
    } catch {
      ElMessage.error('获取真实密码失败')
      return
    }
  }
  row._showPlain = !row._showPlain
  // 查看时重置空闲计时器（与全局锁定时间一致）
  if (row._showPlain) {
    resetIdleTimer()
  }
}

// ==================== 导入 ====================

const importVisible = ref(false)
const importFile = ref<File | null>(null)
const importLoading = ref(false)
const uploadRef = ref()

function handleImport() {
  importFile.value = null
  importVisible.value = true
}

function handleFileChange(file: any) {
  importFile.value = file.raw
}

function handleFileRemove() {
  importFile.value = null
}

async function confirmImport() {
  if (!importFile.value) return
  importLoading.value = true
  try {
    const text = await importFile.value.text()
    const lines = text.split('\n').filter(line => line.trim())
    if (lines.length < 2) {
      ElMessage.warning('文件为空或格式不正确')
      return
    }
    // Chrome CSV 格式: name,url,username,password,...
    const entries: any[] = []
    for (let i = 1; i < lines.length; i++) {
      const cols = parseCSVLine(lines[i])
      if (cols.length >= 4) {
        entries.push({
          appName: cols[0] || '',
          appUrl: cols[1] || '',
          loginAccount: cols[2] || '',
          loginPassword: cols[3] || '',
          status: 1
        })
      }
    }
    // 逐条导入
    for (const entry of entries) {
      if (entry.appName && entry.loginAccount && entry.loginPassword) {
        await savePassword(entry)
      }
    }
    ElMessage.success(`成功导入 ${entries.length} 条密码记录`)
    importVisible.value = false
    loadData()
  } catch {
    ElMessage.error('导入失败，请检查文件格式')
  } finally {
    importLoading.value = false
  }
}

/**
 * 解析 CSV 行（处理引号内的逗号）
 */
function parseCSVLine(line: string): string[] {
  const result: string[] = []
  let current = ''
  let inQuotes = false
  for (let i = 0; i < line.length; i++) {
    const char = line[i]
    if (char === '"') {
      inQuotes = !inQuotes
    } else if (char === ',' && !inQuotes) {
      result.push(current.trim())
      current = ''
    } else {
      current += char
    }
  }
  result.push(current.trim())
  return result
}

// ==================== 工具方法 ====================

function getStatusType(status: number) {
  const map: Record<number, string> = { 1: 'success', 2: 'info', 3: 'warning', 4: 'danger' }
  return map[status] || 'info'
}

function getStatusLabel(status: number) {
  const map: Record<number, string> = { 1: '在用', 2: '失效', 3: '密码过期', 4: '停用' }
  return map[status] || '未知'
}

function normalizeUrl(url: string): string {
  if (!url) return ''
  if (!url.startsWith('http://') && !url.startsWith('https://')) {
    return 'https://' + url
  }
  return url
}

function copyText(text: string) {
  if (!text) return
  navigator.clipboard.writeText(text).then(() => {
    ElMessage.success('已复制到剪贴板')
  }).catch(() => {
    ElMessage.warning('复制失败')
  })
}

// ==================== 表单 dirty 检测 ====================

watch(() => JSON.stringify(form), (val) => {
  formDirty.value = val !== formInitial
})

// ==================== 生命周期 ====================

onMounted(() => {
  loadData()
  refreshIdleConfig()
  startIdleMonitor()
  document.addEventListener('mousemove', handleUserActivity)
  document.addEventListener('keydown', handleUserActivity)
  window.addEventListener('storage', handleStorageChange)
})

onUnmounted(() => {
  clearIdleTimer()
  document.removeEventListener('mousemove', handleUserActivity)
  document.removeEventListener('keydown', handleUserActivity)
  window.removeEventListener('storage', handleStorageChange)
})
</script>

<style scoped lang="scss">
.password-manager {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
}

.search-bar {
  padding: var(--toolbar-padding);
  margin-bottom: var(--toolbar-margin-bottom);
}

.search-row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;

  .spacer { flex: 1; }
}

.security-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  margin-bottom: 12px;
  font-size: 13px;
  border-radius: var(--radius-base);
  background: var(--bg-primary);
  border: 1px solid var(--border-color);
  transition: var(--transition-base);

  &.security-locked {
    border-color: var(--color-danger);
    background: oklch(from var(--color-danger) l c h / 0.05);
  }

  .security-timer {
    margin-left: auto;
    font-family: monospace;
    color: var(--text-secondary);
    font-size: 12px;
  }
}

.password-cell {
  display: flex;
  align-items: center;
  gap: 6px;
}

.password-mask {
  color: var(--text-muted);
  letter-spacing: 2px;
}

.password-plain {
  color: var(--text-primary);
}

.link-text {
  color: var(--accent-blue);
  text-decoration: none;

  &:hover {
    text-decoration: underline;
  }
}

.text-muted {
  color: var(--text-muted);
}

.copyable-text {
  cursor: pointer;
  transition: var(--transition-base);

  &:hover {
    color: var(--accent-blue);
  }
}

.auth-dialog-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 16px 0;

  p {
    margin: 0;
    font-size: 14px;
    color: var(--text-secondary);
    text-align: center;
  }
}

.import-dialog-content {
  .import-hint {
    margin: 0 0 16px;
    font-size: 13px;
    color: var(--text-secondary);
  }
}

// 必填项校验：只显示整行抖动，不显示任何错误文字提示
:deep(.el-form-item__error) {
  display: none !important;
}
</style>
