<template>
  <div class="project-management">
    <!-- 顶部工具栏：搜索 + 新增按钮 -->
    <div class="search-bar glass-card">
      <div class="search-row">
        <el-input
          v-model="searchForm.keyword"
          placeholder="请输入项目名称或代号"
          clearable
          style="width: 220px"
        />
        <el-select
          :key="'search-source'"
          v-model="searchForm.source"
          placeholder="项目来源"
          clearable
          style="width: 140px"
        >
          <el-option
            v-for="item in sourceOptions"
            :key="'search-src-' + item.itemCode"
            :label="item.itemName"
            :value="Number(item.itemValue)"
          />
        </el-select>
        <el-select
          :key="'search-language'"
          v-model="searchForm.language"
          placeholder="开发语言"
          clearable
          style="width: 140px"
        >
          <el-option
            v-for="item in languageOptions"
            :key="'search-lang-' + item.itemCode"
            :label="item.itemName"
            :value="item.itemCode"
          />
        </el-select>
        <el-select
          :key="'search-verifyStatus'"
          v-model="searchForm.verifyStatus"
          placeholder="配置状态"
          clearable
          style="width: 140px"
        >
          <el-option label="未配置" :value="0" />
          <el-option label="验证通过" :value="1" />
          <el-option label="验证失败" :value="2" />
        </el-select>
        <el-select
          :key="'search-runStatus'"
          v-model="searchForm.runStatus"
          placeholder="运行状态"
          clearable
          style="width: 140px"
        >
          <el-option label="未运行" :value="0" />
          <el-option label="运行中" :value="1" />
        </el-select>
        <el-button @click="handleReset">重置</el-button>
        <div class="spacer" />
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增项目</el-button>
      </div>
    </div>

    <!-- 数据表格 -->
    <DataTable
      v-model:page-num="pagination.pageNum"
      v-model:page-size="pagination.pageSize"
      :total="pagination.total"
      :data="tableData"
      :loading="loading"
      @change="loadData()"
    >
      <el-table-column type="index" min-width="50" />
      <el-table-column prop="projectCode" label="项目代号" min-width="100" show-overflow-tooltip />
      <el-table-column prop="projectName" label="项目名称" min-width="140" show-overflow-tooltip />
      <el-table-column prop="source" label="项目来源" min-width="90">
        <template #default="{ row }">
          {{ getSourceLabel(row.source) }}
        </template>
      </el-table-column>
      <el-table-column prop="language" label="开发语言" min-width="100">
        <template #default="{ row }">
          <el-tag size="small" effect="plain">{{ row.language }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="verifyStatus" label="配置状态" min-width="100">
        <template #default="{ row }">
          <el-tag :type="getVerifyStatusTagType(row.verifyStatus)" size="small">
            {{ getVerifyStatusLabel(row.verifyStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="runStatus" label="运行状态" min-width="90">
        <template #default="{ row }">
          <el-tag :type="row.runStatus === 1 ? 'success' : 'info'" size="small" effect="plain">
            {{ row.runStatus === 1 ? '运行中' : '未运行' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="访问地址" min-width="140" show-overflow-tooltip>
        <template #default="{ row }">
          <a
            v-if="row.accessUrl"
            :href="normalizeUrl(row.accessUrl)"
            target="_blank"
            class="access-link"
          >{{ row.accessUrl }}</a>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="项目简介" min-width="120" show-overflow-tooltip />
      <el-table-column label="操作" min-width="360" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleAnalyze(row)">AI检测</el-button>
          <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          <el-button link type="primary" :icon="Folder" size="small" @click="openFileSet(row)">文件集</el-button>
        </template>
      </el-table-column>
    </DataTable>

    <!-- 新增/编辑项目弹窗 -->
    <el-dialog
      v-model="formVisible"
      :title="formTitle"
      draggable
      :close-on-click-modal="false"
      destroy-on-close
      width="1100px"
      top="3vh"
      @closed="shakeFields = []; originalForm = ''"
    >
      <el-form :model="form" label-width="100px" class="project-form">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="项目名称" required :class="{ 'field-shake': shakeFields.includes('projectName') }">
              <el-input v-model="form.projectName" placeholder="请输入项目名称" maxlength="50" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="项目代号" required :class="{ 'field-shake': shakeFields.includes('projectCode') }">
              <el-input v-model="form.projectCode" placeholder="请输入项目代号" :disabled="isEdit" maxlength="30" show-word-limit />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <FormSelect
              v-model="form.source"
              label="项目来源"
              required
              placeholder="请选择项目来源"
              select-key="select-source"
              :form-item-class="{ 'field-shake': shakeFields.includes('source') }"
            >
              <el-option
                v-for="item in sourceOptions"
                :key="'form-source-' + item.itemCode"
                :label="item.itemName"
                :value="Number(item.itemValue)"
              />
            </FormSelect>
          </el-col>
          <el-col :span="12">
            <FormSelect
              v-model="form.language"
              label="开发语言"
              placeholder="请选择开发语言"
              clearable
            >
              <el-option
                v-for="item in languageOptions"
                :key="'form-lang-' + item.itemCode"
                :label="item.itemName"
                :value="item.itemCode"
              />
            </FormSelect>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <FormSelect
              v-model="form.status"
              label="项目状态"
              placeholder="请选择项目状态"
              clearable
              select-key="select-status"
            >
              <el-option
                v-for="item in statusOptions"
                :key="'form-status-' + item.itemCode"
                :label="item.itemName"
                :value="Number(item.itemValue)"
              />
            </FormSelect>
          </el-col>
          <el-col :span="12">
            <el-form-item label="访问地址">
              <el-input v-model="form.accessUrl" placeholder="如 http://localhost:8080" maxlength="200" show-word-limit />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="项目路径">
          <el-input v-model="form.localPath" placeholder="如 F:\\projects\\my-app" maxlength="200" show-word-limit />
        </el-form-item>

        <el-form-item label="项目简介">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="2"
            placeholder="项目简介，限制200字以内"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注" />
        </el-form-item>

        <el-form-item label="README">
          <SimpleRichEditor v-model="form.readme" />
        </el-form-item>


      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="项目详情" close-on-click-modal width="920px" top="8vh">
      <div v-if="detailData" class="detail-content" @wheel.stop>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="项目代号">{{ detailData.projectCode }}</el-descriptions-item>
          <el-descriptions-item label="项目名称">{{ detailData.projectName }}</el-descriptions-item>
          <el-descriptions-item label="开发语言">{{ detailData.language }}</el-descriptions-item>
          <el-descriptions-item label="项目来源">{{ getSourceLabel(detailData.source) }}</el-descriptions-item>
          <el-descriptions-item label="配置状态">
            <el-tag :type="getVerifyStatusTagType(detailData.verifyStatus)" size="small">
              {{ getVerifyStatusLabel(detailData.verifyStatus) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="运行状态">
            <el-tag :type="detailData.runStatus === 1 ? 'success' : 'info'" size="small" effect="plain">
              {{ detailData.runStatus === 1 ? '运行中' : '未运行' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="访问地址">
            <a
              v-if="detailData.accessUrl"
              :href="normalizeUrl(detailData.accessUrl)"
              target="_blank"
              class="access-link"
            >{{ detailData.accessUrl }}</a>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="项目简介" :span="2">{{ detailData.description || '-' }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
        </el-descriptions>

        <section v-if="detailAnalysis" class="detail-analysis">
          <div class="detail-analysis-heading">
            <h4>项目技术画像</h4>
            <span>{{ formatAnalysisTime(detailAnalysis.analyzedAt) }}</span>
          </div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="架构">{{ detailAnalysis.architecture || '未识别' }}</el-descriptions-item>
            <el-descriptions-item label="开发语言">{{ detailAnalysis.language || '未识别' }}</el-descriptions-item>
            <el-descriptions-item label="框架与平台" :span="2">{{ detailAnalysis.frameworks.join('、') || '未识别' }}</el-descriptions-item>
            <el-descriptions-item label="运行环境">{{ detailAnalysis.runtimes.join('、') || '未声明' }}</el-descriptions-item>
            <el-descriptions-item label="构建工具">{{ detailAnalysis.buildTools.join('、') || '未识别' }}</el-descriptions-item>
            <el-descriptions-item label="数据库与缓存" :span="2">{{ detailAnalysis.databases.join('、') || '未识别' }}</el-descriptions-item>
          </el-descriptions>
          <p class="detail-analysis-summary">{{ detailAnalysis.summary }}</p>
          <el-table :data="detailAnalysis.dependencies" max-height="260" size="small" empty-text="没有依赖记录">
            <el-table-column prop="name" label="依赖名称" min-width="240" show-overflow-tooltip />
            <el-table-column prop="version" label="版本" min-width="150" show-overflow-tooltip />
            <el-table-column prop="scope" label="类型" min-width="120" show-overflow-tooltip />
            <el-table-column prop="source" label="来源文件" min-width="180" show-overflow-tooltip />
          </el-table>
          <div class="detail-analysis-method">{{ detailAnalysis.analysisMethod }}<span v-if="detailAnalysis.aiProvider"> · {{ detailAnalysis.aiProvider }}</span></div>
        </section>

        <div v-if="detailData.readme" class="detail-readme">
          <h4>README</h4>
          <div class="readme-content" v-html="detailData.readme" />
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="analysisVisible"
      :title="`${analysisProject?.projectName || ''} 技术识别`"
      width="900px"
      top="6vh"
      destroy-on-close
    >
      <div v-if="analysisData" v-loading="analysisLoading" class="analysis-content">
        <div class="analysis-summary">
          <div class="analysis-summary-copy">
            <strong>{{ analysisData.architecture || '项目结构待确认' }}</strong>
            <span>{{ analysisData.summary }}</span>
          </div>
          <el-tag :type="analysisData.aiProvider ? 'success' : 'info'" effect="plain">
            {{ analysisData.aiProvider ? `AI：${analysisData.aiProvider}` : '文件清单识别' }}
          </el-tag>
        </div>

        <el-descriptions :column="2" border>
          <el-descriptions-item label="开发语言">{{ analysisData.language || '未识别' }}</el-descriptions-item>
          <el-descriptions-item label="运行环境">{{ analysisData.runtimes.join('、') || '项目文件未声明' }}</el-descriptions-item>
          <el-descriptions-item label="框架与平台" :span="2">{{ analysisData.frameworks.join('、') || '未识别' }}</el-descriptions-item>
          <el-descriptions-item label="构建工具">{{ analysisData.buildTools.join('、') || '未识别' }}</el-descriptions-item>
          <el-descriptions-item label="数据库与缓存">{{ analysisData.databases.join('、') || '未识别' }}</el-descriptions-item>
          <el-descriptions-item label="模块" :span="2">{{ analysisData.modules.join('、') || '未识别' }}</el-descriptions-item>
          <el-descriptions-item label="入口文件" :span="2">{{ analysisData.entrypoints.join('、') || '未识别' }}</el-descriptions-item>
        </el-descriptions>

        <div class="analysis-dependencies">
          <div class="analysis-section-title">依赖清单 <span>{{ analysisData.dependencies.length }}</span></div>
          <el-table :data="analysisData.dependencies" max-height="300" size="small" empty-text="没有从项目清单中识别到依赖">
            <el-table-column prop="name" label="依赖名称" min-width="250" show-overflow-tooltip />
            <el-table-column prop="version" label="版本" min-width="150" show-overflow-tooltip />
            <el-table-column prop="scope" label="类型" min-width="120" show-overflow-tooltip />
            <el-table-column prop="source" label="来源文件" min-width="180" show-overflow-tooltip />
          </el-table>
        </div>
        <div class="analysis-footer">
          {{ analysisData.analysisMethod }} · 最近检测 {{ formatAnalysisTime(analysisData.analyzedAt) }}
        </div>
      </div>
      <template #footer>
        <el-button @click="analysisVisible = false">关闭</el-button>
        <el-button type="primary" :loading="analysisLoading" @click="analysisProject && handleAnalyze(analysisProject)">重新检测</el-button>
      </template>
    </el-dialog>

    <!-- 文件集弹窗 -->
    <el-dialog
      v-model="fileSetVisible"
      :title="`${fileSetProject?.projectName || ''} 文件集`"
      class="file-set-dialog"
      top="10vh"
      destroy-on-close
    >
      <div class="file-set-body">
        <div class="file-set-toolbar">
          <el-upload
            :action="uploadAction"
            :auto-upload="false"
            multiple
            :on-change="handleFileSetUpload"
            :show-file-list="false"
          >
            <el-button type="primary" :icon="Upload" size="small">上传文件</el-button>
          </el-upload>
        </div>
        <el-table :data="fileSetList" size="small" border height="360" style="margin-top: 8px">
          <el-table-column label="文件名" min-width="180" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="file-name-cell">
                <el-icon class="file-icon"><component :is="resolveFileIcon(row.fileName)" /></el-icon>
                <span>{{ row.fileName }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="分类" width="100" align="center">
            <template #default="{ row }">
              <el-tag size="small" effect="plain">{{ FILE_CATEGORY_NAMES[getFileCategory(row.fileName)] }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="大小" width="100" align="center">
            <template #default="{ row }">
              {{ formatFileSize(row.fileSize) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="220" align="center" fixed="right">
            <template #default="{ row }">
              <el-button v-if="isPreviewable(row.fileName)" link type="primary" size="small" :icon="View" @click="previewFile(row)">预览</el-button>
              <el-button link type="primary" size="small" :icon="Download" @click="downloadAttach(row)">下载</el-button>
              <el-button link type="danger" size="small" :icon="Delete" @click="deleteFileSetItem(row)">删除</el-button>
            </template>
          </el-table-column>
          <template #empty>
            <el-empty description="暂无文件" :image-size="60" />
          </template>
        </el-table>
      </div>
    </el-dialog>

    <!-- 文件预览弹窗 -->
    <el-dialog
      v-model="previewVisible"
      :title="previewData?.name || '预览'"
      class="file-set-dialog"
      top="6vh"
      destroy-on-close
      close-on-click-modal
    >
      <div v-if="previewData?.type === 'image'" class="preview-image-box">
        <el-image :src="previewData.url" fit="contain" style="max-width: 100%; max-height: 60vh;" />
      </div>
      <div v-else-if="previewData?.type === 'text'" class="preview-text-box">
        <pre>{{ previewData.content }}</pre>
      </div>
      <template #footer>
        <el-button @click="previewVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onBeforeUnmount, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus, Upload, Folder, View, Delete, Download, Close,
  Picture, Document, Grid, DataLine, Box, Headset, VideoPlay
} from '@element-plus/icons-vue'
import {
  getProjectPage, saveProject, updateProject, deleteProject, getProjectDetail, analyzeProject,
  getAttachmentList, uploadAttachment, deleteAttachment, downloadAttachmentUrl
} from '@/api/dispatch'
import type { Project, ProjectQueryParams, ProjectSaveParams, ProjectAnalysis, ProjectAnalysisResult, PageResult, Attachment } from '@/api/dispatch'
import { getFileCategory, formatFileSize, isPreviewable, isImageFile, isTextFile, FILE_CATEGORY_NAMES, getFileIcon } from '@/utils/file'
import DataTable from '@/components/DataTable.vue'
import FormSelect from '@/components/FormSelect.vue'
import SimpleRichEditor from '@/components/SimpleRichEditor.vue'
import { getDictItems } from '@/api/dict'
import type { DictItem } from '@/api/dict'

const loading = ref(false)
const tableData = ref<Project[]>([])
const formVisible = ref(false)
const detailVisible = ref(false)
const submitting = ref(false)
const isEdit = ref(false)
const formTitle = ref('新增项目')
const detailData = ref<Project | null>(null)
const analysisVisible = ref(false)
const analysisLoading = ref(false)
const analysisProject = ref<Project | null>(null)
const analysisData = ref<ProjectAnalysis | null>(null)
const detailAnalysis = computed<ProjectAnalysis | null>(() => {
  if (!detailData.value?.analysisJson) return null
  try {
    return JSON.parse(detailData.value.analysisJson) as ProjectAnalysis
  } catch {
    return null
  }
})
const shakeFields = ref<string[]>([])
const originalForm = ref<string>('')
const folderInputRef = ref<HTMLInputElement | null>(null)

const languageOptions = ref<DictItem[]>([])
const sourceOptions = ref<DictItem[]>([])
const statusOptions = ref<DictItem[]>([])
const scaleOptions = ref<DictItem[]>([])

const attachmentList = ref<Attachment[]>([])
const detailAttachments = ref<Attachment[]>([])
const uploadAction = ref('')

const iconMap: Record<string, any> = {
  Picture, Document, Grid, DataLine, Box, Headset, VideoPlay
}

function resolveFileIcon(filename: string) {
  const name = getFileIcon(filename)
  return iconMap[name] || Document
}

const fileSetVisible = ref(false)
const fileSetProject = ref<Project | null>(null)
const fileSetList = ref<Attachment[]>([])
const previewVisible = ref(false)
const previewData = ref<{ type: string; url: string; name: string; content?: string } | null>(null)

const searchForm = reactive<ProjectQueryParams>({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  language: undefined,
  source: undefined,
  verifyStatus: undefined,
  runStatus: undefined
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = reactive<ProjectSaveParams>({
  projectName: '',
  projectCode: '',
  language: '',
  source: 4,
  status: undefined,
  localPath: '',
  accessUrl: '',
  toolsJson: '[]',
  startupStepsJson: '[]',
  stopStepsJson: '[]',
  description: '',
  readme: '',
  remark: ''
})

async function loadDicts() {
  try {
    const [lang, src, st, sc] = await Promise.all([
      getDictItems('project_language') as unknown as DictItem[],
      getDictItems('project_source') as unknown as DictItem[],
      getDictItems('project_status') as unknown as DictItem[],
      getDictItems('project_scale') as unknown as DictItem[]
    ])
    languageOptions.value = lang
    sourceOptions.value = src
    statusOptions.value = st
    scaleOptions.value = sc
  } catch (e) {
    // ignore
  }
}

async function loadData(silent = false) {
  if (!silent) loading.value = true
  try {
    const params: ProjectQueryParams = {
      keyword: searchForm.keyword || undefined,
      language: searchForm.language,
      source: searchForm.source,
      verifyStatus: searchForm.verifyStatus,
      runStatus: searchForm.runStatus,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    const res = await getProjectPage(params) as unknown as PageResult<Project>
    tableData.value = res.records
    pagination.total = Number(res.total) || 0
  } finally {
    if (!silent) loading.value = false
  }
}

function handleReset() {
  searchForm.keyword = ''
  searchForm.language = undefined
  searchForm.source = undefined
  searchForm.verifyStatus = undefined
  searchForm.runStatus = undefined
}

watch(
  () => [searchForm.keyword, searchForm.language, searchForm.source, searchForm.verifyStatus, searchForm.runStatus],
  () => {
    pagination.pageNum = 1
    loadData()
  },
  { flush: 'post' }
)

function handleAdd() {
  isEdit.value = false
  formTitle.value = '新增项目'
  form.id = undefined
  form.projectName = ''
  form.projectCode = ''
  form.language = ''
  form.source = 4
  form.status = undefined
  form.localPath = ''
  form.accessUrl = ''
  form.toolsJson = '[]'
  form.startupStepsJson = '[]'
  form.stopStepsJson = '[]'
  form.description = ''
  form.readme = ''
  form.remark = ''
  shakeFields.value = []
  originalForm.value = JSON.stringify({ ...form })
  formVisible.value = true
}

function handleEdit(row: Project) {
  isEdit.value = true
  formTitle.value = '编辑项目'
  form.id = row.id
  form.projectName = row.projectName
  form.projectCode = row.projectCode
  form.language = row.language || ''
  form.source = row.source !== undefined ? Number(row.source) : 4
  form.status = row.status !== undefined ? Number(row.status) : undefined
  form.localPath = row.localPath || ''
  form.accessUrl = row.accessUrl || ''
  form.startupStepsJson = row.startupStepsJson || '[]'
  form.stopStepsJson = row.stopStepsJson || '[]'
  form.description = row.description || ''
  form.readme = row.readme || ''
  form.remark = row.remark || ''
  shakeFields.value = []
  originalForm.value = JSON.stringify({ ...form })
  formVisible.value = true
}

function downloadAttach(row: Attachment) {
  const url = downloadAttachmentUrl(row.id)
  const a = document.createElement('a')
  a.href = url
  a.download = row.fileName
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
}

async function deleteAttach(row: Attachment) {
  try {
    await ElMessageBox.confirm(`确认删除附件 ${row.fileName}？`, '二次确认', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteAttachment(row.id)
    ElMessage.success('删除成功')
  } catch (e) {
    // 取消
  }
}

async function handleDetail(row: Project) {
  try {
    const res = await getProjectDetail(row.id) as unknown as Project
    detailData.value = res
    detailVisible.value = true
  } catch (e) {
    // ignore
  }
}

async function handleAnalyze(row: Project) {
  analysisProject.value = row
  analysisData.value = null
  analysisVisible.value = true
  analysisLoading.value = true
  try {
    const result = await analyzeProject(row.id) as unknown as ProjectAnalysisResult
    analysisData.value = result
    await loadData(true)
    if (detailData.value?.id === row.id) {
      detailData.value = await getProjectDetail(row.id) as unknown as Project
    }
  } catch (error: any) {
    ElMessage.error(error?.message || '项目技术识别失败')
    if (!analysisData.value) analysisVisible.value = false
  } finally {
    analysisLoading.value = false
  }
}

function formatAnalysisTime(value: string) {
  return value ? value.replace('T', ' ').slice(0, 19) : '-'
}

async function handleDelete(row: Project) {
  if (row.runStatus === 1) {
    ElMessage.warning('项目运行中，请先停止后再删除')
    return
  }
  try {
    await ElMessageBox.confirm(
      `确认删除项目 ${row.projectName} (${row.projectCode})？`,
      '二次确认',
      { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning' }
    )
    await deleteProject(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    // 取消操作
  }
}

async function handleSubmit() {
  const fails: string[] = []
  if (!form.projectName) fails.push('projectName')
  if (!form.projectCode) fails.push('projectCode')
  if (!form.source) fails.push('source')
  if (fails.length > 0) {
    shakeFields.value = fails
    setTimeout(() => { shakeFields.value = [] }, 400)
    return
  }
  submitting.value = true
  try {
    const data: ProjectSaveParams = { ...form }
    if (isEdit.value) {
      await updateProject(data)
      ElMessage.success('保存成功')
    } else {
      await saveProject(data)
      ElMessage.success('新增成功')
    }
    formVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

function getSourceLabel(source: number | undefined): string {
  if (source === undefined) return '-'
  const item = sourceOptions.value.find(i => Number(i.itemValue) === source)
  return item ? item.itemName : String(source)
}

function getStatusLabel(status: number | undefined): string {
  if (status === undefined) return '-'
  const item = statusOptions.value.find(i => Number(i.itemValue) === status)
  return item ? item.itemName : String(status)
}

function getStatusTagType(status: number | undefined): string {
  if (status === undefined) return ''
  const map: Record<number, string> = { 1: 'info', 2: 'primary', 3: 'success', 4: 'warning', 5: 'danger' }
  return map[status] || ''
}

function getVerifyStatusLabel(verifyStatus: number | undefined): string {
  if (verifyStatus === undefined || verifyStatus === null) return '未配置'
  const map: Record<number, string> = { 0: '未配置', 1: '验证通过', 2: '验证失败' }
  return map[verifyStatus] ?? '未知'
}

function getVerifyStatusTagType(verifyStatus: number | undefined): string {
  if (verifyStatus === undefined || verifyStatus === null) return 'info'
  const map: Record<number, string> = { 0: 'info', 1: 'success', 2: 'danger' }
  return map[verifyStatus] || 'info'
}

function getScaleLabel(scale: number | undefined): string {
  if (scale === undefined) return '-'
  const item = scaleOptions.value.find(i => Number(i.itemValue) === scale)
  return item ? item.itemName : String(scale)
}

function normalizeUrl(url: string): string {
  if (!url) return ''
  if (/^https?:\/\//i.test(url)) return url
  return 'http://' + url
}

async function openFileSet(row: Project) {
  fileSetProject.value = row
  fileSetVisible.value = true
  await loadFileSet(row.id)
}

async function loadFileSet(projectId: string) {
  try {
    const res = await getAttachmentList('project', projectId) as unknown as Attachment[]
    fileSetList.value = res || []
  } catch (e) {
    fileSetList.value = []
  }
}

async function handleFileSetUpload(file: any) {
  if (!fileSetProject.value) return
  try {
    await uploadAttachment('project', fileSetProject.value.id, file.raw)
    ElMessage.success('上传成功')
    loadFileSet(fileSetProject.value.id)
  } catch (e) {
    ElMessage.error('上传失败')
  }
}

async function deleteFileSetItem(row: Attachment) {
  try {
    await ElMessageBox.confirm(`确认删除文件 ${row.fileName}？`, '二次确认', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteAttachment(row.id)
    ElMessage.success('删除成功')
    if (fileSetProject.value) loadFileSet(fileSetProject.value.id)
  } catch (e) {
    // 取消
  }
}

async function previewFile(row: Attachment) {
  const url = downloadAttachmentUrl(row.id)
  if (isImageFile(row.fileName)) {
    previewData.value = { type: 'image', url, name: row.fileName }
    previewVisible.value = true
    return
  }
  if (isTextFile(row.fileName)) {
    try {
      const resp = await fetch(url)
      const text = await resp.text()
      previewData.value = { type: 'text', url, name: row.fileName, content: text }
      previewVisible.value = true
    } catch (e) {
      ElMessage.error('预览失败')
    }
    return
  }
  if (isPdfFile(row.fileName)) {
    window.open(url, '_blank')
    return
  }
  ElMessage.info('该文件类型暂不支持预览，请下载后查看')
}

onMounted(() => {
  loadDicts()
  loadData()
  window.addEventListener('dispatch-tab-change', loadData)
})

onBeforeUnmount(() => {
  window.removeEventListener('dispatch-tab-change', loadData)
})
</script>

<style scoped lang="scss">
.project-management {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
  padding: var(--page-padding);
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

  .spacer {
    flex: 1;
  }
}

.project-form {
  max-height: 66vh;
  overflow-y: auto;
  padding-right: 20px;
}

.analysis-content {
  display: flex;
  flex-direction: column;
  gap: 18px;
  max-height: 70vh;
  overflow-y: auto;
  padding-right: 6px;
}

.detail-analysis {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 18px;
}

.detail-analysis-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;

  h4 {
    margin: 0;
    color: var(--text-primary);
    font-size: 16px;
  }

  span,
  .detail-analysis-method {
    color: var(--text-secondary);
    font-size: 12px;
  }
}

.detail-analysis-summary {
  margin: 0;
  color: var(--text-secondary);
  line-height: 1.6;
}

.detail-analysis-method {
  color: var(--text-secondary);
  font-size: 12px;
  text-align: right;
}

.analysis-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
  padding: 16px 18px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-card);
  background: var(--bg-secondary);

  .analysis-summary-copy {
    display: flex;
    flex-direction: column;
    gap: 6px;
    min-width: 0;
  }

  strong {
    color: var(--text-primary);
    font-size: 16px;
  }

  span {
    color: var(--text-secondary);
    line-height: 1.6;
  }
}

.analysis-dependencies {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.analysis-section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-primary);
  font-size: 15px;
  font-weight: 600;

  span {
    color: var(--text-secondary);
    font-size: 13px;
    font-weight: 400;
  }
}

.analysis-footer {
  color: var(--text-secondary);
  font-size: 12px;
  text-align: right;
}

.path-hint {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 4px;
  line-height: 1.4;
}

.attachment-section {
  .attachment-upload {
    display: flex;
    justify-content: flex-end;
    margin-bottom: 4px;
  }
}

.detail-content {
  max-height: 60vh;
  overflow-y: auto;
  padding-right: 8px;

  :deep(.el-descriptions__label) {
    min-width: 100px;
    white-space: nowrap;
  }
}

.detail-readme {
  margin-top: 16px;

  h4 {
    margin: 0 0 8px 0;
    font-size: 15px;
    font-weight: 600;
    color: var(--text-primary);
  }

  .readme-content {
    padding: 8px;
    border: 1px solid var(--border-color);
    border-radius: 8px;
    background: var(--bg-secondary);
    line-height: 1.6;

    :deep(p),
    :deep(div) {
      margin: 0;
      line-height: inherit;
    }
  }
}

.file-set-body {
  .file-set-toolbar {
    display: flex;
    justify-content: flex-end;
    margin-bottom: 4px;
  }

  .file-name-cell {
    display: flex;
    align-items: center;
    gap: 6px;
  }

  .file-icon {
    font-size: 16px;
    color: var(--el-color-primary);
  }
}

.preview-image-box {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 200px;
}

.preview-text-box {
  max-height: 60vh;
  overflow-y: auto;
  background: var(--bg-secondary);
  border-radius: 8px;
  padding: 16px;

  pre {
    margin: 0;
    white-space: pre-wrap;
    word-break: break-all;
    font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
    font-size: 13px;
    line-height: 1.6;
    color: var(--text-primary);
  }
}

.access-link {
  color: var(--color-primary);
  text-decoration: none;

  &:hover {
    text-decoration: underline;
  }
}
</style>
