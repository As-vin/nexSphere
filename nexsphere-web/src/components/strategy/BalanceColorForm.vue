<template>
  <div class="color-list">
    <div v-for="(range, index) in modelValue.ranges" :key="index" class="color-item">
      <el-row :gutter="12" align="middle">
        <el-col :span="5">
          <el-input-number v-model="range.min" :precision="2" placeholder="最小值" style="width: 100%" />
        </el-col>
        <el-col :span="1" style="text-align: center">-</el-col>
        <el-col :span="5">
          <el-input-number v-model="range.max" :precision="2" placeholder="最大值" style="width: 100%" @change="onMaxChange(index)" />
        </el-col>
        <el-col :span="4">
          <el-color-picker v-model="range.color" show-alpha />
        </el-col>
        <el-col :span="5">
          <span class="preview-balance" :style="{ color: range.color }">
            {{ previewBalance(range.min, range.max) }}
          </span>
        </el-col>
        <el-col :span="4">
          <el-button link type="danger" @click="removeColorRange(index)">
            <el-icon><Delete /></el-icon>删除
          </el-button>
        </el-col>
      </el-row>
    </div>
    <el-button link type="primary" @click="addColorRange">
      <el-icon><Plus /></el-icon>添加区间
    </el-button>
  </div>
</template>

<script setup lang="ts">
import { Delete, Plus } from '@element-plus/icons-vue'
import { DEFAULT_COLORS } from '@/utils/color'

interface ColorRange {
  min: number
  max: number
  color: string
}

interface BalanceColorStrategy {
  ranges: ColorRange[]
}

const props = defineProps<{
  modelValue: BalanceColorStrategy
}>()

const emit = defineEmits<{
  'update:modelValue': [val: BalanceColorStrategy]
}>()

function previewBalance(min: number, max: number) {
  return '¥' + ((min + max) / 2).toFixed(2)
}

function addColorRange() {
  const ranges = props.modelValue.ranges
  const lastRange = ranges[ranges.length - 1]
  const newMin = lastRange ? Number((lastRange.max + 0.01).toFixed(2)) : 0
  const newMax = lastRange ? Number((newMin + 100).toFixed(2)) : 100
  const newRange = { min: newMin, max: newMax, color: DEFAULT_COLORS.primary }
  emit('update:modelValue', { ...props.modelValue, ranges: [...ranges, newRange] })
}

function removeColorRange(index: number) {
  const ranges = [...props.modelValue.ranges]
  ranges.splice(index, 1)
  emit('update:modelValue', { ...props.modelValue, ranges })
}

function onMaxChange(index: number) {
  const ranges = props.modelValue.ranges
  if (index < ranges.length - 1) {
    const nextMin = Number((Number(ranges[index].max) + 0.01).toFixed(2))
    if (ranges[index + 1].min !== nextMin) {
      const newRanges = [...ranges]
      newRanges[index + 1] = { ...newRanges[index + 1], min: nextMin }
      emit('update:modelValue', { ...props.modelValue, ranges: newRanges })
    }
  }
}
</script>

<style scoped lang="scss">
.preview-balance {
  font-weight: 700;
  font-size: 15px;
  min-width: 80px;
  display: inline-block;
  text-align: center;
}
</style>
