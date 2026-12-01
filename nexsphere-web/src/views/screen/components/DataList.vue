<template>
  <div class="data-list-panel">
    <div class="panel-header">
      <div class="title-bar">
        <span class="title-text">实时数据流</span>
      </div>
    </div>
    <div class="list-wrap">
      <div
        v-for="(item, index) in data"
        :key="index"
        class="list-item"
        :class="item.type"
      >
        <span class="time">{{ item.time }}</span>
        <span class="dot"></span>
        <span class="content">{{ item.content }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
interface DataItem {
  time: string
  content: string
  type: 'success' | 'warning' | 'info'
}

defineProps<{ data: DataItem[] }>()
</script>

<style scoped lang="scss">
.data-list-panel {
  background: linear-gradient(135deg, rgba(0, 30, 60, 0.3) 0%, rgba(0, 15, 35, 0.2) 100%);
  border: 1px solid rgba(0, 180, 255, 0.08);
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  height: 100%;
}

.panel-header {
  padding: 12px 16px;
  flex-shrink: 0;
}

.title-bar {
  display: flex;
  align-items: center;
  gap: 8px;

  &::before {
    content: '';
    width: 3px;
    height: 14px;
    background: linear-gradient(180deg, var(--accent-blue), transparent);
    border-radius: 2px;
  }
}

.title-text {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.list-wrap {
  flex: 1;
  overflow-y: auto;
  padding: 0 16px 12px;
}

.list-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.04);
  font-size: 12px;
  transition: background 0.2s;

  &:hover {
    background: rgba(0, 150, 255, 0.05);
  }

  .time {
    color: #667788;
    font-family: 'Courier New', monospace;
    font-size: 11px;
    white-space: nowrap;
    width: 56px;
    flex-shrink: 0;
  }

  .dot {
    width: 6px;
    height: 6px;
    border-radius: 50%;
    flex-shrink: 0;
  }

  .content {
    color: #c0d0e0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &.success .dot { background: #67c23a; box-shadow: 0 0 4px #67c23a; }
  &.warning .dot { background: #e6a23c; box-shadow: 0 0 4px #e6a23c; }
  &.info .dot { background: #909399; box-shadow: 0 0 4px #909399; }
}
</style>
