<template>
  <div class="level-hint">等级按累计消费金额自动计算 费用区间即累计消费额度</div>
  <div class="level-card-grid">
    <div
      v-for="(level, index) in modelValue.levels"
      :key="level.code"
      class="level-card"
      :style="{ background: level.gradient }"
    >
      <!-- 头部：名称 + 删除 -->
      <div class="card-header">
        <div class="name-field">
          <el-input
            v-model="level.name"
            class="name-input"
            placeholder="等级名称"
            size="small"
            maxlength="8"
          />
          <div
            class="name-limit-hint"
            :class="{ warn: level.name.length >= 8, show: level.name.length >= 6 }"
          >
            {{ level.name.length }} / 8
          </div>
        </div>
        <button class="delete-btn" @click="removeLevel(index)">
          <el-icon><Close /></el-icon>
        </button>
      </div>

      <!-- 费用调节（横条形加减器） -->
      <div class="card-amount">
        <div class="amount-bar">
          <button class="bar-btn" :disabled="index === 0" @click="adjustAmount(index, -100)">-</button>
          <div class="bar-value">{{ formatAmount(level.minAmount) }}</div>
          <button class="bar-btn" :disabled="index === 0" @click="adjustAmount(index, 100)">+</button>
        </div>
      </div>

      <!-- 区间显示 -->
      <div class="card-range">{{ getRangeText(index) }}</div>

      <!-- 颜色选择 -->
      <div class="color-select-row">
        <button
          v-if="colorPalette.length > VISIBLE_COUNT"
          class="scroll-arrow"
          :disabled="getScrollIndex(level.code) <= 0"
          @click="scrollLeft(level.code)"
          title="向左滚动"
        >
          <el-icon><ArrowLeft /></el-icon>
        </button>

        <div
          class="color-scroll-viewport"
          @wheel="(e: WheelEvent) => onWheel(e, level.code)"
        >
          <div
            class="color-scroll-track"
            :style="getTrackStyle(level.code)"
          >
            <div
              v-for="color in colorPalette"
              :key="color.id"
              class="color-option"
              :class="{ active: level.gradient === color.gradient }"
              :style="{ background: color.gradient }"
              @click="selectColor(index, color.gradient)"
            ></div>
          </div>
        </div>

        <button
          v-if="colorPalette.length > VISIBLE_COUNT"
          class="scroll-arrow"
          :disabled="getScrollIndex(level.code) >= colorPalette.length - VISIBLE_COUNT"
          @click="scrollRight(level.code)"
          title="向右滚动"
        >
          <el-icon><ArrowRight /></el-icon>
        </button>
      </div>
    </div>

    <!-- 添加卡片 -->
    <div class="level-card add-card" @click="addLevel">
      <el-icon size="28"><Plus /></el-icon>
      <span>添加等级</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Close, Plus, ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
import { DEFAULT_COLORS } from '@/utils/color'
import { ref, watch, nextTick, onMounted } from 'vue'

interface LevelConfig {
  code: number
  name: string
  minAmount: number
  gradient: string
}

interface MemberLevelStrategy {
  levels: LevelConfig[]
}

interface CardColor {
  id: number
  gradient: string
}

const props = defineProps<{
  modelValue: MemberLevelStrategy
  colorPalette?: CardColor[]
}>()

const emit = defineEmits<{
  'update:modelValue': [val: MemberLevelStrategy]
}>()



function formatAmount(val: number): string {
  if (val >= 999999) return '不限'
  return String(Math.floor(val))
}

function getRangeText(index: number): string {
  const levels = props.modelValue.levels
  const currMin = levels[index]?.minAmount ?? 0
  const nextMin = levels[index + 1]?.minAmount

  if (index === 0) {
    if (nextMin !== undefined) {
      return `0 - ${formatAmount(nextMin)}`
    }
    return '0 以上'
  }

  if (nextMin !== undefined) {
    return `>${formatAmount(currMin)} - ${formatAmount(nextMin)}`
  }

  return `>${formatAmount(currMin)}`
}

function adjustAmount(index: number, delta: number) {
  if (index === 0) return // 第一档固定为0
  const levels = props.modelValue.levels.map(l => ({ ...l }))
  const newVal = Math.floor(levels[index].minAmount + delta)
  levels[index].minAmount = Math.max(0, newVal)
  // 重新排序（按 minAmount 升序，第一档始终在最前）
  const first = levels[0]
  const rest = levels.slice(1).sort((a, b) => a.minAmount - b.minAmount)
  // 去重：保证相邻档位的 minAmount 不相同
  for (let i = 1; i < rest.length; i++) {
    if (rest[i].minAmount <= rest[i - 1].minAmount) {
      rest[i].minAmount = rest[i - 1].minAmount + 100
    }
  }
  const sorted = [first, ...rest]
  sorted.forEach((l, i) => { l.code = i + 1 })
  emit('update:modelValue', { ...props.modelValue, levels: sorted })
}

function addLevel() {
  const levels = props.modelValue.levels.map(l => ({ ...l }))
  const lastMin = levels[levels.length - 1]?.minAmount || 0
  const newMin = lastMin + 500

  const defaultGradient = props.colorPalette?.[0]?.gradient || DEFAULT_COLORS.defaultGradient

  levels.push({
    code: levels.length + 1,
    name: '',
    minAmount: newMin,
    gradient: defaultGradient
  })
  levels.forEach((l, i) => { l.code = i + 1 })
  emit('update:modelValue', { ...props.modelValue, levels })
}

function removeLevel(index: number) {
  const levels = props.modelValue.levels.map(l => ({ ...l }))
  if (index < 0 || index >= levels.length) return
  if (levels.length <= 1) {
    // 至少保留一档
    return
  }
  levels.splice(index, 1)
  levels.forEach((l, i) => { l.code = i + 1 })
  emit('update:modelValue', { ...props.modelValue, levels })
}

function selectColor(index: number, gradient: string) {
  const levels = props.modelValue.levels.map(l => ({ ...l }))
  levels[index].gradient = gradient
  emit('update:modelValue', { ...props.modelValue, levels })
}

// ========== 颜色滚动控制 ==========
const VISIBLE_COUNT = 6
const ITEM_SIZE = 22
const ITEM_GAP = 8
const STEP = ITEM_SIZE + ITEM_GAP // 单次滚动步长 = 30px

const scrollMap = ref<Record<number, number>>({})

/** 获取某卡片的当前滚动索引 */
function getScrollIndex(code: number): number {
  return scrollMap.value[code] || 0
}

/** 限制滚动范围并赋值 */
function setScrollIndex(code: number, val: number) {
  const maxIndex = Math.max(0, (props.colorPalette?.length || 0) - VISIBLE_COUNT)
  scrollMap.value[code] = Math.max(0, Math.min(val, maxIndex))
}

/** 轨道样式（平滑过渡） */
function getTrackStyle(code: number) {
  const offset = getScrollIndex(code) * STEP
  return {
    transform: `translateX(-${offset}px)`,
    transition: 'transform 0.35s cubic-bezier(0.25, 0.1, 0.25, 1)'
  }
}

function scrollLeft(code: number) {
  setScrollIndex(code, getScrollIndex(code) - 1)
}

function scrollRight(code: number) {
  setScrollIndex(code, getScrollIndex(code) + 1)
}

function onWheel(e: WheelEvent, code: number) {
  const total = props.colorPalette?.length || 0
  if (total <= VISIBLE_COUNT) return
  e.preventDefault()
  const delta = e.deltaY > 0 ? 1 : -1
  setScrollIndex(code, getScrollIndex(code) + delta)
}

// 卡片删除/排序后清理无效的滚动状态
watch(
  () => props.modelValue.levels.map(l => l.code),
  (codes) => {
    const valid = new Set(codes)
    for (const key of Object.keys(scrollMap.value)) {
      if (!valid.has(Number(key))) {
        delete scrollMap.value[Number(key)]
      }
    }
  }
)
</script>

<style scoped lang="scss">
.level-hint {
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 12px;
  padding-left: 4px;
}

.level-card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 16px;
  align-items: stretch;
}

.level-card {
  border-radius: var(--radius-card);
  padding: 16px;
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-height: 200px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transition: transform 0.2s ease, box-shadow 0.2s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2);
  }
}

.card-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 8px;
  margin-top: 2px;
}

.name-field {
  display: flex;
  flex-direction: row;
  align-items: center;
  gap: 6px;
}

.name-limit-hint {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.7);
  line-height: 1;
  background: transparent;
  white-space: nowrap;
  opacity: 0;
  transition: opacity 0.2s ease;

  &.show {
    opacity: 1;
  }

  &.warn {
    color: #ff4d4f;
    font-weight: 600;
  }
}

.name-input {
  width: 180px;
  flex-shrink: 0;

  :deep(.el-input__wrapper) {
    background: transparent !important;
    box-shadow: none !important;
    border: none !important;
    --el-input-bg-color: transparent;
    border-radius: var(--radius-base);
    padding: 3px 8px;
  }

  :deep(.el-input__inner) {
    color: #fff;
    font-weight: 500;
    font-size: 16px;

    &::placeholder {
      color: rgba(255, 255, 255, 0.6);
      font-size: 14px;
    }
  }
}

.delete-btn {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(255, 255, 255, 0.8);
  background: transparent;
  border: none;
  border-radius: 50%;
  cursor: pointer;
  transition: background 0.2s ease, color 0.2s ease;

  &:hover {
    color: #fff;
    background: rgba(255, 255, 255, 0.25);
  }
}

.card-amount {
  display: flex;
  align-items: center;
  justify-content: center;
}

.amount-bar {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.2);
  border-radius: var(--radius-base);
  overflow: hidden;
  height: 38px;
  width: 100%;
  max-width: 200px;

  .bar-btn {
    width: 40px;
    height: 38px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 20px;
    font-weight: 300;
    cursor: pointer;
    background: rgba(255, 255, 255, 0.1);
    border: none;
    transition: background 0.2s;
    flex-shrink: 0;

    &:hover:not(:disabled) {
      background: rgba(255, 255, 255, 0.35);
    }

    &:disabled {
      opacity: 0.3;
      cursor: not-allowed;
    }
  }

  .bar-value {
    flex: 1;
    text-align: center;
    color: #fff;
    font-weight: 600;
    font-size: 16px;
    min-width: 80px;
    user-select: none;
  }
}

.card-range {
  text-align: center;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.9);
  font-weight: 600;
}

.color-select-row {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 18px;
}

.scroll-arrow {
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  background: rgba(255, 255, 255, 0.2);
  border: none;
  border-radius: 50%;
  color: #fff;
  cursor: pointer;
  transition: background 0.2s ease, opacity 0.2s ease;

  &:hover:not(:disabled) {
    background: rgba(255, 255, 255, 0.45);
  }

  &:disabled {
    opacity: 0.25;
    cursor: not-allowed;
  }
}

.color-scroll-viewport {
  width: 180px; // 6 * 22 + 5 * 8 = 172px + 4px 边距缓冲（恰好显示 6 个球，边缘发光不截断）
  overflow: hidden;
  flex-shrink: 0;
  padding: 5px 5px;
}

.color-scroll-track {
  display: flex;
  gap: 8px;
  will-change: transform;
}

.color-option {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  box-sizing: border-box;
  overflow: hidden;
  flex-shrink: 0;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  box-shadow: inset 0 0 0 2px rgba(255, 255, 255, 0.4);

  &:hover {
    transform: scale(1.15);
    box-shadow: inset 0 0 0 2px rgba(255, 255, 255, 0.8);
  }

  &.active {
    transform: scale(1.2);
    box-shadow: inset 0 0 0 2px #fff, 0 0 0 2px rgba(255, 255, 255, 0.3);
  }
}

.add-card {
  border: 2px dashed var(--border-color);
  background: transparent;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  min-height: 200px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: var(--transition-base);

  &:hover {
    border-color: var(--color-primary);
    color: var(--color-primary);
  }
}
</style>
