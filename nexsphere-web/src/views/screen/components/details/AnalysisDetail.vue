<template>
  <div class="detail-page">
    <div class="detail-header">
      <h3>数据分析中心</h3>
      <span class="sub">今日营收趋势 / 时段分布</span>
    </div>
    <div class="detail-body">
      <ChartPanel
        title="今日营收与订单趋势"
        type="line"
        :xAxis="analysisDetailData.trend.xAxis"
        :data="analysisDetailData.trend.series"
        :is-dark="isDark"
      />
      <ChartPanel title="时段消费分布" type="pie" :data="analysisDetailData.hourDist" :is-dark="isDark" />
    </div>
  </div>
</template>

<script setup lang="ts">
import ChartPanel from '../ChartPanel.vue'
import { analysisDetailData } from '../../data/mockData'

defineProps<{ isDark: boolean }>()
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
  grid-template-columns: 1.5fr 1fr;
  gap: 12px;
  min-height: 0;
}
</style>
