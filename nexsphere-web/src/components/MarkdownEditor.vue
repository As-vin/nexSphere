<template>
  <div class="markdown-editor">
    <!-- 工具栏 -->
    <div class="md-toolbar">
      <el-tooltip content="标题1" placement="top"><el-button text size="small" @click="insertPrefix('# ')">H1</el-button></el-tooltip>
      <el-tooltip content="标题2" placement="top"><el-button text size="small" @click="insertPrefix('## ')">H2</el-button></el-tooltip>
      <el-tooltip content="标题3" placement="top"><el-button text size="small" @click="insertPrefix('### ')">H3</el-button></el-tooltip>
      <el-divider direction="vertical" />
      <el-tooltip content="粗体" placement="top"><el-button text size="small" @click="wrapSelection('**', '**')"><el-icon><MostlyCloudy /></el-icon></el-button></el-tooltip>
      <el-tooltip content="斜体" placement="top"><el-button text size="small" @click="wrapSelection('*', '*')"><span style="font-style:italic;font-weight:600">I</span></el-button></el-tooltip>
      <el-tooltip content="删除线" placement="top"><el-button text size="small" @click="wrapSelection('~~', '~~')"><el-icon><Delete /></el-icon></el-button></el-tooltip>
      <el-divider direction="vertical" />
      <el-tooltip content="引用" placement="top"><el-button text size="small" @click="insertPrefix('> ')"><el-icon><ChatLineSquare /></el-icon></el-button></el-tooltip>
      <el-tooltip content="无序列表" placement="top"><el-button text size="small" @click="insertPrefix('- ')"><el-icon><List /></el-icon></el-button></el-tooltip>
      <el-tooltip content="有序列表" placement="top"><el-button text size="small" @click="insertPrefix('1. ')"><el-icon><Finished /></el-icon></el-button></el-tooltip>
      <el-divider direction="vertical" />
      <el-tooltip content="代码块" placement="top"><el-button text size="small" @click="insertBlock('```\n', '\n```')">{ }</el-button></el-tooltip>
      <el-tooltip content="链接" placement="top"><el-button text size="small" @click="wrapSelection('[', '](url)')"><el-icon><Link /></el-icon></el-button></el-tooltip>
      <el-tooltip content="图片" placement="top"><el-button text size="small" @click="wrapSelection('![alt](', ')')"><el-icon><Picture /></el-icon></el-button></el-tooltip>
      <el-divider direction="vertical" />
      <el-tooltip :content="previewVisible ? '隐藏预览' : '显示预览'" placement="top">
        <el-button text size="small" @click="previewVisible = !previewVisible">
          <el-icon><View /></el-icon>
        </el-button>
      </el-tooltip>
    </div>

    <!-- 编辑区 -->
    <div class="md-body" :class="{ 'single-pane': !previewVisible }">
      <textarea
        ref="textareaRef"
        class="md-textarea"
        :value="modelValue"
        @input="onInput"
        @keydown.tab.prevent="onTab"
        @scroll="onTextareaScroll"
        placeholder="支持 Markdown 语法，实时预览..."
      />
      <div v-if="previewVisible" ref="previewRef" class="md-preview" v-html="previewHtml" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { MostlyCloudy, Delete, ChatLineSquare, List, Finished, Link, Picture, View } from '@element-plus/icons-vue'
import { md2html } from '@/utils/markdown'

const props = defineProps<{
  modelValue: string
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', val: string): void
}>()

const textareaRef = ref<HTMLTextAreaElement | null>(null)
const previewRef = ref<HTMLDivElement | null>(null)
const previewVisible = ref(true)

const previewHtml = computed(() => md2html(props.modelValue || ''))

let isSyncing = false
function onTextareaScroll() {
  if (isSyncing || !previewRef.value || !textareaRef.value) return
  isSyncing = true
  const ta = textareaRef.value
  const pv = previewRef.value
  const taMax = ta.scrollHeight - ta.clientHeight
  const pvMax = pv.scrollHeight - pv.clientHeight
  if (taMax > 0 && pvMax > 0) {
    const ratio = ta.scrollTop / taMax
    pv.scrollTop = ratio * pvMax
  }
  requestAnimationFrame(() => { isSyncing = false })
}

function onInput(e: Event) {
  const val = (e.target as HTMLTextAreaElement).value
  emit('update:modelValue', val)
}

function onTab() {
  insertText('  ')
}

function insertText(text: string) {
  const el = textareaRef.value
  if (!el) return
  const start = el.selectionStart
  const end = el.selectionEnd
  const val = props.modelValue || ''
  const newVal = val.slice(0, start) + text + val.slice(end)
  emit('update:modelValue', newVal)
  nextTick(() => {
    el.selectionStart = el.selectionEnd = start + text.length
    el.focus()
  })
}

function insertPrefix(prefix: string) {
  const el = textareaRef.value
  if (!el) return
  const start = el.selectionStart
  const end = el.selectionEnd
  const val = props.modelValue || ''
  const before = val.slice(0, start)
  const after = val.slice(end)
  const lineStart = before.lastIndexOf('\n') + 1
  const currentLine = val.slice(lineStart, end)
  const newLine = prefix + currentLine.replace(/^#{1,6}\s+|^>\s+|^-\s+|^\d+\.\s+/, '')
  const newVal = val.slice(0, lineStart) + newLine + after
  emit('update:modelValue', newVal)
  nextTick(() => {
    const pos = lineStart + newLine.length
    el.selectionStart = el.selectionEnd = pos
    el.focus()
  })
}

function wrapSelection(before: string, after: string) {
  const el = textareaRef.value
  if (!el) return
  const start = el.selectionStart
  const end = el.selectionEnd
  const val = props.modelValue || ''
  const selected = val.slice(start, end)
  const newVal = val.slice(0, start) + before + selected + after + val.slice(end)
  emit('update:modelValue', newVal)
  nextTick(() => {
    el.selectionStart = start + before.length
    el.selectionEnd = start + before.length + selected.length
    el.focus()
  })
}

function insertBlock(before: string, after: string) {
  const el = textareaRef.value
  if (!el) return
  const start = el.selectionStart
  const end = el.selectionEnd
  const val = props.modelValue || ''
  const selected = val.slice(start, end)
  const newVal = val.slice(0, start) + before + selected + after + val.slice(end)
  emit('update:modelValue', newVal)
  nextTick(() => {
    const pos = start + before.length + selected.length
    el.selectionStart = el.selectionEnd = pos
    el.focus()
  })
}

import { nextTick } from 'vue'
</script>

<style scoped lang="scss">
.markdown-editor {
  display: flex;
  flex-direction: column;
  border: 1px solid var(--border-color);
  border-radius: 8px;
  overflow: hidden;
  background: var(--bg-container);
  height: 100%;
}

.md-toolbar {
  display: flex;
  align-items: center;
  gap: 2px;
  padding: 6px 10px;
  border-bottom: 1px solid var(--border-color);
  background: var(--bg-secondary);
  flex-shrink: 0;
  flex-wrap: wrap;
}

.md-body {
  display: flex;
  flex: 1;
  min-height: 0;

  &.single-pane .md-textarea {
    width: 100%;
  }
}

.md-textarea {
  flex: 1;
  min-width: 0;
  height: 100%;
  min-height: 300px;
  border: none;
  outline: none;
  padding: 12px;
  font-family: 'Fira Code', 'Consolas', monospace;
  font-size: 14px;
  line-height: 1.7;
  resize: none;
  background: var(--bg-container);
  color: var(--text-primary);
  white-space: pre-wrap;
  overflow-wrap: break-word;
  overflow-x: hidden;
}

.md-preview {
  flex: 1;
  min-width: 0;
  height: 100%;
  padding: 12px 16px;
  overflow-y: auto;
  border-left: 1px solid var(--border-color);
  background: var(--bg-container);
  color: var(--text-primary);
  font-size: 14px;
  line-height: 1.8;

  :deep(h1) { font-size: 22px; margin: 12px 0 8px; font-weight: 600; }
  :deep(h2) { font-size: 19px; margin: 10px 0 6px; font-weight: 600; }
  :deep(h3) { font-size: 16px; margin: 8px 0 4px; font-weight: 600; }
  :deep(h4, h5, h6) { font-size: 14px; margin: 6px 0 4px; font-weight: 600; }
  :deep(p) { margin: 6px 0; }
  :deep(ul, ol) { margin: 6px 0; padding-left: 20px; }
  :deep(li) { margin: 3px 0; }
  :deep(blockquote) { margin: 8px 0; padding: 8px 12px; border-left: 3px solid var(--color-primary); background: var(--bg-secondary); border-radius: 0 6px 6px 0; color: var(--text-secondary); }
  :deep(pre) { margin: 8px 0; padding: 10px 12px; background: var(--bg-secondary); border-radius: 6px; overflow-x: auto; }
  :deep(code) { font-family: 'Fira Code', 'Consolas', monospace; font-size: 13px; background: var(--bg-secondary); padding: 2px 5px; border-radius: 4px; }
  :deep(pre code) { background: none; padding: 0; }
  :deep(img) { max-width: 100%; border-radius: 6px; margin: 8px 0; }
  :deep(a) { color: var(--color-primary); text-decoration: none; }
  :deep(hr) { border: none; border-top: 1px solid var(--border-color); margin: 12px 0; }
  :deep(del) { color: var(--text-muted); }
}
</style>
