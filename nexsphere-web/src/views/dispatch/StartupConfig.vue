<template>
  <div class="startup-config">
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
              :type="proj.verifyStatus === 1 ? 'success' : proj.verifyStatus === 2 ? 'danger' : 'info'"
              size="small"
              effect="plain"
            >
              {{ proj.verifyStatus === 1 ? '验证通过' : proj.verifyStatus === 2 ? '验证失败' : '待验证' }}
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

    <!-- 右侧配置面板 -->
    <div class="right-panel">
      <!-- 顶部操作栏 -->
      <div class="top-action-bar glass-card">
        <div class="action-bar-left">
          <el-select v-model="currentOs" size="small" style="width: 110px" @change="onOsChange">
            <el-option label="Windows" value="windows" />
            <el-option label="Linux" value="linux" />
            <el-option label="Mac" value="mac" />
          </el-select>
          <el-divider direction="vertical" />
          <el-tag v-if="selectedProject" type="info" effect="plain" size="small">
            {{ selectedProject.projectName }} · {{ selectedProject.projectCode }}
          </el-tag>
          <span v-else class="project-tag-placeholder">未选择项目</span>
          <el-divider direction="vertical" />
          <el-tag
            v-if="selectedProject"
            :type="displayVerifyStatus === 1 ? 'success' : displayVerifyStatus === 2 ? 'danger' : 'info'"
            size="small"
            effect="plain"
          >
            {{ displayVerifyStatus === 1 ? '验证通过' : displayVerifyStatus === 2 ? '验证失败' : '待验证' }}
          </el-tag>
        </div>
        <div class="action-bar-right">
          <el-button
            type="warning"
            :icon="RefreshLeft"
            :disabled="!selectedProject || !hasUnsavedChanges"
            size="small"
            @click="handleRestore"
          >
            一键复原
          </el-button>
          <el-button
            type="success"
            :icon="DocumentChecked"
            :disabled="!selectedProject || saving"
            size="small"
            :class="{ 'pulse-animation': hasUnsavedChanges }"
            @click="handleSaveConfig"
          >
            保存配置
          </el-button>
          <el-button
            type="primary"
            :icon="Check"
            :disabled="!selectedProject || verifying"
            size="small"
            @click="handleVerify"
          >
            一键验证
          </el-button>
        </div>
      </div>

      <!-- 无项目选中 -->
      <div v-if="!selectedProject" class="empty-panel glass-card">
        <el-empty description="请在左侧选择项目" />
      </div>

      <template v-else>
        <!-- 启动配置 -->
        <div class="config-card glass-card" style="flex: 7;">
          <div class="config-header">
            <span class="card-title">启动配置</span>
            <el-button link type="primary" :icon="Plus" size="small" @click="configKind = 'start'; openStepDialog()">
              添加启动项
            </el-button>
          </div>
          <div class="config-table-wrapper">
            <el-table v-if="startStepList.length > 0" :data="startStepList" size="small" border>
              <el-table-column label="序号" type="index" width="60" align="center" />
              <el-table-column label="启动项名称" prop="name" min-width="140" show-overflow-tooltip />
              <el-table-column label="运行方式" width="100" align="center">
                <template #default="{ row }">
                  <el-tag
                    size="small"
                    :type="row.type === 1 ? 'primary' : row.type === 2 ? 'warning' : row.type === 5 ? 'danger' : 'info'"
                  >
                    {{ row.type === 1 ? '命令行' : row.type === 2 ? '执行文件' : row.type === 5 ? '端口释放' : '容器' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="用途" min-width="120" show-overflow-tooltip>
                <template #default="{ row }">
                  <span style="color: var(--text-secondary);">{{ row.purpose || '-' }}</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="190" fixed="right" align="center">
                <template #default="{ $index }">
                  <el-button link type="primary" size="small" @click="configKind = 'start'; viewStep($index)">查看</el-button>
                  <el-button link type="primary" size="small" @click="configKind = 'start'; editStep($index)">编辑</el-button>
                  <el-button link type="info" size="small" @click="configKind = 'start'; copyStep($index)">复制</el-button>
                  <el-button link type="danger" size="small" @click="configKind = 'start'; removeStep($index)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="暂无启动配置，请点击右上角添加" :image-size="50" />
          </div>
        </div>

        <!-- 停止配置 -->
        <div class="config-card glass-card" style="flex: 3;">
          <div class="config-header">
            <span class="card-title">停止配置</span>
            <el-button link type="primary" :icon="Plus" size="small" @click="configKind = 'stop'; openStepDialog()">
              添加停止项
            </el-button>
          </div>
          <div class="config-table-wrapper">
            <el-table v-if="stopStepList.length > 0" :data="stopStepList" size="small" border>
              <el-table-column label="序号" type="index" width="60" align="center" />
              <el-table-column label="停止项名称" prop="name" min-width="140" show-overflow-tooltip />
              <el-table-column label="运行方式" width="100" align="center">
                <template #default="{ row }">
                  <el-tag
                    size="small"
                    :type="row.type === 1 ? 'primary' : row.type === 2 ? 'warning' : row.type === 5 ? 'danger' : 'info'"
                  >
                    {{ row.type === 1 ? '命令行' : row.type === 2 ? '执行文件' : row.type === 5 ? '端口释放' : '容器' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="用途" min-width="120" show-overflow-tooltip>
                <template #default="{ row }">
                  <span style="color: var(--text-secondary);">{{ row.purpose || '-' }}</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="190" fixed="right" align="center">
                <template #default="{ $index }">
                  <el-button link type="primary" size="small" @click="configKind = 'stop'; viewStep($index)">查看</el-button>
                  <el-button link type="primary" size="small" @click="configKind = 'stop'; editStep($index)">编辑</el-button>
                  <el-button link type="info" size="small" @click="configKind = 'stop'; copyStep($index)">复制</el-button>
                  <el-button link type="danger" size="small" @click="configKind = 'stop'; removeStep($index)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="暂无停止配置，请点击右上角添加" :image-size="50" />
          </div>
        </div>
      </template>

      <!-- 一键验证弹窗 -->
      <el-dialog
        v-model="verifyDialogVisible"
        title="一键验证"
        width="620px"
        :close-on-click-modal="false"
        :close-on-press-escape="false"
        :show-close="false"
        align-center
      >
        <div class="verify-dialog-body">
          <div class="verify-item-list">
            <div
              v-for="(item, idx) in verifyItems"
              :key="idx"
              class="verify-item-row"
              :class="{ 'verify-pass': item.status === 2, 'verify-fail': item.status === 3 }"
            >
              <div
                class="verify-item-progress"
                :style="{ width: item.progress + '%', backgroundColor: item.status === 3 ? '#fde2e2' : '#e1f3d8' }"
              />
              <span class="verify-item-index">{{ idx + 1 }}</span>
              <span class="verify-item-name">{{ item.name }}</span>
              <span class="verify-item-status">
                <template v-if="item.status === 1">
                  <el-icon class="is-loading" :size="18"><Loading /></el-icon>
                </template>
                <template v-else-if="item.status === 2">
                  <el-icon :size="18" color="#67C23A"><CircleCheck /></el-icon>
                  <span class="status-text success">验证通过</span>
                </template>
                <template v-else-if="item.status === 3">
                  <el-icon :size="18" color="#F56C6C"><CircleClose /></el-icon>
                  <span class="status-text fail">验证失败</span>
                </template>
                <span v-else class="status-text wait">等待中</span>
              </span>
              <span v-if="item.status === 3 && item.failReason" class="verify-item-reason">
                {{ item.failReason }}
              </span>
            </div>
          </div>
        </div>
        <template #footer>
          <div v-if="verifyDialogClosable">
            <template v-if="verifyOverallStatus === 1">
              <el-button type="success" :icon="CircleCheck" @click="handleVerifySave">通过并保存</el-button>
            </template>
            <template v-else>
              <el-button type="primary" @click="handleVerifySave">保存配置</el-button>
              <el-button @click="verifyDialogVisible = false">关闭</el-button>
            </template>
          </div>
          <span v-else class="verify-dialog-hint">验证进行中，请稍候...</span>
        </template>
      </el-dialog>

      <!-- 启动项编辑弹窗 -->
      <el-dialog
        v-model="stepDialogVisible"
        :title="dialogTitle"
        width="560px"
        :close-on-click-modal="false"
        align-center
      >
        <el-form :model="stepForm" label-width="100px" size="small" :disabled="isViewMode">
          <el-form-item :label="`${configKindLabel}项名称`" required :class="{ 'field-shake': shakeFields.includes('name') }">
            <el-input v-model="stepForm.name" placeholder="如 Redis" maxlength="100" show-word-limit />
          </el-form-item>
          <el-form-item label="运行方式" required :class="{ 'field-shake': shakeFields.includes('type') }">
            <el-select v-model="stepForm.type" placeholder="请选择" style="width: 100%">
              <el-option label="命令行" :value="1" />
              <el-option label="执行文件" :value="2" />
              <el-option v-if="configKind === 'stop'" label="端口释放" :value="5" />
              <el-option label="容器" :value="4" />
            </el-select>
          </el-form-item>
          <el-form-item v-if="stepForm.type !== 4 && stepForm.type !== 5" label="执行路径" required :class="{ 'field-shake': shakeFields.includes('path') }">
            <el-input v-model="stepForm.path" placeholder="如 F:\\projects\\my-app" maxlength="500" show-word-limit @blur="autoFixPathOnBlur('stepForm')" />
          </el-form-item>

          <!-- 命令行模式：多条命令 -->
          <template v-if="stepForm.type === 1">
            <el-form-item label="命令行命令" required :class="{ 'field-shake': shakeFields.includes('commands') }">
              <div class="command-list">
                <div v-for="(cmd, idx) in stepForm.commands" :key="idx" class="command-item">
                  <el-input v-model="stepForm.commands[idx]" placeholder="输入命令" maxlength="500" />
                  <el-button
                    v-if="stepForm.commands.length > 1"
                    type="danger"
                    :icon="Minus"
                    size="small"
                    circle
                    @click="removeCommand(idx)"
                  />
                </div>
                <el-button type="primary" :icon="Plus" size="small" text @click="addCommand">
                  添加命令
                </el-button>
              </div>
            </el-form-item>
          </template>

          <!-- 执行文件模式 -->
          <template v-else-if="stepForm.type === 2">
            <el-form-item label="执行文件" required :class="{ 'field-shake': shakeFields.includes('execFile') }">
              <el-input v-model="stepForm.execFile" placeholder="如 start.bat 或 app.exe" maxlength="200" show-word-limit />
            </el-form-item>
          </template>

          <!-- 容器模式：容器化命令 -->
          <template v-else-if="stepForm.type === 4">
            <el-form-item label="容器化命令" required :class="{ 'field-shake': shakeFields.includes('dockerCmd') }">
              <el-input
                v-model="stepForm.dockerCmd"
                type="textarea"
                :rows="3"
                placeholder="如 docker run -d --name redis -p 6379:6379 redis:latest"
                maxlength="1000"
                show-word-limit
              />
            </el-form-item>
          </template>

          <!-- 端口释放模式 -->
          <template v-else-if="stepForm.type === 5">
            <el-form-item label="端口号" required :class="{ 'field-shake': shakeFields.includes('port') }">
              <el-input v-model.number="stepForm.port" placeholder="如 5173" maxlength="5" />
            </el-form-item>
          </template>

          <el-form-item label="用途">
            <el-input v-model="stepForm.purpose" placeholder="如 缓存服务、后端API服务" maxlength="200" show-word-limit />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button v-if="!isViewMode" @click="stepDialogVisible = false">取消</el-button>
          <el-button v-if="!isViewMode" type="primary" @click="submitStep">确认</el-button>
          <el-button v-if="isViewMode" @click="stepDialogVisible = false">关闭</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, onBeforeUnmount } from 'vue'
import { onBeforeRouteLeave } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus, Check, DocumentChecked, CircleCheck, CircleClose, Loading, Minus, RefreshLeft
} from '@element-plus/icons-vue'
import {
  getProjectPage, updateProject, verifyProjectWithConfig
} from '@/api/dispatch'
import type { Project, ProjectQueryParams, PageResult, ProjectStep, ProjectVerifyResult } from '@/api/dispatch'

const projectList = ref<Project[]>([])
const selectedProject = ref<Project | null>(null)
const projectFilter = ref('')
const loading = ref(false)
const verifying = ref(false)
const saving = ref(false)
const currentOs = ref(localStorage.getItem('nexsphere_current_os') || 'windows')
const verifyItems = ref<any[]>([])
const verifyDialogVisible = ref(false)
const verifyDialogClosable = ref(false)
const verifyOverallStatus = ref(0)
const pageVerifyStatus = ref<number>(0)

const startStepList = ref<ProjectStep[]>([])
const stopStepList = ref<ProjectStep[]>([])
const configKind = ref<'start' | 'stop'>('start')
const stepList = computed(() => configKind.value === 'start' ? startStepList.value : stopStepList.value)
const originalStepsJson = ref('')

const stepDialogVisible = ref(false)
const isEditStep = ref(false)
const editStepIndex = ref(-1)
const isViewMode = ref(false)
const shakeFields = ref<string[]>([])

const stepForm = reactive({
  name: '',
  type: 1,
  path: '',
  commands: [''] as string[],
  execFile: '',
  dockerCmd: '',
  port: undefined as number | undefined,
  purpose: '',
  autoRun: true
})

const configKindLabel = computed(() => configKind.value === 'start' ? '启动' : '停止')

const dialogTitle = computed(() => {
  if (isViewMode.value) return `${configKindLabel.value}项详情`
  return isEditStep.value ? `编辑${configKindLabel.value}项` : `新增${configKindLabel.value}项`
})

const filteredProjects = computed(() => {
  const kw = projectFilter.value.trim().toLowerCase()
  if (!kw) return projectList.value
  return projectList.value.filter(p =>
    p.projectName.toLowerCase().includes(kw) ||
    p.projectCode.toLowerCase().includes(kw)
  )
})

const hasUnsavedChanges = computed(() => {
  if (!selectedProject.value) return false
  const current = JSON.stringify({
    startup: startStepList.value,
    stop: stopStepList.value
  })
  return current !== originalStepsJson.value
})

const displayVerifyStatus = computed(() => {
  if (!selectedProject.value) return 0
  return pageVerifyStatus.value
})

async function loadProjects() {
  loading.value = true
  try {
    const params: ProjectQueryParams = {
      pageNum: 1,
      pageSize: 999
    }
    const res = await getProjectPage(params) as unknown as PageResult<Project>
    projectList.value = res.records
  } finally {
    loading.value = false
  }
}

function selectProject(proj: Project) {
  if (selectedProject.value?.id === proj.id) {
    selectedProject.value = null
    startStepList.value = []
    stopStepList.value = []
    originalStepsJson.value = ''
    pageVerifyStatus.value = 0
    return
  }
  selectedProject.value = proj
  pageVerifyStatus.value = proj.verifyStatus ?? 0
  verifyItems.value = []
  try {
    startStepList.value = proj.startupStepsJson ? JSON.parse(proj.startupStepsJson) : []
    stopStepList.value = proj.stopStepsJson ? JSON.parse(proj.stopStepsJson) : []
  } catch {
    startStepList.value = []
    stopStepList.value = []
  }
  originalStepsJson.value = JSON.stringify({
    startup: startStepList.value,
    stop: stopStepList.value
  })
}

function openStepDialog(isEdit = false, index = -1, view = false) {
  isEditStep.value = isEdit
  editStepIndex.value = index
  isViewMode.value = view
  shakeFields.value = []
  if (isEdit && index >= 0) {
    const s = stepList.value[index]
    stepForm.name = s.name || ''
    stepForm.type = s.type || 1
    stepForm.path = s.path || ''
    stepForm.commands = s.commands && s.commands.length > 0 ? [...s.commands] : ['']
    stepForm.execFile = s.execFile || ''
    stepForm.dockerCmd = s.dockerCmd || ''
    stepForm.port = s.port || undefined
    stepForm.purpose = s.purpose || ''
    stepForm.autoRun = s.autoRun !== false
  } else {
    stepForm.name = ''
    stepForm.type = 1
    stepForm.path = ''
    stepForm.commands = ['']
    stepForm.execFile = ''
    stepForm.dockerCmd = ''
    stepForm.port = undefined
    stepForm.purpose = ''
    stepForm.autoRun = true
  }
  stepDialogVisible.value = true
}

function addCommand() {
  stepForm.commands.push('')
}

function removeCommand(idx: number) {
  stepForm.commands.splice(idx, 1)
}

function submitStep() {
  const fails: string[] = []
  if (!stepForm.name.trim()) fails.push('name')
  if (stepForm.type !== 4 && stepForm.type !== 5 && !stepForm.path.trim()) fails.push('path')
  if (stepForm.type === 1) {
    const validCmds = stepForm.commands.filter(c => c.trim())
    if (validCmds.length === 0) fails.push('commands')
  } else if (stepForm.type === 2) {
    if (!stepForm.execFile.trim()) fails.push('execFile')
  } else if (stepForm.type === 4) {
    if (!stepForm.dockerCmd.trim()) fails.push('dockerCmd')
  } else if (stepForm.type === 5) {
    if (!stepForm.port || stepForm.port < 1 || stepForm.port > 65535) fails.push('port')
  }
  if (fails.length > 0) {
    shakeFields.value = fails
    setTimeout(() => { shakeFields.value = [] }, 400)
    return
  }

  const data: ProjectStep = {
    name: stepForm.name.trim(),
    type: stepForm.type,
    path: stepForm.path.trim(),
    purpose: stepForm.purpose.trim(),
    autoRun: stepForm.autoRun
  }
  if (stepForm.type === 1) {
    data.commands = stepForm.commands.filter(c => c.trim()).map(c => c.trim())
  } else if (stepForm.type === 2) {
    data.execFile = stepForm.execFile.trim()
  } else if (stepForm.type === 4) {
    data.dockerCmd = stepForm.dockerCmd.trim()
  } else if (stepForm.type === 5) {
    data.port = stepForm.port
  }

  if (isEditStep.value && editStepIndex.value >= 0) {
    stepList.value[editStepIndex.value] = data
  } else {
    stepList.value.push(data)
  }
  stepDialogVisible.value = false
  pageVerifyStatus.value = 0
}

function viewStep(index: number) {
  openStepDialog(true, index, true)
}

function editStep(index: number) {
  openStepDialog(true, index, false)
}

function removeStep(index: number) {
  const label = configKind.value === 'start' ? '启动' : '停止'
  ElMessageBox.confirm(`确认删除该${label}项？删除后需保存配置才生效。`, '提示', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    stepList.value.splice(index, 1)
    pageVerifyStatus.value = 0
  }).catch(() => {})
}

function copyStep(index: number) {
  const source = stepList.value[index]
  const clone: ProjectStep = JSON.parse(JSON.stringify(source))
  stepList.value.splice(index + 1, 0, clone)
  pageVerifyStatus.value = 0
}

function handleRestore() {
  if (!selectedProject.value) return
  try {
    const original = JSON.parse(originalStepsJson.value)
    startStepList.value = original.startup || []
    stopStepList.value = original.stop || []
    pageVerifyStatus.value = selectedProject.value.verifyStatus ?? 0
    ElMessage.success('已复原至上次保存的状态')
  } catch {
    ElMessage.error('复原失败')
  }
}

async function handleSaveConfig() {
  if (!selectedProject.value) return
  saving.value = true
  try {
    const startupStepsJson = JSON.stringify(startStepList.value)
    const stopStepsJson = JSON.stringify(stopStepList.value)
    await updateProject({
      id: selectedProject.value.id,
      projectName: selectedProject.value.projectName,
      projectCode: selectedProject.value.projectCode,
      language: selectedProject.value.language,
      localPath: selectedProject.value.localPath,
      toolsJson: '[]',
      startupStepsJson,
      stopStepsJson,
      verifyStatus: pageVerifyStatus.value
    } as any)
    ElMessage.success('配置保存成功')
    originalStepsJson.value = JSON.stringify({
      startup: startStepList.value,
      stop: stopStepList.value
    })
    loadProjects()
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

async function handleVerify() {
  if (!selectedProject.value) return
  if (startStepList.value.length === 0 && stopStepList.value.length === 0) {
    ElMessage.warning('请先配置启动或停止操作步骤')
    return
  }

  verifying.value = true
  verifyDialogVisible.value = true
  verifyDialogClosable.value = false
  verifyOverallStatus.value = 0

  const allSteps = [...startStepList.value, ...stopStepList.value]
  verifyItems.value = allSteps.map((step, idx) => ({
    name: step.name + '验证',
    key: 'step_' + idx,
    progress: 0,
    status: 0,
    failReason: undefined,
    fixHint: undefined,
    relatedField: undefined
  }))

  try {
    const startupStepsJson = JSON.stringify(startStepList.value)
    const stopStepsJson = JSON.stringify(stopStepList.value)
    const res = await verifyProjectWithConfig(selectedProject.value.id, startupStepsJson, stopStepsJson) as unknown as ProjectVerifyResult
    const backendItems = res.items || []
    verifyOverallStatus.value = res.overallStatus
    pageVerifyStatus.value = res.overallStatus === 1 ? 1 : 2

    for (let i = 0; i < verifyItems.value.length; i++) {
      verifyItems.value[i].status = 1
      verifyItems.value[i].progress = 0

      // 进度条动画：0 -> 90% 在验证过程中
      for (let p = 10; p <= 90; p += 20) {
        verifyItems.value[i].progress = p
        await new Promise(r => setTimeout(r, 160))
      }

      const bi = backendItems.find(b => b.key === verifyItems.value[i].key)
      if (bi) {
        verifyItems.value[i].status = bi.status
        verifyItems.value[i].failReason = bi.failReason
        verifyItems.value[i].fixHint = bi.fixHint
      }
      verifyItems.value[i].progress = 100
    }
  } catch (e) {
    ElMessage.error('验证失败')
    pageVerifyStatus.value = 2
  } finally {
    verifying.value = false
    verifyDialogClosable.value = true
  }
}

async function handleVerifySave() {
  if (!selectedProject.value) return
  saving.value = true
  try {
    const startupStepsJson = JSON.stringify(startStepList.value)
    const stopStepsJson = JSON.stringify(stopStepList.value)
    await updateProject({
      id: selectedProject.value.id,
      projectName: selectedProject.value.projectName,
      projectCode: selectedProject.value.projectCode,
      language: selectedProject.value.language,
      localPath: selectedProject.value.localPath,
      toolsJson: '[]',
      startupStepsJson,
      stopStepsJson,
      verifyStatus: pageVerifyStatus.value
    } as any)
    ElMessage.success('配置保存成功')
    originalStepsJson.value = JSON.stringify({
      startup: startStepList.value,
      stop: stopStepList.value
    })
    verifyDialogVisible.value = false
    loadProjects()
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

function onOsChange(val: string) {
  localStorage.setItem('nexsphere_current_os', val)
}

function normalizePath(path: string): string {
  if (!path) return path
  if (currentOs.value === 'windows') {
    return path.replace(/\//g, '\\')
  }
  return path.replace(/\\/g, '/')
}

function autoFixPathOnBlur(pathRef: string) {
  if (pathRef === 'stepForm') {
    stepForm.path = normalizePath(stepForm.path)
  }
}

onMounted(() => {
  loadProjects()
  window.addEventListener('dispatch-tab-change', loadProjects)
})

onBeforeUnmount(() => {
  window.removeEventListener('dispatch-tab-change', loadProjects)
})

onBeforeRouteLeave(async (to, from, next) => {
  if (!hasUnsavedChanges.value) {
    next()
    return
  }
  try {
    await ElMessageBox.confirm('当前配置未保存，是否保存后再离开？', '提示', {
      confirmButtonText: '保存',
      cancelButtonText: '不保存',
      type: 'warning',
      distinguishCancelAndClose: true
    })
    await handleSaveConfig()
    next()
  } catch (action: any) {
    if (action === 'cancel') {
      next()
    } else {
      next(false)
    }
  }
})
</script>

<style scoped lang="scss">
.startup-config {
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
  gap: 12px;
}

.top-action-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  flex-shrink: 0;
}

.action-bar-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.project-tag-placeholder {
  font-size: 13px;
  color: var(--text-secondary);
}

.action-bar-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.empty-panel {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 0;
}

.config-card {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  padding: 12px 16px;
  overflow: hidden;
}

.config-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
  flex-shrink: 0;
}

.card-title {
  font-weight: 600;
  font-size: 15px;
  color: var(--text-primary);
}

.config-table-wrapper {
  flex: 1;
  min-height: 0;
  overflow: auto;
}

.field-shake {
  animation: field-shake 0.4s ease-in-out;
}

@keyframes field-shake {
  0%, 100% { transform: translateX(0); }
  20% { transform: translateX(-6px); }
  40% { transform: translateX(6px); }
  60% { transform: translateX(-4px); }
  80% { transform: translateX(4px); }
}

.verify-dialog-body {
  padding: 12px 0;
  font-size: 15px;
}

.verify-item-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.verify-item-row {
  position: relative;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 8px;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  overflow: hidden;

  &.verify-pass {
    border-color: #67C23A;
  }

  &.verify-fail {
    border-color: #F56C6C;
  }
}

.verify-item-progress {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 0%;
  transition: width 0.3s ease;
  z-index: 0;
  opacity: 0.6;
}

.verify-item-index {
  position: relative;
  z-index: 1;
  font-weight: 600;
  font-size: 15px;
  color: var(--text-secondary);
  min-width: 24px;
  text-align: center;
}

.verify-item-name {
  position: relative;
  z-index: 1;
  flex: 1;
  font-size: 15px;
  color: var(--text-primary);
  white-space: nowrap;
  min-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.verify-item-status {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 6px;
  min-width: 100px;
  justify-content: flex-end;
}

.verify-item-reason {
  position: relative;
  z-index: 1;
  flex-basis: 100%;
  width: 100%;
  margin-top: 4px;
  font-size: 13px;
  color: #F56C6C;
  line-height: 1.5;
}

.status-text {
  font-size: 14px;
  font-weight: 500;

  &.success {
    color: #67C23A;
  }

  &.fail {
    color: #F56C6C;
  }

  &.wait {
    color: var(--text-secondary);
  }
}

.verify-dialog-hint {
  font-size: 14px;
  color: var(--text-secondary);
}

.command-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 100%;
}

.command-item {
  display: flex;
  align-items: center;
  gap: 8px;

  .el-input {
    flex: 1;
  }
}

.is-loading {
  animation: rotating 2s linear infinite;
}

@keyframes rotating {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

@keyframes pulse-ring {
  0% { box-shadow: 0 0 0 0 rgba(103, 194, 58, 0.7); }
  70% { box-shadow: 0 0 0 10px rgba(103, 194, 58, 0); }
  100% { box-shadow: 0 0 0 0 rgba(103, 194, 58, 0); }
}

.pulse-animation {
  animation: pulse-ring 1.5s infinite;
}
</style>