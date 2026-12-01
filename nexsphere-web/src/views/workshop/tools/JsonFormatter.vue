<template>
  <div class="tool-container fade-in">
    <div class="tool-header glass-card">
      <el-icon size="24" color="var(--accent-blue)"><Document /></el-icon>
      <h3>JSON 美化/格式化</h3>
      <p>格式化、压缩、验证 JSON 数据</p>
    </div>

    <div class="tool-content">
      <div class="input-section glass-card">
        <div class="section-header">
          <span>输入 JSON</span>
          <div class="action-btns">
            <el-button size="small" @click="handleFormat">格式化</el-button>
            <el-button size="small" @click="handleCompress">压缩</el-button>
            <el-button size="small" @click="handleClear">清空</el-button>
            <el-button size="small" @click="handleSample">示例</el-button>
          </div>
        </div>
        <el-input
          v-model="inputJson"
          type="textarea"
          :rows="12"
          placeholder="请输入 JSON 字符串..."
          class="code-input"
        />
        <div v-if="errorMsg" class="error-msg">
          <el-icon><WarningFilled /></el-icon>
          {{ errorMsg }}
        </div>
      </div>

      <div class="output-section glass-card">
        <div class="section-header">
          <span>输出结果</span>
          <el-button size="small" @click="handleCopy">复制</el-button>
        </div>
        <el-input
          v-model="outputJson"
          type="textarea"
          :rows="12"
          readonly
          class="code-output"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Document, WarningFilled } from '@element-plus/icons-vue'

const inputJson = ref('')
const outputJson = ref('')
const errorMsg = ref('')

function handleFormat() {
  if (!inputJson.value.trim()) {
    ElMessage.warning('请输入 JSON 字符串')
    return
  }
  try {
    const parsed = JSON.parse(inputJson.value)
    outputJson.value = JSON.stringify(parsed, null, 2)
    errorMsg.value = ''
  } catch (e: any) {
    errorMsg.value = `JSON 解析错误: ${e.message}`
    outputJson.value = ''
  }
}

function handleCompress() {
  if (!inputJson.value.trim()) {
    ElMessage.warning('请输入 JSON 字符串')
    return
  }
  try {
    const parsed = JSON.parse(inputJson.value)
    outputJson.value = JSON.stringify(parsed)
    errorMsg.value = ''
  } catch (e: any) {
    errorMsg.value = `JSON 解析错误: ${e.message}`
    outputJson.value = ''
  }
}

function handleClear() {
  inputJson.value = ''
  outputJson.value = ''
  errorMsg.value = ''
}

function handleSample() {
  inputJson.value = `{
  "name": "NexSphere",
  "version": "6.0",
  "modules": ["member", "device", "password", "workshop"],
  "config": {
    "debug": true,
    "port": 8080
  }
}`
}

function handleCopy() {
  if (!outputJson.value) {
    ElMessage.warning('没有可复制的内容')
    return
  }
  navigator.clipboard.writeText(outputJson.value).then(() => {
    ElMessage.success('已复制到剪贴板')
  })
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
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  flex: 1;

  @media (max-width: 1200px) {
    grid-template-columns: 1fr;
  }
}

.input-section,
.output-section {
  display: flex;
  flex-direction: column;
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

  .action-btns {
    display: flex;
    gap: 8px;
  }
}

.code-input,
.code-output {
  flex: 1;

  :deep(.el-textarea__inner) {
    font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
    font-size: 13px;
    line-height: 1.6;
    background: var(--bg-secondary);
    border: 1px solid var(--border-color);
  }
}

.code-output :deep(.el-textarea__inner) {
  background: oklch(from var(--color-success) l c h / 0.05);
}

.error-msg {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 10px;
  padding: 8px 12px;
  font-size: 12px;
  color: var(--color-danger);
  background: oklch(from var(--color-danger) l c h / 0.1);
  border-radius: var(--radius-base);
}
</style>
