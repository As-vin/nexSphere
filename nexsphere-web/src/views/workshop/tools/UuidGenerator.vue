<template>
  <div class="tool-container fade-in">
    <div class="tool-header glass-card">
      <el-icon size="24" color="var(--accent-blue)"><Key /></el-icon>
      <h3>UUID 生成器</h3>
      <p>批量生成 UUID v4</p>
    </div>

    <div class="tool-content">
      <div class="control-panel glass-card">
        <div class="control-row">
          <label>生成数量</label>
          <el-input-number v-model="count" :min="1" :max="100" />
        </div>
        <div class="control-row">
          <label>格式选项</label>
          <div class="format-options">
            <el-checkbox v-model="options.uppercase">大写</el-checkbox>
            <el-checkbox v-model="options.noHyphen">去除横线</el-checkbox>
            <el-checkbox v-model="options.withBraces">带花括号</el-checkbox>
          </div>
        </div>
        <div class="action-row">
          <el-button type="primary" @click="handleGenerate">生成 UUID</el-button>
          <el-button @click="handleCopyAll">复制全部</el-button>
          <el-button @click="handleClear">清空</el-button>
        </div>
      </div>

      <div class="result-panel glass-card">
        <div class="section-header">
          <span>生成结果 ({{ uuidList.length }} 个)</span>
          <el-button size="small" @click="handleCopyAll">复制</el-button>
        </div>
        <div class="uuid-list">
          <div v-for="(uuid, index) in uuidList" :key="index" class="uuid-item" @click="handleCopySingle(uuid)">
            <span class="uuid-index">{{ index + 1 }}</span>
            <span class="uuid-value">{{ uuid }}</span>
            <el-icon class="copy-icon"><DocumentCopy /></el-icon>
          </div>
          <div v-if="uuidList.length === 0" class="empty-tip">
            点击"生成 UUID"按钮开始生成
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Key, DocumentCopy } from '@element-plus/icons-vue'

const count = ref(5)
const uuidList = ref<string[]>([])
const options = reactive({
  uppercase: false,
  noHyphen: false,
  withBraces: false
})

function generateUUID(): string {
  // 使用 crypto API 生成更安全的 UUID v4
  const cryptoObj = window.crypto || (window as any).msCrypto
  if (cryptoObj) {
    const array = new Uint8Array(16)
    cryptoObj.getRandomValues(array)
    // 设置为版本 4
    array[6] = (array[6] & 0x0f) | 0x40
    // 设置为变体 1
    array[8] = (array[8] & 0x3f) | 0x80
    
    const hex = Array.from(array)
      .map(b => b.toString(16).padStart(2, '0'))
      .join('')
    
    let uuid = `${hex.slice(0, 8)}-${hex.slice(8, 12)}-${hex.slice(12, 16)}-${hex.slice(16, 20)}-${hex.slice(20)}`
    
    if (options.uppercase) uuid = uuid.toUpperCase()
    if (options.noHyphen) uuid = uuid.replace(/-/g, '')
    if (options.withBraces) uuid = `{${uuid}}`
    
    return uuid
  }
  
  // 降级方案
  let uuid = 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, c => {
    const r = Math.random() * 16 | 0
    const v = c === 'x' ? r : (r & 0x3 | 0x8)
    return v.toString(16)
  })
  
  if (options.uppercase) uuid = uuid.toUpperCase()
  if (options.noHyphen) uuid = uuid.replace(/-/g, '')
  if (options.withBraces) uuid = `{${uuid}}`
  
  return uuid
}

function handleGenerate() {
  uuidList.value = Array.from({ length: count.value }, () => generateUUID())
}

function handleCopyAll() {
  if (uuidList.value.length === 0) {
    ElMessage.warning('没有可复制的内容')
    return
  }
  const text = uuidList.value.join('\n')
  navigator.clipboard.writeText(text).then(() => {
    ElMessage.success(`已复制 ${uuidList.value.length} 个 UUID`)
  })
}

function handleCopySingle(uuid: string) {
  navigator.clipboard.writeText(uuid).then(() => {
    ElMessage.success('已复制')
  })
}

function handleClear() {
  uuidList.value = []
}
</script>

<style scoped lang="scss">
.tool-container {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: 20px;
  overflow-y: auto;
}

.tool-header {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  margin-bottom: 20px;

  h3 {
    margin: 0;
    font-size: 18px;
    font-weight: 600;
    color: var(--text-primary);
  }

  p {
    margin: 0;
    margin-left: auto;
    font-size: 13px;
    color: var(--text-secondary);
  }
}

.tool-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.control-panel {
  padding: 20px;
}

.control-row {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;

  label {
    font-size: 14px;
    color: var(--text-primary);
    min-width: 80px;
  }

  .format-options {
    display: flex;
    gap: 20px;
  }
}

.action-row {
  display: flex;
  gap: 12px;
  margin-top: 8px;
}

.result-panel {
  padding: 16px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
}

.uuid-list {
  max-height: 400px;
  overflow-y: auto;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-base);
  background: var(--bg-secondary);
}

.uuid-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 16px;
  cursor: pointer;
  transition: var(--transition-base);
  border-bottom: 1px solid var(--border-color);

  &:last-child {
    border-bottom: none;
  }

  &:hover {
    background: oklch(from var(--accent-blue) l c h / 0.08);

    .copy-icon {
      opacity: 1;
    }
  }

  .uuid-index {
    font-size: 12px;
    color: var(--text-muted);
    min-width: 24px;
  }

  .uuid-value {
    flex: 1;
    font-family: 'Consolas', 'Monaco', monospace;
    font-size: 14px;
    color: var(--text-primary);
    letter-spacing: 0.5px;
  }

  .copy-icon {
    opacity: 0;
    color: var(--accent-blue);
    transition: var(--transition-base);
  }
}

.empty-tip {
  padding: 40px;
  text-align: center;
  font-size: 13px;
  color: var(--text-muted);
}
</style>
