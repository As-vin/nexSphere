<template>
  <div class="workbench fade-in" ref="workbenchRef">
    <div class="welcome-bar" :class="{ compact: quickLinks.length === 0 }">
      <h2 class="welcome-title">
        <el-icon size="28" color="var(--accent-blue)"><Sunny /></el-icon>
        欢迎使用 NexSphere 智慧空间平台
      </h2>
      <p v-if="quickLinks.length > 0" class="welcome-sub">
        以下是常用功能快捷入口，点击即可快速进入对应模块
      </p>
    </div>

    <div v-if="quickLinks.length > 0" class="quick-grid">
      <router-link
        v-for="item in quickLinks"
        :key="item.path"
        :to="item.path"
        class="quick-card glass-card"
      >
        <div class="quick-icon" :style="{ background: item.bg }">
          <el-icon size="28" color="var(--text-primary-inverse)"><component :is="item.icon" /></el-icon>
        </div>
        <div class="quick-info">
          <h4>{{ item.title }}</h4>
          <p>{{ item.desc }}</p>
        </div>
        <el-icon class="quick-arrow" size="18" color="var(--text-secondary)"><ArrowRight /></el-icon>
      </router-link>
    </div>

    <div class="chat-section" :class="{ 'has-quick-links': quickLinks.length > 0, 'auto-fill': quickLinks.length === 0 }">
      <ChatDialog v-if="aiChatEnabled" />
      <div v-else class="chat-disabled glass-card">
        <el-icon size="48" color="var(--text-muted)"><ChatDotRound /></el-icon>
        <p>智能助手功能已关闭</p>
        <span>如需开启，请前往策略配置 > 系统策略配置 > 智能助手策略配置</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { Sunny, ArrowRight, User, Setting, Odometer, Monitor, ChatDotRound, HomeFilled, Cpu, Collection, Lock, MagicStick } from '@element-plus/icons-vue'
import { BugPlay } from 'lucide-vue-next'
import { appConfig } from '@/config/app'
import { useMenuConfig } from '@/composables/useMenuConfig'
import { getStrategyByKey } from '@/api/strategy'
import ChatDialog from '@/components/ChatDialog.vue'

const iconMap: Record<string, any> = {
  HomeFilled,
  User,
  Setting,
  Odometer,
  Monitor,
  Cpu,
  Collection,
  BugPlay,
  Lock,
  MagicStick
}

const { quickEntryMenus, loadMenuConfig } = useMenuConfig()
const aiChatEnabled = ref(true)

const quickLinks = computed(() => {
  return quickEntryMenus.value.map((route, index) => {
    const colorIdx = index % appConfig.defaults.quickLinkColors.length
    return {
      title: route.meta?.title as string,
      desc: (route.meta?.desc as string) || '',
      icon: route.meta?.icon as string,
      path: '/' + route.path,
      bg: appConfig.defaults.quickLinkColors[colorIdx]
    }
  })
})

async function loadAiChatStrategy() {
  try {
    const res = await getStrategyByKey('ai_chat_strategy')
    if (res?.configValue) {
      const cfg = JSON.parse(res.configValue)
      aiChatEnabled.value = cfg.enabled !== false
    }
  } catch {
    aiChatEnabled.value = true
  }
}

onMounted(() => {
  loadMenuConfig()
  loadAiChatStrategy()
})
</script>

<style scoped lang="scss">
.workbench {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding-bottom: 0;
}

.welcome-bar {
  flex-shrink: 0;
  margin-bottom: 24px;

  &.compact {
    margin-bottom: 16px;
  }
}

.welcome-title {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 0 0 8px;
  font-size: 22px;
  font-weight: 700;
  color: var(--text-primary);
}

.welcome-sub {
  margin: 0;
  font-size: 14px;
  color: var(--text-secondary);
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
  flex-shrink: 0;
}

.quick-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  text-decoration: none;
  color: inherit;
  transition: var(--transition-base);
  cursor: pointer;

  &:hover {
    transform: translateY(-2px);
    box-shadow: var(--shadow-glow);
  }
}

.quick-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.quick-info {
  flex: 1;
  min-width: 0;

  h4 {
    margin: 0 0 4px;
    font-size: 16px;
    font-weight: 600;
    color: var(--text-primary);
  }

  p {
    margin: 0;
    font-size: 13px;
    color: var(--text-secondary);
  }
}

.quick-arrow {
  flex-shrink: 0;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.stat-card {
  padding: 24px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.chat-section {
  width: 100%;
  flex: 1;
  min-height: 320px;
}

.chat-disabled {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: var(--text-secondary);

  p {
    margin: 0;
    font-size: 16px;
    font-weight: 600;
  }

  span {
    font-size: 13px;
    color: var(--text-muted);
  }
}
</style>
