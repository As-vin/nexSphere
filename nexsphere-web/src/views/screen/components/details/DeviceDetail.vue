<template>
  <div class="detail-page">
    <div class="detail-header">
      <h3>设备状态总览</h3>
      <span class="sub">各类型设备在线 / 离线 / 故障分布</span>
    </div>
    <div class="detail-body">
      <div class="device-table-wrap">
        <div class="table-head">
          <span>设备类型</span>
          <span>在线</span>
          <span>离线</span>
          <span>故障</span>
          <span>在线率</span>
        </div>
        <div class="table-body">
          <div v-for="(d, i) in deviceDetailData.types" :key="i" class="table-row">
            <span class="type-name">{{ d.name }}</span>
            <span class="num online">{{ d.online }}</span>
            <span class="num offline">{{ d.offline }}</span>
            <span class="num fault">{{ d.fault }}</span>
            <span class="rate">{{ ((d.online / (d.online + d.offline + d.fault)) * 100).toFixed(1) }}%</span>
          </div>
        </div>
      </div>
      <ChartPanel title="设备状态分布" type="pie" :data="pieData" :is-dark="isDark" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import ChartPanel from '../ChartPanel.vue'
import { deviceDetailData } from '../../data/mockData'

defineProps<{ isDark: boolean }>()

const pieData = computed(() => {
  const total = { online: 0, offline: 0, fault: 0 }
  deviceDetailData.types.forEach((d) => {
    total.online += d.online
    total.offline += d.offline
    total.fault += d.fault
  })
  return [
    { name: '在线', value: total.online },
    { name: '离线', value: total.offline },
    { name: '故障', value: total.fault }
  ]
})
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

.detail-body {
  flex: 1;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  min-height: 0;
}

.device-table-wrap {
  background: var(--sc-card-bg);
  border: 1px solid var(--sc-card-border);
  border-radius: 8px;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  backdrop-filter: blur(4px);
}

.table-head {
  display: grid;
  grid-template-columns: 1fr 60px 60px 60px 60px;
  gap: 8px;
  font-size: 12px;
  color: var(--sc-text-muted);
  padding-bottom: 8px;
  border-bottom: 1px solid var(--sc-card-border);
}

.table-body {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.table-row {
  display: grid;
  grid-template-columns: 1fr 60px 60px 60px 60px;
  gap: 8px;
  align-items: center;
  padding: 6px 0;
  font-size: 13px;
  border-bottom: 1px solid var(--sc-card-border);

  .type-name { color: var(--sc-text-primary); font-weight: 500; }
  .num { font-family: 'Courier New', monospace; text-align: right; font-weight: 600; }
  .online { color: var(--sc-success); }
  .offline { color: var(--sc-text-muted); }
  .fault { color: var(--sc-danger); }
  .rate { text-align: right; color: var(--sc-primary); font-weight: 700; }
}
</style>
