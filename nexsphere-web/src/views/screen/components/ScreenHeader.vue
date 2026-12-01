<template>
  <header class="screen-header">
    <div class="left">
      <el-button text :icon="ArrowLeft" @click="router.back()">返回</el-button>
    </div>
    <h1 class="title">
      <span class="logo-icon">
        <el-icon size="32"><Monitor /></el-icon>
      </span>
      <span class="glow">{{ appConfig.name }}</span>
      <span class="divider"></span>
      <span class="sub">智慧中心</span>
    </h1>
    <div class="right">
      <div class="theme-toggle" @click="emit('toggle-theme')">
        <el-icon size="18"><component :is="isDark ? Moon : MostlyCloudy" /></el-icon>
        <span>{{ isDark ? '幻夜' : '云境' }}</span>
      </div>
      <span class="time">{{ currentTime }}</span>
    </div>
  </header>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeft, Monitor, MostlyCloudy, Moon } from '@element-plus/icons-vue'
import { appConfig } from '@/config/app'

defineProps<{
  isDark: boolean
}>()

const emit = defineEmits<{
  toggleTheme: []
}>()

const router = useRouter()
const currentTime = ref('')
let timer: number

function updateTime() {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: false
  })
}

onMounted(() => {
  updateTime()
  timer = window.setInterval(updateTime, 1000)
})

onUnmounted(() => {
  clearInterval(timer)
})
</script>

<style scoped lang="scss">
.screen-header {
  height: 64px;
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  align-items: center;
  padding: 0 24px;
  background: var(--sc-header-bg);
  border-bottom: 1px solid var(--sc-header-border);
  position: relative;
  backdrop-filter: blur(8px);

  &::after {
    content: '';
    position: absolute;
    bottom: -1px;
    left: 5%;
    right: 5%;
    height: 2px;
    background: linear-gradient(90deg, transparent, var(--sc-primary), transparent);
  }
}

.left {
  justify-self: start;
  :deep(.el-button) {
    color: var(--sc-text-secondary) !important;
    --el-button-text-color: var(--sc-text-secondary);

    &:hover {
      color: var(--sc-primary) !important;
      --el-button-hover-text-color: var(--sc-primary);
    }

    .el-icon {
      color: inherit !important;
    }
  }
}

.title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  font-size: 24px;
  font-weight: 800;

  .logo-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 40px;
    height: 40px;
    border-radius: 10px;
    background: linear-gradient(135deg, var(--sc-primary), var(--sc-secondary));
    color: #fff;
    box-shadow: 0 0 16px var(--sc-glow);
  }

  .glow {
    background: linear-gradient(90deg, var(--sc-primary), var(--sc-secondary));
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
    letter-spacing: 1px;
  }

  .divider {
    width: 1px;
    height: 20px;
    background: var(--sc-header-border);
  }

  .sub {
    font-size: 15px;
    font-weight: 500;
    color: var(--sc-text-secondary);
    letter-spacing: 6px;
  }
}

.right {
  justify-self: end;
  display: flex;
  align-items: center;
  gap: 16px;
}

.theme-toggle {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 20px;
  background: var(--sc-card-bg);
  border: 1px solid var(--sc-card-border);
  color: var(--sc-text-secondary);
  font-size: 12px;
  cursor: pointer;
  transition: all 0.3s;
  user-select: none;

  &:hover {
    border-color: var(--sc-primary);
    color: var(--sc-primary);
    box-shadow: 0 0 12px var(--sc-glow);
  }
}

.time {
  font-size: 14px;
  color: var(--sc-text-secondary);
  font-family: 'Courier New', monospace;
  letter-spacing: 1px;
}
</style>
