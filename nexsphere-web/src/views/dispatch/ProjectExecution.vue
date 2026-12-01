<template>
  <!--
    调度中心数据显示逻辑：
    1. 左侧项目列表：调用 loadProjects() 加载全部项目（不分页），有数据则展示项目卡片，无数据显示"暂无项目"
    2. 右侧控制面板：默认显示"请在左侧选择项目"；只有点击左侧某个项目后，selectedProject 被赋值，右侧才展示控制内容
    3. 控制面板内容包括：项目信息卡片、环境验证区域、启动/停止按钮、实时日志区域
    4. 日志区域显示规则：
       - 项目运行中（runStatus === 1）：自动每2秒轮询日志，实时展示
       - 项目未运行：手动点击"刷新"加载日志，通常为空或仅展示历史日志
    5. 验证区域：只有点击"验证环境"按钮后才会展开显示，展示路径/工具/端口三层验证结果
  -->
  <div class="project-execution">
    <!-- 左侧项目列表 -->
    <div class="left-panel glass-card">
      <div class="panel-header">
        <span class="panel-title">项目列表</span>
        <el-input
          v-model="projectFilter"
          placeholder="筛选项目"
          clearable
          size="small"
          style="width: 140px"
        />
      </div>
      <div class="project-list">
        <div
          v-for="proj in filteredProjects"
          :key="proj.id"
          class="project-item"
          :class="{ active: selectedProject?.id === proj.id }"
          @click="selectProject(proj)"
        >
          <div class="project-item-header">
            <span class="project-name">{{ proj.projectName }}</span>
            <el-tag
              :type="proj.runStatus === 1 ? 'success' : 'info'"
              size="small"
              effect="plain"
            >
              {{ proj.runStatus === 1 ? '运行中' : '未运行' }}
            </el-tag>
          </div>
          <div class="project-item-meta">
            <span class="meta-code">{{ proj.projectCode }}</span>
            <span class="meta-lang">{{ proj.language }}</span>
          </div>
        </div>
        <el-empty v-if="filteredProjects.length === 0" description="暂无项目" :image-size="60" />
      </div>
    </div>

    <!-- 右侧控制面板 -->
    <div class="right-panel">
      <div v-if="!selectedProject" class="empty-panel glass-card">
        <el-empty description="请在左侧选择项目" />
      </div>

      <template v-else>
        <!-- 项目信息卡片 -->
        <div class="info-card glass-card">
          <div class="info-header">
            <div>
              <h3 class="info-title">{{ selectedProject.projectName }}</h3>
              <p class="info-sub">
                {{ selectedProject.projectCode }} · {{ selectedProject.language }} ·
                <a
                  v-if="selectedProject.accessUrl"
                  :href="normalizeUrl(selectedProject.accessUrl)"
                  target="_blank"
                  class="access-link"
                >{{ selectedProject.accessUrl }}</a>
                <span v-else>无访问地址</span>
              </p>
            </div>
            <div class="info-actions">
              <el-button
                type="primary"
                :icon="VideoPlay"
                :disabled="selectedProject.runStatus === 1 || starting"
                @click="handleStart"
              >
                启动
              </el-button>
              <el-button
                type="danger"
                :icon="VideoPause"
                :disabled="selectedProject.runStatus !== 1 || stopping"
                @click="handleStop"
              >
                停止
              </el-button>

            </div>
          </div>
        </div>

        <!-- 日志区域 -->
        <div class="log-card glass-card">
          <div class="log-header">
            <span class="card-title">运行日志</span>
            <div class="log-actions">
              <el-button
                link
                :type="logAutoScroll ? 'primary' : 'info'"
                size="small"
                @click="logAutoScroll = !logAutoScroll"
              >
                {{ logAutoScroll ? '自动滚动中' : '自动滚动' }}
              </el-button>
              <el-button link type="primary" size="small" :icon="Download" @click="handleDownloadLog">
                下载日志
              </el-button>
              <el-button link type="info" size="small" :icon="RefreshRight" @click="loadLogs">
                刷新
              </el-button>
              <el-button link type="danger" size="small" :icon="Delete" @click="handleClearLog">
                清屏
              </el-button>
            </div>
          </div>
          <div ref="logRef" class="log-terminal" @scroll="onLogScroll">
            <div v-if="logLines.length === 0" class="log-empty">暂无日志</div>
            <div
              v-for="(line, idx) in logLines"
              :key="idx"
              class="log-line"
            >
              <span class="log-line-num">{{ idx + 1 }}</span>
              <span class="log-line-content">{{ line }}</span>
            </div>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onBeforeUnmount, nextTick, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  VideoPlay, VideoPause, Download, RefreshRight, Delete
} from '@element-plus/icons-vue'
import {
  getProjectPage, startProject, stopProject, getProjectLogs, downloadProjectLogUrl, clearProjectLogs
} from '@/api/dispatch'
import type { Project, ProjectQueryParams, PageResult } from '@/api/dispatch'

const projectList = ref<Project[]>([])
const selectedProject = ref<Project | null>(null)
const projectFilter = ref('')
const loading = ref(false)
const starting = ref(false)
const stopping = ref(false)
const logLines = ref<string[]>([])
const logAutoScroll = ref(true)
const logRef = ref<HTMLDivElement | null>(null)
let logTimer: ReturnType<typeof setInterval> | null = null

const filteredProjects = computed(() => {
  const kw = projectFilter.value.trim().toLowerCase()
  if (!kw) return projectList.value
  return projectList.value.filter(p =>
    p.projectName.toLowerCase().includes(kw) ||
    p.projectCode.toLowerCase().includes(kw)
  )
})

async function loadProjects() {
  loading.value = true
  try {
    const params: ProjectQueryParams = {
      pageNum: 1,
      pageSize: 999,
      verifyStatus: 1
    }
    const res = await getProjectPage(params) as unknown as PageResult<Project>
    projectList.value = res.records
    // 同步更新当前选中项目状态，防止左右侧 runStatus 不一致导致按钮置灰
    if (selectedProject.value) {
      const updated = res.records.find(p => p.id === selectedProject.value!.id)
      if (updated) {
        selectedProject.value = updated
      } else {
        selectedProject.value = null
        logLines.value = []
        stopLogPolling()
      }
    }
  } finally {
    loading.value = false
  }
}

function selectProject(proj: Project) {
  // toggle：再次点击同一项目则取消选中
  if (selectedProject.value?.id === proj.id) {
    selectedProject.value = null
    logLines.value = []
    stopLogPolling()
    return
  }
  selectedProject.value = proj
  logLines.value = []
  stopLogPolling()
  if (proj.runStatus === 1) {
    startLogPolling()
  } else {
    loadLogs()
  }
}

async function handleStart() {
  if (!selectedProject.value) return
  if (selectedProject.value.runStatus === 1 || starting.value) return
  try {
    starting.value = true
    // 注意：request 拦截器已解包 Result，res 直接就是后端返回的 Map { success, message, pid }
    const res = await startProject(selectedProject.value.id) as any
    if (res && res.success) {
      ElMessage.success('启动成功')
      // 本地立即更新运行状态，确保日志轮询和按钮状态立即生效
      selectedProject.value.runStatus = 1
      // 同步更新列表中该项目的状态
      const proj = projectList.value.find(p => p.id === selectedProject.value!.id)
      if (proj) proj.runStatus = 1
      // 立即清空日志并显示启动提示，增强实时感知
      logLines.value = [`[${new Date().toLocaleString()}] 项目已启动，正在等待日志输出...`]
      startLogPolling()
    } else {
      ElMessage.error(res?.message || '启动失败')
    }
    await loadProjects()
  } catch (e) {
    // ignore
  } finally {
    starting.value = false
  }
}

async function handleStop() {
  if (!selectedProject.value) return
  if (selectedProject.value.runStatus !== 1 || stopping.value) return
  try {
    stopping.value = true
    const res = await stopProject(selectedProject.value.id) as any
    if (res && res.success) {
      ElMessage.success('项目已停止')
      // 本地立即更新运行状态
      selectedProject.value.runStatus = 0
      // 同步更新列表中该项目的状态
      const proj = projectList.value.find(p => p.id === selectedProject.value!.id)
      if (proj) proj.runStatus = 0
    }
    stopLogPolling()
    await loadProjects()
  } catch (e) {
    // ignore
  } finally {
    stopping.value = false
  }
}

async function loadLogs() {
  if (!selectedProject.value) return
  try {
    const lines = await getProjectLogs(selectedProject.value.id, 500) as unknown as string[]
    const newLines = lines || []
    // 全量替换，避免 Set 去重导致重复行丢失或顺序错乱
    const oldStr = logLines.value.join('\n')
    const newStr = newLines.join('\n')
    if (oldStr !== newStr) {
      logLines.value = newLines
      if (logAutoScroll.value) {
        setTimeout(scrollToBottom, 50)
      }
    }
  } catch (e) {
    // ignore
  }
}

function startLogPolling() {
  stopLogPolling()
  loadLogs()
  const projectId = selectedProject.value?.id
  logTimer = setInterval(() => {
    if (selectedProject.value?.id === projectId && selectedProject.value?.runStatus === 1) {
      loadLogs()
    } else {
      stopLogPolling()
    }
  }, 1000)
}

function stopLogPolling() {
  if (logTimer) {
    clearInterval(logTimer)
    logTimer = null
  }
}

function scrollToBottom() {
  if (logRef.value) {
    logRef.value.scrollTop = logRef.value.scrollHeight
  }
}

function onLogScroll() {
  if (!logRef.value) return
  const el = logRef.value
  const nearBottom = el.scrollHeight - el.scrollTop - el.clientHeight < 30
  logAutoScroll.value = nearBottom
}

function normalizeUrl(url: string): string {
  if (!url) return ''
  if (/^https?:\/\//i.test(url)) return url
  return 'http://' + url
}

function handleDownloadLog() {
  if (!selectedProject.value) return
  const url = downloadProjectLogUrl(selectedProject.value.id)
  const a = document.createElement('a')
  a.href = url
  a.download = `project-${selectedProject.value.projectCode}-log.txt`
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
}

async function handleClearLog() {
  logLines.value = []
  if (selectedProject.value) {
    try {
      await clearProjectLogs(selectedProject.value.id)
    } catch (e) {
      // ignore
    }
  }
}

onMounted(() => {
  loadProjects()
  window.addEventListener('dispatch-tab-change', loadProjects)
})

onBeforeUnmount(() => {
  stopLogPolling()
  window.removeEventListener('dispatch-tab-change', loadProjects)
})
</script>

<style scoped lang="scss">
.project-execution {
  display: flex;
  height: 100%;
  min-height: 0;
  gap: 16px;
  padding: var(--page-padding);
}

.left-panel {
  width: 280px;
  min-width: 240px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid var(--border-color);
}

.panel-title {
  font-weight: 600;
  font-size: 15px;
  color: var(--text-primary);
}

.project-list {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 8px;
}

.project-item {
  padding: 10px 12px;
  border-radius: 8px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: background 0.2s;
  border: 1px solid transparent;

  &:hover {
    background: var(--bg-secondary);
  }

  &.active {
    background: var(--el-color-primary-light-9);
    border-color: var(--el-color-primary-light-5);
  }
}

.project-item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 4px;
}

.project-name {
  font-weight: 600;
  font-size: 14px;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 160px;
}

.project-item-meta {
  display: flex;
  gap: 8px;
  font-size: 12px;
  color: var(--text-secondary);
}

.meta-code {
  font-family: monospace;
  background: var(--bg-secondary);
  padding: 1px 6px;
  border-radius: 4px;
}

.right-panel {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.empty-panel {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.info-card {
  padding: 12px 16px;
}

.info-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
}

.info-title {
  margin: 0 0 4px 0;
  font-size: 18px;
  color: var(--text-primary);
}

.info-sub {
  margin: 0;
  font-size: 13px;
  color: var(--text-secondary);
}

.access-link {
  color: var(--color-primary);
  text-decoration: none;

  &:hover {
    text-decoration: underline;
  }
}

.info-actions {
  display: flex;
  gap: 8px;
}

.log-card {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  padding: 16px;
  overflow: hidden;
}

.log-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.log-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.log-terminal {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  padding: 12px;
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.6;
  color: var(--text-primary);
}

.log-empty {
  color: var(--text-secondary);
  text-align: center;
  padding-top: 40px;
}

.log-line {
  display: flex;
  gap: 10px;
  white-space: pre-wrap;
  word-break: break-all;
}

.log-line-num {
  color: var(--text-secondary);
  min-width: 36px;
  text-align: right;
  user-select: none;
  flex-shrink: 0;
}

.log-line-content {
  flex: 1;
}

.is-loading {
  animation: rotating 2s linear infinite;
}

@keyframes rotating {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
</style>
