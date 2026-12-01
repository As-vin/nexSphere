<template>
  <div class="detail-page">
    <div class="detail-header">
      <h3>监控中心</h3>
      <span class="sub">{{ cameras.length }} 路摄像头实时画面</span>
    </div>
    <div class="camera-grid">
      <div
        v-for="(cam, i) in cameras"
        :key="i"
        class="camera-item"
        :class="[cam.status, { active: activeIndex === i }]"
        @click="activeIndex = i"
      >
        <div class="cam-screen">
          <div class="cam-placeholder">
            <el-icon size="28"><VideoCamera /></el-icon>
            <span>{{ cam.id }}</span>
          </div>
          <div class="cam-status" :class="cam.status">
            {{ statusText[cam.status] }}
          </div>
        </div>
        <div class="cam-name">{{ cam.name }}</div>
      </div>
    </div>
    <div class="detail-footer">
      <el-button type="primary" text :icon="ArrowLeft" @click="prev">上一个</el-button>
      <span class="page-text">{{ activeIndex + 1 }} / {{ cameras.length }}</span>
      <el-button type="primary" text :icon="ArrowRight" @click="next">下一个</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { VideoCamera, ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
import { monitorDetailData } from '../../data/mockData'

defineProps<{ isDark: boolean }>()

const cameras = ref(monitorDetailData.cameras)
const activeIndex = ref(0)
const statusText: Record<string, string> = { online: '在线', offline: '离线', warning: '异常' }

function prev() {
  activeIndex.value = (activeIndex.value - 1 + cameras.value.length) % cameras.value.length
}
function next() {
  activeIndex.value = (activeIndex.value + 1) % cameras.value.length
}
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

.camera-grid {
  flex: 1;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  min-height: 0;
}

.camera-item {
  background: var(--sc-card-bg);
  border: 1px solid var(--sc-card-border);
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  backdrop-filter: blur(4px);

  &:hover, &.active {
    border-color: var(--sc-primary);
    box-shadow: 0 0 16px var(--sc-glow);
  }
}

.cam-screen {
  position: relative;
  aspect-ratio: 16 / 10;
  background: linear-gradient(135deg, var(--sc-bg-deep), var(--sc-card-bg));
  display: flex;
  align-items: center;
  justify-content: center;
}

.cam-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  color: var(--sc-text-muted);
  font-size: 11px;
}

.cam-status {
  position: absolute;
  top: 6px;
  right: 6px;
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 4px;
  color: #fff;
  font-weight: 600;

  &.online { background: var(--sc-success); box-shadow: 0 0 6px var(--sc-success); }
  &.offline { background: var(--sc-text-muted); }
  &.warning { background: var(--sc-warning); box-shadow: 0 0 6px var(--sc-warning); }
}

.cam-name {
  padding: 6px 8px;
  font-size: 12px;
  color: var(--sc-text-secondary);
  text-align: center;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.detail-footer {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20px;
  padding-top: 4px;
  :deep(.el-button) { color: var(--sc-text-secondary); }
  .page-text { font-size: 13px; color: var(--sc-text-secondary); font-family: 'Courier New', monospace; font-weight: 600; }
}
</style>
