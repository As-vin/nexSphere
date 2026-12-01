<template>
  <div class="kpi-card">
    <div class="label">{{ data.label }}</div>
    <div class="value-wrap">
      <span class="value">{{ formattedValue }}</span>
      <span class="unit">{{ data.unit }}</span>
    </div>
    <div class="trend" :class="{ up: data.trend > 0, down: data.trend < 0 }">
      <el-icon size="14"><component :is="data.trend > 0 ? ArrowUp : ArrowDown" /></el-icon>
      <span>{{ Math.abs(data.trend) }}%</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { ArrowUp, ArrowDown } from '@element-plus/icons-vue'

interface KpiItem {
  label: string
  value: number
  unit: string
  trend: number
}

const props = defineProps<{ data: KpiItem }>()

const formattedValue = computed(() => {
  const v = props.data.value
  if (v >= 10000) {
    return (v / 10000).toFixed(1) + 'w'
  }
  return v.toLocaleString()
})
</script>

<style scoped lang="scss">
.kpi-card {
  background: linear-gradient(135deg, rgba(0, 40, 80, 0.4) 0%, rgba(0, 20, 50, 0.3) 100%);
  border: 1px solid rgba(0, 180, 255, 0.1);
  border-radius: 8px;
  padding: 16px 20px;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    width: 3px;
    height: 100%;
    background: linear-gradient(180deg, var(--accent-blue), transparent);
  }

  &:hover {
    border-color: rgba(0, 180, 255, 0.3);
    box-shadow: 0 0 16px rgba(0, 150, 255, 0.1);
  }
}

.label {
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.value-wrap {
  display: flex;
  align-items: baseline;
  gap: 4px;
  margin-bottom: 6px;
}

.value {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  font-family: 'Courier New', monospace;
}

.unit {
  font-size: 12px;
  color: var(--text-secondary);
}

.trend {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  background: rgba(255, 255, 255, 0.05);

  &.up {
    color: #67c23a;
  }

  &.down {
    color: #f56c6c;
  }
}
</style>
