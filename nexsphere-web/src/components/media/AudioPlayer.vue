<template>
  <div class="audio-player glass-card">
    <div class="audio-icon">
      <el-icon size="32" color="var(--color-primary)"><Headset /></el-icon>
    </div>
    <div class="audio-info">
      <div class="audio-name">{{ fileName }}</div>
      <audio :src="src" controls class="audio-ctrl" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { Headset } from '@element-plus/icons-vue'

defineProps<{
  src: string
  fileName?: string
}>()
</script>

<style scoped lang="scss">
.audio-player {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  border-radius: 10px;
}

.audio-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: oklch(from var(--color-primary) l c h / 0.12);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.audio-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.audio-name {
  font-size: 14px;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.audio-ctrl {
  width: 100%;
  height: 32px;
}
</style>
