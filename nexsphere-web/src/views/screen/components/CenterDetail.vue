<template>
  <div class="center-detail">
    <!-- 科技边框装饰 -->
    <div class="border-deco deco-tl"></div>
    <div class="border-deco deco-tr"></div>
    <div class="border-deco deco-bl"></div>
    <div class="border-deco deco-br"></div>
    <div class="center-ring"></div>

    <div class="detail-content">
      <MonitorDetail v-if="moduleKey === 'monitor'" :is-dark="isDark" />
      <DeviceDetail v-else-if="moduleKey === 'device'" :is-dark="isDark" />
      <ConfigDetail v-else-if="moduleKey === 'config'" :is-dark="isDark" />
      <AnalysisDetail v-else-if="moduleKey === 'analysis'" :is-dark="isDark" />
    </div>
  </div>
</template>

<script setup lang="ts">
import MonitorDetail from './details/MonitorDetail.vue'
import DeviceDetail from './details/DeviceDetail.vue'
import ConfigDetail from './details/ConfigDetail.vue'
import AnalysisDetail from './details/AnalysisDetail.vue'
import type { ModuleKey } from '../data/mockData'

defineProps<{
  moduleKey: ModuleKey
  isDark: boolean
}>()
</script>

<style scoped lang="scss">
.center-detail {
  position: relative;
  width: 100%;
  height: 100%;
  background: var(--sc-card-bg);
  border: 1px solid var(--sc-card-border);
  border-radius: 14px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  backdrop-filter: blur(8px);
  box-shadow: var(--sc-shadow);
}

/* 四角长条装饰 */
.border-deco {
  position: absolute;
  z-index: 2;
  pointer-events: none;

  &::before, &::after {
    content: '';
    position: absolute;
    background: var(--sc-primary);
    box-shadow: 0 0 8px var(--sc-primary);
  }

  &.deco-tl { top: 0; left: 0; &::before { width: 40px; height: 2px; } &::after { width: 2px; height: 40px; } }
  &.deco-tr { top: 0; right: 0; &::before { width: 40px; height: 2px; right: 0; } &::after { width: 2px; height: 40px; right: 0; } }
  &.deco-bl { bottom: 0; left: 0; &::before { width: 40px; height: 2px; bottom: 0; } &::after { width: 2px; height: 40px; bottom: 0; } }
  &.deco-br { bottom: 0; right: 0; &::before { width: 40px; height: 2px; right: 0; bottom: 0; } &::after { width: 2px; height: 40px; right: 0; bottom: 0; } }
}

/* 中心光环 */
.center-ring {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 300px;
  height: 300px;
  transform: translate(-50%, -50%);
  border: 1px solid var(--sc-primary);
  border-radius: 50%;
  opacity: 0.08;
  animation: ringPulse 4s ease-in-out infinite;
  pointer-events: none;

  &::before {
    content: '';
    position: absolute;
    inset: 40px;
    border: 1px solid var(--sc-secondary);
    border-radius: 50%;
    opacity: 0.5;
    animation: ringPulse 4s ease-in-out infinite 1s;
  }
}

@keyframes ringPulse {
  0%, 100% { transform: translate(-50%, -50%) scale(1); opacity: 0.05; }
  50% { transform: translate(-50%, -50%) scale(1.1); opacity: 0.12; }
}

.detail-content {
  position: relative;
  z-index: 1;
  flex: 1;
  padding: 16px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}
</style>
