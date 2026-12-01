<template>
  <div class="dispatch-center fade-in">
    <el-tabs v-model="activeTab" class="dispatch-tabs" @tab-change="onTabChange">
      <el-tab-pane label="项目台账" name="management">
        <ProjectManagement />
      </el-tab-pane>
      <el-tab-pane label="运行配置" name="startup">
        <StartupConfig />
      </el-tab-pane>
      <el-tab-pane label="调度中心" name="execution">
        <ProjectExecution />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import ProjectManagement from './ProjectManagement.vue'
import StartupConfig from './StartupConfig.vue'
import ProjectExecution from './ProjectExecution.vue'

const activeTab = ref('management')

function onTabChange() {
  window.dispatchEvent(new CustomEvent('dispatch-tab-change'))
}
</script>

<style scoped lang="scss">
.dispatch-center {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
}

.dispatch-tabs {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;

  :deep(.el-tabs__header) {
    margin: 0 0 12px 0;
    background: transparent;
    border: none;
  }

  :deep(.el-tabs__nav-wrap)::after {
    height: 1px;
    background-color: var(--border-color);
  }

  :deep(.el-tabs__item) {
    color: var(--text-secondary);
    font-weight: 500;
    font-size: 14px;
    padding: 0 20px;
    height: 40px;
    line-height: 40px;
    transition: color 0.2s ease;

    &.is-active {
      color: var(--color-primary);
      font-weight: 600;
    }

    &:hover {
      color: var(--text-primary);
    }
  }

  :deep(.el-tabs__active-bar) {
    background-color: var(--color-primary);
    height: 2px;
    border-radius: 1px;
  }

  :deep(.el-tabs__content) {
    flex: 1;
    min-height: 0;
    overflow: visible;
    padding: 0;
    background: transparent;
    border: none;
  }

  :deep(.el-tab-pane) {
    height: 100%;
    min-height: 0;
  }
}
</style>
