<template>
  <div class="screen-page" :style="themeVars">
    <!-- 背景装饰层 -->
    <div class="bg-grid"></div>
    <div class="bg-glow"></div>

    <ScreenHeader :is-dark="isDark" @toggle-theme="toggleTheme" />

    <main class="screen-body">
      <!-- 上中：设备 -->
      <ModuleCard
        class="area-device"
        :data="deviceModule"
        :active="activeModule === 'device'"
        :spark="sparkData.device"
        @select="onSelect"
      />
      <!-- 左中：数据分析 -->
      <ModuleCard
        class="area-analysis"
        :data="analysisModule"
        :active="activeModule === 'analysis'"
        :spark="sparkData.analysis"
        @select="onSelect"
      />
      <!-- 中心：详情展示区 -->
      <CenterDetail
        class="area-center"
        :module-key="activeModule"
        :is-dark="isDark"
      />
      <!-- 右中：配置 -->
      <ModuleCard
        class="area-config"
        :data="configModule"
        :active="activeModule === 'config'"
        :spark="sparkData.config"
        @select="onSelect"
      />
      <!-- 底部：监控 + 实时流 -->
      <div class="area-bottom">
        <ModuleCard
          class="monitor-card"
          :data="monitorModule"
          :active="activeModule === 'monitor'"
          :spark="sparkData.monitor"
          @select="onSelect"
        />
        <div class="realtime-stream">
          <div class="stream-title">
            <span class="pulse-dot"></span>
            实时数据流
          </div>
          <div class="stream-items">
            <div
              v-for="(item, i) in realtimeList"
              :key="i"
              class="stream-item"
              :class="item.type"
            >
              <span class="s-time">{{ item.time }}</span>
              <span class="s-text">{{ item.content }}</span>
            </div>
          </div>
        </div>
        <div class="system-status">
          <div class="status-item">
            <el-icon size="16" color="var(--sc-success)"><CircleCheck /></el-icon>
            <span>系统正常</span>
          </div>
          <div class="status-item">
            <el-icon size="16" color="var(--sc-primary)"><Connection /></el-icon>
            <span>网络畅通</span>
          </div>
          <div class="status-item">
            <el-icon size="16" color="var(--sc-warning)"><Timer /></el-icon>
            <span>响应 23ms</span>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { CircleCheck, Connection, Timer } from '@element-plus/icons-vue'
import ScreenHeader from './components/ScreenHeader.vue'
import ModuleCard from './components/ModuleCard.vue'
import CenterDetail from './components/CenterDetail.vue'
import { useScreenTheme } from './composables/useScreenTheme'
import { modules, realtimeList, type ModuleKey } from './data/mockData'

const { themeVars, toggleTheme, isDark } = useScreenTheme()

const activeModule = ref<ModuleKey>('monitor')

const monitorModule = computed(() => modules.find((m) => m.key === 'monitor')!)
const deviceModule = computed(() => modules.find((m) => m.key === 'device')!)
const configModule = computed(() => modules.find((m) => m.key === 'config')!)
const analysisModule = computed(() => modules.find((m) => m.key === 'analysis')!)

const sparkData: Record<string, number[]> = {
  monitor: [45, 46, 46, 47, 46, 46, 46, 47, 46, 48],
  device: [180, 185, 190, 188, 192, 195, 198, 196, 198, 200],
  config: [100, 100, 100, 100, 100, 100, 100, 100, 100, 100],
  analysis: [1200, 3500, 6800, 5200, 8900, 4200, 5600, 7200, 8100, 9500]
}

function onSelect(key: string) {
  activeModule.value = key as ModuleKey
}
</script>

<style scoped lang="scss">
.screen-page {
  width: 100vw;
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--sc-bg);
  overflow: hidden;
  color: var(--sc-text-primary);
  position: relative;
}

.bg-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(var(--sc-grid-line) 1px, transparent 1px),
    linear-gradient(90deg, var(--sc-grid-line) 1px, transparent 1px);
  background-size: 40px 40px;
  pointer-events: none;
  z-index: 0;
}

.bg-glow {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 60vw;
  height: 60vh;
  transform: translate(-50%, -50%);
  background: radial-gradient(ellipse, var(--sc-glow) 0%, transparent 70%);
  pointer-events: none;
  z-index: 0;
  animation: glowBreath 6s ease-in-out infinite;
}

@keyframes glowBreath {
  0%, 100% { opacity: 0.4; transform: translate(-50%, -50%) scale(1); }
  50% { opacity: 0.8; transform: translate(-50%, -50%) scale(1.1); }
}

.screen-body {
  position: relative;
  z-index: 1;
  flex: 1;
  display: grid;
  grid-template-columns: 270px 1fr 270px;
  grid-template-rows: auto 1fr 1fr 1fr 130px;
  grid-template-areas:
    "monitor  device   config"
    "data     center   config"
    "data     center   config"
    "data     center   config"
    "bottom   bottom   bottom";
  gap: 12px;
  padding: 12px 18px 18px;
  min-height: 0;
}

.area-device  { grid-area: device; }
.area-monitor { grid-area: monitor; }
.area-analysis{ grid-area: data; }
.area-center  { grid-area: center; }
.area-config  { grid-area: config; }
.area-bottom  { grid-area: bottom; }

.area-bottom {
  display: grid;
  grid-template-columns: 270px 1fr 270px;
  gap: 12px;
  min-height: 0;

  .monitor-card {
    height: 100%;
  }
}

.realtime-stream {
  background: var(--sc-card-bg);
  border: 1px solid var(--sc-card-border);
  border-radius: 10px;
  padding: 10px 14px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  backdrop-filter: blur(8px);

  .stream-title {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 13px;
    font-weight: 600;
    color: var(--sc-text-primary);

    .pulse-dot {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      background: var(--sc-success);
      box-shadow: 0 0 8px var(--sc-success);
      animation: pulseDot 2s ease-in-out infinite;
    }
  }

  .stream-items {
    display: flex;
    gap: 20px;
    overflow: hidden;
    mask-image: linear-gradient(90deg, transparent, black 5%, black 95%, transparent);
  }

  .stream-item {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 12px;
    white-space: nowrap;
    flex-shrink: 0;
    animation: streamScroll 20s linear infinite;

    .s-time {
      color: var(--sc-text-muted);
      font-family: 'Courier New', monospace;
    }

    .s-text {
      color: var(--sc-text-secondary);
    }

    &.success .s-text { color: var(--sc-success); }
    &.warning .s-text { color: var(--sc-warning); }
    &.info .s-text { color: var(--sc-primary); }
  }
}

.system-status {
  background: var(--sc-card-bg);
  border: 1px solid var(--sc-card-border);
  border-radius: 10px;
  padding: 10px 14px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 8px;
  backdrop-filter: blur(8px);

  .status-item {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 12px;
    color: var(--sc-text-secondary);
  }
}

@keyframes pulseDot {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.5; transform: scale(0.8); }
}

@keyframes streamScroll {
  0% { transform: translateX(0); }
  100% { transform: translateX(-50%); }
}

/* 响应式 */
@media (max-width: 1280px) {
  .screen-body {
    grid-template-columns: 1fr 1fr;
    grid-template-rows: auto auto 1fr auto auto;
    grid-template-areas:
      "monitor  device"
      "config   config"
      "center   center"
      "data     data"
      "bottom   bottom";
  }
  .area-bottom {
    grid-template-columns: 1fr 1fr;
    .monitor-card { display: none; }
  }
}

@media (max-width: 768px) {
  .screen-body {
    grid-template-columns: 1fr;
    grid-template-rows: repeat(5, auto) 1fr auto;
    grid-template-areas:
      "monitor"
      "device"
      "config"
      "center"
      "data"
      "bottom";
  }
  .area-bottom {
    grid-template-columns: 1fr;
    .monitor-card { display: none; }
    .system-status { display: none; }
  }
}
</style>
