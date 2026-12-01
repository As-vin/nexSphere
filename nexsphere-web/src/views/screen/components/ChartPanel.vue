<template>
  <div class="chart-panel">
    <div class="panel-header">
      <div class="title-bar">
        <span class="title-text">{{ title }}</span>
      </div>
    </div>
    <div class="chart-wrap">
      <v-chart class="chart" :option="option" autoresize />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, BarChart, PieChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent, TitleComponent } from 'echarts/components'
import VChart from 'vue-echarts'

use([CanvasRenderer, LineChart, BarChart, PieChart, GridComponent, TooltipComponent, LegendComponent, TitleComponent])

type ChartType = 'line' | 'bar' | 'pie'

const props = defineProps<{
  title: string
  type: ChartType
  xAxis?: string[]
  data: any[]
  isDark?: boolean
}>()

const option = computed(() => {
  const isDark = props.isDark !== false

  const darkColors = ['#00F5FF', '#00E5A0', '#7C3AED', '#FF2E88', '#FFB800', '#475569']
  const lightColors = ['#2D6BFF', '#00B8D9', '#7C4DFF', '#EF4444', '#F59E0B', '#9CA3AF']
  const colors = isDark ? darkColors : lightColors

  const textColor = isDark ? '#94A3B8' : '#6B7280'
  const gridColor = isDark ? 'rgba(255,255,255,0.05)' : 'rgba(0,0,0,0.05)'
  const tooltipBg = isDark ? 'rgba(5,6,10,0.95)' : 'rgba(255,255,255,0.95)'
  const tooltipBorder = isDark ? 'rgba(0,245,255,0.3)' : 'rgba(45,107,255,0.3)'
  const tooltipText = isDark ? '#E6EDF3' : '#1F2937'
  const pieBorder = isDark ? '#05060A' : '#F7F9FC'

  const common = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: props.type === 'pie' ? 'item' : 'axis',
      backgroundColor: tooltipBg,
      borderColor: tooltipBorder,
      textStyle: { color: tooltipText }
    }
  }

  if (props.type === 'line') {
    return {
      ...common,
      grid: { top: 30, right: 20, bottom: 24, left: 40 },
      xAxis: {
        type: 'category',
        data: props.xAxis,
        axisLine: { lineStyle: { color: gridColor } },
        axisLabel: { color: textColor, fontSize: 10 }
      },
      yAxis: {
        type: 'value',
        splitLine: { lineStyle: { color: gridColor } },
        axisLabel: { color: textColor, fontSize: 10 }
      },
      series: props.data.map((s: any, i: number) => ({
        name: s.name,
        type: 'line',
        smooth: true,
        data: s.data,
        lineStyle: { width: 2, color: colors[i % colors.length] },
        itemStyle: { color: colors[i % colors.length] },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: isDark
                ? (i === 0 ? 'rgba(0,245,255,0.25)' : 'rgba(0,229,160,0.25)')
                : (i === 0 ? 'rgba(45,107,255,0.2)' : 'rgba(0,184,217,0.2)') },
              { offset: 1, color: 'transparent' }
            ]
          }
        }
      }))
    }
  }

  if (props.type === 'bar') {
    return {
      ...common,
      grid: { top: 30, right: 20, bottom: 24, left: 40 },
      xAxis: {
        type: 'category',
        data: props.xAxis,
        axisLine: { lineStyle: { color: gridColor } },
        axisLabel: { color: textColor, fontSize: 10 }
      },
      yAxis: {
        type: 'value',
        splitLine: { lineStyle: { color: gridColor } },
        axisLabel: { color: textColor, fontSize: 10 }
      },
      series: props.data.map((s: any, i: number) => ({
        name: s.name,
        type: 'bar',
        data: s.data,
        barWidth: 10,
        itemStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: colors[i % colors.length] },
              { offset: 1, color: isDark
                ? colors[i % colors.length] + '33'
                : colors[i % colors.length] + '33' }
            ]
          },
          borderRadius: [3, 3, 0, 0]
        }
      }))
    }
  }

  // pie
  return {
    ...common,
    color: colors,
    series: [{
      type: 'pie',
      radius: ['40%', '65%'],
      center: ['50%', '50%'],
      avoidLabelOverlap: true,
      label: { show: true, color: textColor, fontSize: 10, formatter: '{b}\n{d}%' },
      labelLine: { lineStyle: { color: gridColor } },
      data: props.data,
      itemStyle: {
        borderRadius: 4,
        borderColor: pieBorder,
        borderWidth: 2
      }
    }]
  }
})
</script>

<style scoped lang="scss">
.chart-panel {
  background: var(--sc-card-bg);
  border: 1px solid var(--sc-card-border);
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  height: 100%;
  backdrop-filter: blur(8px);
}

.panel-header {
  padding: 10px 14px 0;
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
    background: linear-gradient(180deg, var(--sc-primary), transparent);
    border-radius: 2px;
  }
}

.title-text {
  font-size: 13px;
  font-weight: 600;
  color: var(--sc-text-primary);
}

.chart-wrap {
  flex: 1;
  min-height: 0;
  padding: 4px;
}

.chart {
  width: 100%;
  height: 100%;
}
</style>
