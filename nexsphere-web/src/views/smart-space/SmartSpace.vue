<template>
  <div class="smart-space fade-in">
    <div class="smart-hero glass-card">
      <div class="hero-icon">
        <el-icon size="56" color="var(--accent-blue)"><Monitor /></el-icon>
      </div>
      <h2 class="hero-title">智慧空间</h2>
      <p class="hero-subtitle">AI 智能体系 · 即将开启</p>
      <p class="hero-desc">
        这里将集成智能问答、智慧识图、智能提取、智能生成、智能操控等一系列 AI 能力，<br />
        为您提供全方位的智能化操作体验。
      </p>
      <div class="feature-grid">
        <div v-for="item in features" :key="item.title" class="feature-item">
          <el-icon size="24" :color="item.color"><component :is="item.icon" /></el-icon>
          <span class="feature-name">{{ item.title }}</span>
          <span class="feature-status">即将上线</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Monitor, ChatDotRound, Picture, Document, MagicStick, Cpu } from '@element-plus/icons-vue'

const features = [
  { title: '智能问答', icon: ChatDotRound, color: 'var(--accent-blue)' },
  { title: '智慧识图', icon: Picture, color: 'var(--accent-green)' },
  { title: '智能提取', icon: Document, color: 'var(--accent-orange)' },
  { title: '智能生成', icon: MagicStick, color: 'var(--accent-purple)' },
  { title: '智能操控', icon: Cpu, color: 'var(--accent-red)' }
]
</script>

<style scoped lang="scss">
.smart-space {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  min-height: 0;
}

.smart-hero {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 48px 40px;
  max-width: 680px;
}

.hero-icon {
  margin-bottom: 20px;
  opacity: 0.85;
}

.hero-title {
  margin: 0 0 8px;
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
}

.hero-subtitle {
  margin: 0 0 16px;
  font-size: 16px;
  color: var(--accent-blue);
  font-weight: 500;
}

.hero-desc {
  margin: 0 0 32px;
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.8;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 16px;
  width: 100%;
}

.feature-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 16px 8px;
  border-radius: var(--radius-base);
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  transition: var(--transition-base);

  &:hover {
    border-color: var(--border-glow);
    transform: translateY(-2px);
  }
}

.feature-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-primary);
}

.feature-status {
  font-size: 11px;
  color: var(--text-muted);
}
</style>
