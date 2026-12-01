<template>
  <div class="color-palette">
    <div class="palette-list">
      <div
        v-for="(color, index) in modelValue.colors"
        :key="color.id"
        class="palette-item"
        draggable="true"
        @click="editColor(index)"
        @dragstart="handleDragStart($event, index)"
        @dragover="handleDragOver($event, index)"
        @drop="handleDrop($event, index)"
        @dragend="handleDragEnd"
      >
        <div class="color-circle" :style="{ background: color.gradient }">
          <el-icon class="edit-icon"><Edit /></el-icon>
        </div>
        <el-button
          link
          class="delete-btn"
          @click.stop="removeColor(index)"
        >
          <el-icon><Close /></el-icon>
        </el-button>
      </div>
      <div class="palette-item add-item" @click="addColor">
        <div class="color-circle add-circle">
          <el-icon size="20"><Plus /></el-icon>
        </div>
      </div>
    </div>

    <!-- 颜色编辑/新增弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="editingIndex >= 0 ? '编辑颜色' : '新增颜色'"
      width="360px"
      draggable
      append-to-body
      close-on-click-modal
      destroy-on-close
      class="color-edit-dialog"
    >
      <div class="dialog-body">
        <div class="preview-box" :style="{ background: previewGradient }"></div>
        <el-form label-width="80px" style="margin-top: 16px">
          <el-form-item label="起始色">
            <el-color-picker v-model="form.startColor" show-alpha />
          </el-form-item>
          <el-form-item label="结束色">
            <el-color-picker v-model="form.endColor" show-alpha />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmColor">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { Plus, Close, Edit } from '@element-plus/icons-vue'
import { parseGradient, DEFAULT_COLORS, toHex6 } from '@/utils/color'

interface CardColor {
  id: number
  gradient: string
}

interface ColorPaletteStrategy {
  colors: CardColor[]
}

const props = defineProps<{
  modelValue: ColorPaletteStrategy
}>()

const emit = defineEmits<{
  'update:modelValue': [val: ColorPaletteStrategy]
  'colorChanged': [payload: { oldGradient: string; newGradient: string }]
}>()

const dialogVisible = ref(false)
const editingIndex = ref(-1)
const dragIndex = ref(-1)

const form = reactive({
  startColor: DEFAULT_COLORS.primary,
  endColor: DEFAULT_COLORS.light
})

const previewGradient = computed(() => {
  return `linear-gradient(135deg, ${toHex6(form.startColor)}, ${toHex6(form.endColor)})`
})



function addColor() {
  editingIndex.value = -1
  form.startColor = DEFAULT_COLORS.primary
  form.endColor = DEFAULT_COLORS.light
  dialogVisible.value = true
}

function editColor(index: number) {
  editingIndex.value = index
  const color = props.modelValue.colors[index]
  const parsed = parseGradient(color.gradient)
  form.startColor = parsed.start
  form.endColor = parsed.end
  dialogVisible.value = true
}

function confirmColor() {
  const colors = props.modelValue.colors.map(c => ({ ...c }))
  const gradient = previewGradient.value
  let oldGradient: string | undefined
  if (editingIndex.value >= 0) {
    oldGradient = colors[editingIndex.value].gradient
    colors[editingIndex.value].gradient = gradient
  } else {
    const maxId = colors.reduce((max, c) => Math.max(max, c.id), 0)
    colors.push({ id: maxId + 1, gradient })
  }
  emit('update:modelValue', { ...props.modelValue, colors })
  if (oldGradient !== undefined && oldGradient !== gradient) {
    emit('colorChanged', { oldGradient, newGradient: gradient })
  }
  dialogVisible.value = false
}

function removeColor(index: number) {
  const colors = props.modelValue.colors.map(c => ({ ...c }))
  colors.splice(index, 1)
  emit('update:modelValue', { ...props.modelValue, colors })
}

// ========== 拖拽排序 ==========
function handleDragStart(e: DragEvent, index: number) {
  dragIndex.value = index
  if (e.dataTransfer) {
    e.dataTransfer.effectAllowed = 'move'
    e.dataTransfer.setData('text/plain', String(index))
  }
}

function handleDragOver(e: DragEvent, index: number) {
  e.preventDefault()
  if (e.dataTransfer) {
    e.dataTransfer.dropEffect = 'move'
  }
}

function handleDrop(e: DragEvent, dropIndex: number) {
  e.preventDefault()
  const fromIndex = dragIndex.value
  if (fromIndex === -1 || fromIndex === dropIndex) return

  const colors = props.modelValue.colors.map(c => ({ ...c }))
  const [moved] = colors.splice(fromIndex, 1)
  colors.splice(dropIndex, 0, moved)

  emit('update:modelValue', { ...props.modelValue, colors })
  dragIndex.value = -1
}

function handleDragEnd() {
  dragIndex.value = -1
}
</script>

<style scoped lang="scss">
.color-palette {
  padding: 8px 0;
}

.palette-list {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  align-items: flex-start;
}

.palette-item,
.add-item {
  min-height: 72px;
}

.palette-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  position: relative;

  &:hover .delete-btn {
    opacity: 1;
  }
}

.color-circle {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  box-sizing: border-box;
  overflow: hidden;
  box-shadow: inset 0 0 0 2px var(--border-color), 0 2px 8px rgba(0, 0, 0, 0.12);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  cursor: grab;

  &:active {
    cursor: grabbing;
  }

  &:hover {
    transform: scale(1.08);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  }
}

.edit-icon {
  color: #fff;
  opacity: 0;
  transition: opacity 0.2s ease;
  filter: drop-shadow(0 1px 2px rgba(0, 0, 0, 0.3));
}

.color-circle:hover .edit-icon {
  opacity: 1;
}

.add-circle {
  border: 2px dashed var(--border-color);
  background: transparent;
  color: var(--text-secondary);

  &:hover {
    border-color: var(--color-primary);
    color: var(--color-primary);
  }
}

.delete-btn {
  opacity: 0;
  transition: opacity 0.2s ease;
  padding: 2px;
  color: var(--text-secondary);

  &:hover {
    color: var(--color-danger);
  }
}

.preview-box {
  width: 100%;
  height: 80px;
  border-radius: var(--radius-card);
  border: 1px solid var(--border-color);
}
</style>

<style lang="scss">
.color-edit-dialog .el-dialog__body {
  padding-top: 10px;
  padding-bottom: 10px;
}
</style>
