<template>
  <div class="dashboard fade-in">
    <div class="stats-grid">
      <div v-for="stat in stats" :key="stat.label" class="stat-card glass-card">
        <el-icon size="32" :color="stat.color"><component :is="stat.icon" /></el-icon>
        <div class="stat-value" :style="{ color: stat.color }">{{ stat.value }}</div>
        <div class="stat-label">{{ stat.label }}</div>
      </div>
    </div>

    <div class="charts-row">
      <div class="chart-card glass-card">
        <h3 class="chart-title">今日营收趋势</h3>
        <v-chart class="chart" :option="revenueOption" autoresize />
      </div>
      <div class="chart-card glass-card">
        <h3 class="chart-title">订单来源分布</h3>
        <v-chart class="chart" :option="sourceOption" autoresize />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, PieChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { appConfig } from '@/config/app'

use([CanvasRenderer, LineChart, PieChart, GridComponent, TooltipComponent, LegendComponent])

const c = appConfig.defaults.dashboardColors

const stats = ref([
  { label: '今日营收', value: '¥12,580', icon: 'Wallet', color: c.revenue },
  { label: '新增会员', value: '38', icon: 'User', color: c.member },
  { label: '今日订单', value: '156', icon: 'ShoppingCart', color: c.order },
  { label: '房间使用', value: '12/20', icon: 'OfficeBuilding', color: c.room }
])

const revenueOption = ref({
  tooltip: { trigger: 'axis' },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: {
    type: 'category',
    data: ['08:00', '10:00', '12:00', '14:00', '16:00', '18:00', '20:00', '22:00'],
    axisLine: { lineStyle: { color: c.chartAxis } }
  },
  yAxis: {
    type: 'value',
    axisLine: { lineStyle: { color: c.chartAxis } },
    splitLine: { lineStyle: { color: c.chartSplitLine } }
  },
  series: [{
    data: [1200, 2800, 4500, 3200, 5100, 6800, 8200, 5600],
    type: 'line',
    smooth: true,
    areaStyle: {
      color: {
        type: 'linear',
        x: 0, y: 0, x2: 0, y2: 1,
        colorStops: [
          { offset: 0, color: c.chartAreaStart },
          { offset: 1, color: c.chartAreaEnd }
        ]
      }
    },
    lineStyle: { color: c.revenue, width: 3 },
    itemStyle: { color: c.revenue }
  }]
})

const sourceOption = ref({
  tooltip: { trigger: 'item' },
  legend: { bottom: '5%', textStyle: { color: c.legendText } },
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    avoidLabelOverlap: false,
    itemStyle: { borderRadius: 10, borderColor: c.pieBorder, borderWidth: 2 },
    label: { show: false },
    data: [
      { value: 1048, name: 'POS收银', itemStyle: { color: c.revenue } },
      { value: 735, name: '微信小程序', itemStyle: { color: c.member } },
      { value: 580, name: 'Web后台', itemStyle: { color: c.order } },
      { value: 300, name: '团购核销', itemStyle: { color: c.room } }
    ]
  }]
})
</script>

<style scoped lang="scss">
.dashboard {
  padding-bottom: 40px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  padding: 24px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
}

.stat-label {
  font-size: 14px;
  color: var(--text-secondary);
}

.charts-row {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
}

.chart-card {
  padding: 20px;
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 16px;
}

.chart {
  height: 300px;
}
</style>
