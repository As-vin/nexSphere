<template>
  <div class="creative-workshop fade-in">
    <!-- 页面标题 -->
    <div class="page-header glass-card">
      <h3 class="page-title">
        <el-icon size="22" color="var(--accent-blue)"><MagicStick /></el-icon>
        创意工坊
      </h3>
      <p class="page-desc">创意工具集合，快速访问常用工具应用</p>
    </div>

    <!-- 卡片网格 -->
    <div class="card-grid">
      <!-- 工具卡片 -->
      <div
        v-for="item in workList"
        :key="item.id"
        class="work-card glass-card"
        @click="handleCardClick(item)"
      >
        <div class="card-cover">
          <img v-if="item.coverUrl" :src="item.coverUrl" :alt="item.title" class="cover-img" />
          <div v-else class="cover-default">
            <el-icon size="36" color="var(--text-muted)"><component :is="getWorkIcon(item.workType)" /></el-icon>
          </div>
          <div class="card-actions">
            <el-button link size="small" @click.stop="handleEdit(item)">
              <el-icon><Edit /></el-icon>
            </el-button>
            <el-button link size="small" type="danger" @click.stop="handleDelete(item)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>
        <div class="card-body">
          <h4 class="card-title">{{ item.title }}</h4>
          <p class="card-desc">{{ item.description || '暂无简介' }}</p>
          <div class="card-footer">
            <el-tag size="small" type="info">{{ getWorkTypeLabel(item.workType) }}</el-tag>
          </div>
        </div>
      </div>

      <!-- 新增卡片 -->
      <div class="work-card add-card glass-card" @click="handleAdd">
        <div class="add-content">
          <el-icon size="40" color="var(--text-muted)"><Plus /></el-icon>
          <span>添加工具</span>
        </div>
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="formVisible"
      :title="isEdit ? '编辑工具' : '新增工具'"
      draggable
      :close-on-click-modal="false"
      destroy-on-close
      width="560px"
    >
      <el-form :model="form" label-width="80px">
        <el-form-item label="工具标题" required class="input-focus-flow" :class="{ 'field-shake': shakeFields.includes('title') }">
          <el-input v-model="form.title" placeholder="请输入工具标题" />
        </el-form-item>
        <el-form-item label="工具简介">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入工具简介" />
        </el-form-item>
        <FormSelect v-model="form.workType" label="工具类型" required :form-item-class="{ 'field-shake': shakeFields.includes('workType') }">
          <el-option label="应用工具" value="application" />
          <el-option label="HTML工具" value="html" />
          <el-option label="外部链接" value="link" />
        </FormSelect>
        <el-form-item label="文件URL">
          <el-input v-model="form.fileUrl" placeholder="工具文件地址（如 HTML 文件路径）" />
        </el-form-item>
        <el-form-item label="文件名称">
          <el-input v-model="form.fileName" placeholder="上传的文件名" />
        </el-form-item>
        <el-form-item label="封面URL">
          <el-input v-model="form.coverUrl" placeholder="卡片封面图片地址（留空使用默认封面）" />
        </el-form-item>
        <el-form-item label="工具内容">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="工具内嵌内容（如 HTML 代码）" />
        </el-form-item>
        <el-form-item label="内置工具">
          <el-select v-model="form.toolKey" placeholder="选择内置工具（可选）" clearable>
            <el-option label="JSON 美化/格式化" value="json-formatter" />
            <el-option label="UUID 生成器" value="uuid-generator" />
            <el-option label="时间戳转换" value="timestamp-converter" />
            <el-option label="CRON 表达式构建器" value="cron-builder" />
          </el-select>
          <span class="form-tip">选择后点击卡片将直接打开内置工具页面</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :class="{ 'btn-ripple-active': formDirty }" :loading="submitting" @click="confirmSave($event)">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, MagicStick } from '@element-plus/icons-vue'
import { getWorkshopList, saveWorkshop, updateWorkshop, deleteWorkshop } from '@/api/workshop'
import type { CreativeWork } from '@/api/workshop'
import FormSelect from '@/components/FormSelect.vue'
import { triggerSuccessParticles } from '@/utils/animation'

const router = useRouter()

// ==================== 状态定义 ====================

const workList = ref<CreativeWork[]>([])
const formVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const shakeFields = ref<string[]>([])
const formDirty = ref(false)
let formInitial = ''

const form = reactive({
  id: '',
  title: '',
  description: '',
  workType: 'application',
  coverUrl: '',
  fileUrl: '',
  fileName: '',
  content: '',
  toolKey: '',
  status: 1
})

// ==================== 数据加载 ====================

async function loadData() {
  try {
    const list = await getWorkshopList() as unknown as CreativeWork[]
    workList.value = list
  } catch {
    // 错误已在拦截器处理
  }
}

// ==================== 卡片操作 ====================

function handleAdd() {
  isEdit.value = false
  form.id = ''
  form.title = ''
  form.description = ''
  form.workType = 'application'
  form.coverUrl = ''
  form.fileUrl = ''
  form.fileName = ''
  form.content = ''
  form.toolKey = ''
  form.status = 1
  shakeFields.value = []
  formDirty.value = false
  formInitial = JSON.stringify(form)
  formVisible.value = true
}

function handleEdit(item: CreativeWork) {
  isEdit.value = true
  form.id = item.id
  form.title = item.title
  form.description = item.description || ''
  form.workType = item.workType || 'application'
  form.coverUrl = item.coverUrl || ''
  form.fileUrl = item.fileUrl || ''
  form.fileName = item.fileName || ''
  form.content = item.content || ''
  form.toolKey = item.toolKey || ''
  form.status = item.status ?? 1
  shakeFields.value = []
  formDirty.value = false
  formInitial = JSON.stringify(form)
  formVisible.value = true
}

async function confirmSave(e: MouseEvent) {
  const errors: string[] = []
  if (!form.title) errors.push('title')
  if (!form.workType) errors.push('workType')

  if (errors.length > 0) {
    shakeFields.value = errors
    setTimeout(() => shakeFields.value = [], 400)
    return
  }

  submitting.value = true
  try {
    if (isEdit.value) {
      await updateWorkshop({
        id: form.id,
        title: form.title,
        description: form.description || undefined,
        workType: form.workType,
        coverUrl: form.coverUrl || undefined,
        fileUrl: form.fileUrl || undefined,
        fileName: form.fileName || undefined,
        content: form.content || undefined,
        toolKey: form.toolKey || undefined,
        status: form.status
      })
      ElMessage.success('更新成功')
    } else {
      await saveWorkshop({
        title: form.title,
        description: form.description || undefined,
        workType: form.workType,
        coverUrl: form.coverUrl || undefined,
        fileUrl: form.fileUrl || undefined,
        fileName: form.fileName || undefined,
        content: form.content || undefined,
        toolKey: form.toolKey || undefined,
        status: form.status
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

async function handleDelete(item: CreativeWork) {
  try {
    await ElMessageBox.confirm(
      `确认删除工具「${item.title}」？`,
      '删除确认',
      { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning' }
    )
    await deleteWorkshop(item.id)
    ElMessage.success('删除成功')
    loadData()
  } catch {
    // 取消操作
  }
}

// 内置工具路由映射
const builtinToolRoutes: Record<string, string> = {
  'json-formatter': '/workshop/tools/json-formatter',
  'uuid-generator': '/workshop/tools/uuid-generator',
  'timestamp-converter': '/workshop/tools/timestamp-converter',
  'cron-builder': '/workshop/tools/cron-builder'
}

function handleCardClick(item: CreativeWork) {
  // 优先检查内置工具标识
  if (item.toolKey && builtinToolRoutes[item.toolKey]) {
    router.push(builtinToolRoutes[item.toolKey])
    return
  }
  
  // 其他类型按原逻辑处理
  if (item.workType === 'link' && item.fileUrl) {
    window.open(item.fileUrl, '_blank')
  } else if (item.workType === 'html' && item.content) {
    // HTML 工具：在新窗口打开内嵌 HTML
    const blob = new Blob([item.content], { type: 'text/html' })
    const url = URL.createObjectURL(blob)
    window.open(url, '_blank')
    setTimeout(() => URL.revokeObjectURL(url), 5000)
  } else if (item.workType === 'application') {
    // 应用工具：如果有文件 URL 则打开
    if (item.fileUrl) {
      window.open(item.fileUrl, '_blank')
    } else {
      ElMessage.info(`工具「${item.title}」暂未配置`)
    }
  }
}

// ==================== 工具方法 ====================

function getWorkTypeLabel(type: string): string {
  const map: Record<string, string> = {
    application: '应用工具',
    html: 'HTML工具',
    link: '外部链接'
  }
  return map[type] || type
}

function getWorkIcon(type: string): any {
  return MagicStick
}

// ==================== 表单 dirty 检测 ====================

watch(() => JSON.stringify(form), (val) => {
  formDirty.value = val !== formInitial
})

// ==================== 生命周期 ====================

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.creative-workshop {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
  overflow-y: auto;
}

.page-header {
  padding: 16px 20px;
  margin-bottom: 20px;
  flex-shrink: 0;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0 0 4px;
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
}

.page-desc {
  margin: 0;
  font-size: 13px;
  color: var(--text-secondary);
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 20px;
  padding-bottom: 20px;
}

.work-card {
  display: flex;
  flex-direction: column;
  border-radius: var(--radius-base);
  overflow: hidden;
  cursor: pointer;
  transition: var(--transition-base);

  &:hover {
    transform: translateY(-3px);
    box-shadow: var(--shadow-glow);

    .card-actions {
      opacity: 1;
    }
  }
}

.card-cover {
  position: relative;
  width: 100%;
  height: 140px;
  overflow: hidden;
  background: var(--bg-secondary);
}

.cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-default {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--bg-secondary), var(--bg-primary));
}

.card-actions {
  position: absolute;
  top: 8px;
  right: 8px;
  display: flex;
  gap: 4px;
  opacity: 0;
  transition: var(--transition-base);
  background: oklch(0 0 0 / 0.5);
  border-radius: 6px;
  padding: 4px;

  :deep(.el-button) {
    color: #fff;

    &:hover {
      color: var(--accent-blue);
    }

    &.el-button--danger:hover {
      color: var(--color-danger);
    }
  }
}

.card-body {
  padding: 12px 14px;
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.card-title {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-desc {
  margin: 0;
  font-size: 12px;
  color: var(--text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  flex: 1;
}

.card-footer {
  margin-top: 4px;
}

.add-card {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 220px;
  border: 2px dashed var(--border-color);
  background: transparent;

  &:hover {
    border-color: var(--accent-blue);
    background: oklch(from var(--accent-blue) l c h / 0.03);
  }
}

.add-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  color: var(--text-muted);
  font-size: 14px;
}

.form-tip {
  margin-left: 12px;
  font-size: 12px;
  color: var(--text-muted);
}
</style>
