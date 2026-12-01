<template>
  <div class="simple-rich-editor">
    <div class="editor-toolbar">
      <el-tooltip content="粗体" placement="top">
        <button type="button" class="toolbar-btn font-btn" @click="exec('bold')">
          <span style="font-weight:bold">B</span>
        </button>
      </el-tooltip>
      <el-tooltip content="斜体" placement="top">
        <button type="button" class="toolbar-btn font-btn" @click="exec('italic')">
          <span style="font-style:italic">I</span>
        </button>
      </el-tooltip>
      <el-tooltip content="下划线" placement="top">
        <button type="button" class="toolbar-btn font-btn" @click="exec('underline')">
          <span style="text-decoration:underline">U</span>
        </button>
      </el-tooltip>
      <span class="toolbar-divider" />
      <el-tooltip content="字体颜色" placement="top">
        <el-color-picker v-model="foreColor" show-alpha size="small" @mousedown.prevent="saveSelection" @change="execColor('foreColor', $event)" />
      </el-tooltip>
      <span class="toolbar-divider" />
      <el-tooltip content="字体大小" placement="top">
        <el-select v-model="fontSize" size="small" style="width: 70px" @mousedown.prevent="saveSelection" @change="execSize">
          <el-option v-for="s in fontSizes" :key="s" :label="s + 'px'" :value="s" />
        </el-select>
      </el-tooltip>
      <span class="toolbar-divider" />
      <el-tooltip content="左对齐" placement="top">
        <button type="button" class="toolbar-btn font-btn" @click="exec('justifyLeft')">
          <span>左</span>
        </button>
      </el-tooltip>
      <el-tooltip content="居中" placement="top">
        <button type="button" class="toolbar-btn font-btn" @click="exec('justifyCenter')">
          <span>中</span>
        </button>
      </el-tooltip>
      <el-tooltip content="右对齐" placement="top">
        <button type="button" class="toolbar-btn font-btn" @click="exec('justifyRight')">
          <span>右</span>
        </button>
      </el-tooltip>
      <span class="toolbar-divider" />
      <el-tooltip content="有序列表" placement="top">
        <button type="button" class="toolbar-btn" @click="exec('insertOrderedList')">
          <el-icon><List /></el-icon>
        </button>
      </el-tooltip>
      <el-tooltip content="无序列表" placement="top">
        <button type="button" class="toolbar-btn" @click="exec('insertUnorderedList')">
          <el-icon><DataLine /></el-icon>
        </button>
      </el-tooltip>
    </div>
    <div
      ref="editorRef"
      class="editor-content"
      contenteditable="true"
      @input="onInput"
      @blur="onBlur"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, watch, nextTick, onMounted } from 'vue'
import { List, DataLine } from '@element-plus/icons-vue'

const props = defineProps<{
  modelValue?: string
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', val: string): void
}>()

const editorRef = ref<HTMLDivElement | null>(null)
const foreColor = ref('#000000')
const fontSize = ref(14)
const fontSizes = [12, 14, 16, 18, 20, 24, 28, 32]
const isInternalUpdate = ref(false)
let savedRange: Range | null = null

function saveSelection() {
  const sel = window.getSelection()
  if (sel && sel.rangeCount > 0) {
    savedRange = sel.getRangeAt(0).cloneRange()
  }
}

function restoreSelection() {
  if (savedRange) {
    const sel = window.getSelection()
    if (sel) {
      sel.removeAllRanges()
      sel.addRange(savedRange)
    }
  }
}

function wrapSelectionWithStyles(styles: Record<string, string>) {
  const sel = window.getSelection()
  if (!sel || sel.rangeCount === 0) return
  const range = sel.getRangeAt(0)
  if (range.collapsed) return

  const span = document.createElement('span')
  for (const [prop, value] of Object.entries(styles)) {
    ;(span.style as any)[prop] = value
  }

  const fragment = range.extractContents()
  span.appendChild(fragment)
  range.insertNode(span)

  // 重新选中包裹的内容
  const newRange = document.createRange()
  newRange.selectNodeContents(span)
  sel.removeAllRanges()
  sel.addRange(newRange)
}

function exec(cmd: string, val?: string) {
  restoreSelection()
  document.execCommand(cmd, false, val)
}

function execColor(cmd: string, color: string | null) {
  if (!color) return
  restoreSelection()
  const prop = cmd === 'foreColor' ? 'color' : 'backgroundColor'
  wrapSelectionWithStyles({ [prop]: color })
  onInput()
}

function execSize(size: number) {
  restoreSelection()
  wrapSelectionWithStyles({
    fontSize: size + 'px',
    lineHeight: (size * 1.6).toFixed(1) + 'px'
  })
  onInput()
}

function onInput() {
  if (editorRef.value) {
    isInternalUpdate.value = true
    emit('update:modelValue', editorRef.value.innerHTML)
    nextTick(() => {
      isInternalUpdate.value = false
    })
  }
}

function onBlur() {
  saveSelection()
  onInput()
}

function insertHtml(html: string) {
  if (editorRef.value) {
    editorRef.value.focus()
    document.execCommand('insertHTML', false, html)
    onInput()
  }
}

defineExpose({ insertHtml })

onMounted(() => {
  if (editorRef.value && props.modelValue) {
    editorRef.value.innerHTML = props.modelValue
  }
})

watch(() => props.modelValue, (val) => {
  if (isInternalUpdate.value) return
  if (editorRef.value && editorRef.value.innerHTML !== val) {
    editorRef.value.innerHTML = val || ''
  }
})
</script>

<style scoped lang="scss">
.simple-rich-editor {
  border: 1px solid var(--border-color);
  border-radius: 8px;
  overflow: hidden;
  background: var(--bg-primary);
  width: 538px;
}

.editor-toolbar {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  border-bottom: 1px solid var(--border-color);
  background: var(--bg-secondary);
  flex-wrap: wrap;
}

.toolbar-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border: none;
  border-radius: 4px;
  background: transparent;
  color: var(--text-primary);
  cursor: pointer;
  transition: background 0.2s;

  &:hover {
    background: var(--bg-hover);
  }

  &:active {
    background: var(--el-color-primary-light-8);
  }

  &.font-btn {
    width: 26px;
    font-size: 13px;
  }
}

.toolbar-divider {
  width: 1px;
  height: 18px;
  background: var(--border-color);
  margin: 0 2px;
}

.editor-content {
  min-height: 280px;
  max-height: 400px;
  overflow-y: auto;
  padding: 8px;
  line-height: 1.4;
  color: var(--text-primary);
  outline: none;

  &:empty::before {
    content: '在此输入内容...';
    color: var(--text-placeholder);
  }

  :deep(ul),
  :deep(ol) {
    padding-left: 20px;
    margin: 4px 0;
  }

  :deep(li) {
    margin: 4px 0;
  }

  :deep(div),
  :deep(p) {
    margin: 0;
  }
}
</style>
