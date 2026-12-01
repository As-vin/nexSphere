<template>
  <div class="detail-page">
    <div class="detail-header">
      <h3>系统配置参数</h3>
      <span class="sub">当前运行配置项一览</span>
    </div>
    <div class="config-grid">
      <div v-for="(c, i) in configDetailData.items" :key="i" class="config-card">
        <div class="config-key">{{ c.key }}</div>
        <div class="config-value">{{ c.value }}</div>
        <div class="config-desc">{{ c.desc }}</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { configDetailData } from '../../data/mockData'

defineProps<{ isDark: boolean }>()
</script>

<style scoped lang="scss">
.detail-page {
  display: flex;
  flex-direction: column;
  height: 100%;
  gap: 14px;
}

.detail-header {
  text-align: center;
  h3 { font-size: 20px; font-weight: 700; background: linear-gradient(90deg, var(--sc-primary), var(--sc-secondary)); -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text; margin: 0 0 4px; }
  .sub { font-size: 13px; color: var(--sc-text-secondary); }
}

.config-grid {
  flex: 1;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  align-content: start;
}

.config-card {
  background: var(--sc-card-bg);
  border: 1px solid var(--sc-card-border);
  border-radius: 8px;
  padding: 14px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  transition: all 0.3s;
  backdrop-filter: blur(4px);

  &:hover {
    border-color: var(--sc-primary);
    transform: translateY(-2px);
    box-shadow: 0 4px 16px var(--sc-glow);
  }

  .config-key {
    font-size: 11px;
    color: var(--sc-text-muted);
    font-family: 'Courier New', monospace;
  }

  .config-value {
    font-size: 20px;
    font-weight: 700;
    color: var(--sc-primary);
    text-shadow: 0 0 8px var(--sc-glow);
  }

  .config-desc {
    font-size: 12px;
    color: var(--sc-text-secondary);
  }
}
</style>
