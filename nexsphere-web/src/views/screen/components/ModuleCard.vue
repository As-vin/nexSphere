<template>
  <div
    class="module-card"
    :class="{ active: active }"
    @click="emit('select', data.key)"
  >
    <!-- 科技边框装饰 -->
    <div class="corner c-tl"></div>
    <div class="corner c-tr"></div>
    <div class="corner c-bl"></div>
    <div class="corner c-br"></div>
    <div class="scan-line" v-if="active"></div>

    <div class="card-header">
      <div class="icon-wrap">
        <el-icon size="20"><component :is="iconMap[data.icon]" /></el-icon>
      </div>
      <span class="name">{{ data.name }}</span>
      <!-- 迷你 Sparkline -->
      <svg class="sparkline" viewBox="0 0 60 20" preserveAspectRatio="none">
        <polyline
          fill="none"
          :stroke="active ? 'var(--sc-primary)' : 'var(--sc-text-muted)'"
          stroke-width="1.5"
          :points="sparkPoints"
        />
        <circle
          v-if="spark && spark.length"
          :cx="58"
          :cy="20 - (spark[spark.length-1] / maxSpark * 18) - 1"
          r="2"
          :fill="active ? 'var(--sc-primary)' : 'var(--sc-text-muted)'"
        />
      </svg>
    </div>

    <div class="card-body">
      <div v-for="(b, i) in data.briefs" :key="i" class="brief-item">
        <span class="brief-label">{{ b.label }}</span>
        <span class="brief-value">
          {{ b.value }}
          <small v-if="b.unit">{{ b.unit }}</small>
        </span>
      </div>
    </div>

    <!-- 底部动态条 -->
    <div class="bottom-bar">
      <div class="bar-fill" :style="{ width: active ? '100%' : '60%' }"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import {
  OfficeBuilding, VideoCamera, Goods, Cpu, SetUp, TrendCharts
} from '@element-plus/icons-vue'
import type { ModuleBrief } from '../data/mockData'

const iconMap: Record<string, any> = {
  OfficeBuilding, VideoCamera, Goods, Cpu, SetUp, TrendCharts
}

const props = defineProps<{
  data: ModuleBrief
  active: boolean
  spark?: number[]
}>()

const emit = defineEmits<{
  select: [key: string]
}>()

const maxSpark = computed(() => {
  if (!props.spark || !props.spark.length) return 100
  return Math.max(...props.spark) * 1.1
})

const sparkPoints = computed(() => {
  if (!props.spark || !props.spark.length) return ''
  return props.spark.map((v, i) => {
    const x = (i / (props.spark!.length - 1)) * 58 + 1
    const y = 20 - (v / maxSpark.value * 18) - 1
    return `${x},${y}`
  }).join(' ')
})
</script>

<style scoped lang="scss">
.module-card {
  position: relative;
  background: var(--sc-card-bg);
  border: 1px solid var(--sc-card-border);
  border-radius: 10px;
  padding: 14px;
  cursor: pointer;
  transition: all 0.35s ease;
  overflow: hidden;
  backdrop-filter: blur(8px);
  display: flex;
  flex-direction: column;
  gap: 10px;
  box-shadow: var(--sc-shadow);

  &:hover {
    border-color: var(--sc-primary);
    transform: translateY(-2px);
    box-shadow: 0 8px 28px var(--sc-glow);
  }

  &.active {
    border-color: var(--sc-primary);
    box-shadow: 0 0 24px var(--sc-glow-strong), inset 0 0 20px var(--sc-glow);

    .icon-wrap {
      background: linear-gradient(135deg, var(--sc-primary), var(--sc-secondary));
      color: #fff;
      box-shadow: 0 0 12px var(--sc-glow);
    }

    .corner::before, .corner::after {
      background: var(--sc-primary);
      box-shadow: 0 0 6px var(--sc-primary);
    }

    .bottom-bar .bar-fill {
      background: linear-gradient(90deg, var(--sc-primary), var(--sc-secondary));
    }
  }
}

/* 四角装饰 */
.corner {
  position: absolute;
  width: 8px;
  height: 8px;
  z-index: 2;

  &::before, &::after {
    content: '';
    position: absolute;
    background: var(--sc-text-muted);
    transition: all 0.3s;
  }

  &.c-tl { top: 0; left: 0; &::before { width: 2px; height: 100%; } &::after { width: 100%; height: 2px; } }
  &.c-tr { top: 0; right: 0; &::before { width: 2px; height: 100%; right: 0; } &::after { width: 100%; height: 2px; } }
  &.c-bl { bottom: 0; left: 0; &::before { width: 2px; height: 100%; bottom: 0; } &::after { width: 100%; height: 2px; bottom: 0; } }
  &.c-br { bottom: 0; right: 0; &::before { width: 2px; height: 100%; right: 0; bottom: 0; } &::after { width: 100%; height: 2px; bottom: 0; right: 0; } }
}

/* 扫描线 */
.scan-line {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 2px;
  background: linear-gradient(90deg, transparent, var(--sc-primary), transparent);
  animation: scanMove 3s linear infinite;
  z-index: 3;
}

@keyframes scanMove {
  0% { transform: translateY(0); opacity: 0; }
  10% { opacity: 1; }
  90% { opacity: 1; }
  100% { transform: translateY(200px); opacity: 0; }
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  z-index: 1;
}

.icon-wrap {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: var(--sc-card-bg);
  border: 1px solid var(--sc-card-border);
  color: var(--sc-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
  flex-shrink: 0;
}

.name {
  font-size: 14px;
  font-weight: 700;
  color: var(--sc-text-primary);
  flex: 1;
}

.sparkline {
  width: 50px;
  height: 18px;
  flex-shrink: 0;
  opacity: 0.6;
}

.card-body {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 6px;
  z-index: 1;
}

.brief-item {
  display: flex;
  flex-direction: column;
  gap: 1px;
}

.brief-label {
  font-size: 10px;
  color: var(--sc-text-muted);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.brief-value {
  font-size: 16px;
  font-weight: 700;
  color: var(--sc-text-primary);
  font-family: 'Courier New', monospace;

  small {
    font-size: 10px;
    font-weight: 400;
    color: var(--sc-text-muted);
    margin-left: 2px;
  }
}

.bottom-bar {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: var(--sc-card-border);
  z-index: 1;

  .bar-fill {
    height: 100%;
    width: 60%;
    background: var(--sc-text-muted);
    transition: all 0.6s ease;
  }
}
</style>
