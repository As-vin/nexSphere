/**
 * 可视化大屏假数据
 * 后期对接接口时，仅替换此文件中的数据导出即可
 */

export type ModuleKey = 'monitor' | 'device' | 'config' | 'analysis'

export interface ModuleBrief {
  key: ModuleKey
  name: string
  icon: string
  briefs: { label: string; value: string | number; unit?: string }[]
}

export const modules: ModuleBrief[] = [
  {
    key: 'monitor',
    name: '监控模块',
    icon: 'VideoCamera',
    briefs: [
      { label: '摄像头', value: 48, unit: '路' },
      { label: '在线', value: 46, unit: '路' },
      { label: '异常', value: 2, unit: '路' },
      { label: '存储', value: 72, unit: '%' }
    ]
  },
  {
    key: 'device',
    name: '设备模块',
    icon: 'Cpu',
    briefs: [
      { label: '总设备', value: 215, unit: '台' },
      { label: '在线', value: 198, unit: '台' },
      { label: '离线', value: 12, unit: '台' },
      { label: '故障', value: 5, unit: '台' }
    ]
  },
  {
    key: 'config',
    name: '配置模块',
    icon: 'SetUp',
    briefs: [
      { label: '运行天数', value: 386, unit: '天' },
      { label: '配置项', value: 128, unit: '项' },
      { label: '版本', value: 'v2.4.1' },
      { label: '更新', value: '2小时前' }
    ]
  },
  {
    key: 'analysis',
    name: '数据分析',
    icon: 'TrendCharts',
    briefs: [
      { label: '今日营收', value: '45,230', unit: '元' },
      { label: '活跃会员', value: 312, unit: '人' },
      { label: '新增会员', value: 28, unit: '人' },
      { label: '设备在线率', value: '92%', unit: '' }
    ]
  }
]

/** 监控详情假数据 */
export const monitorDetailData = {
  cameras: [
    { id: 'CAM-01', name: '大厅主入口', status: 'online', img: '' },
    { id: 'CAM-02', name: '前台接待区', status: 'online', img: '' },
    { id: 'CAM-03', name: 'A区走廊', status: 'online', img: '' },
    { id: 'CAM-04', name: 'B区走廊', status: 'warning', img: '' },
    { id: 'CAM-05', name: '停车场A', status: 'online', img: '' },
    { id: 'CAM-06', name: '停车场B', status: 'offline', img: '' }
  ]
}

/** 设备详情假数据 */
export const deviceDetailData = {
  types: [
    { name: '空调', online: 45, offline: 3, fault: 1 },
    { name: '灯具', online: 120, offline: 5, fault: 2 },
    { name: '门锁', online: 48, offline: 2, fault: 0 },
    { name: '电视', online: 42, offline: 2, fault: 2 },
    { name: '传感器', online: 35, offline: 4, fault: 0 }
  ]
}

/** 数据分析详情假数据 */
export const analysisDetailData = {
  trend: {
    xAxis: ['00:00', '04:00', '08:00', '12:00', '16:00', '20:00', '23:59'],
    series: [
      { name: '营收', data: [1200, 800, 3500, 6800, 5200, 8900, 4200] },
      { name: '会员活跃', data: [15, 8, 45, 88, 65, 110, 48] }
    ]
  },
  hourDist: [
    { name: '早餐', value: 120 },
    { name: '午餐', value: 380 },
    { name: '下午茶', value: 210 },
    { name: '晚餐', value: 450 },
    { name: '夜宵', value: 95 }
  ]
}

/** 配置详情假数据 */
export const configDetailData = {
  items: [
    { key: 'sys.name', value: 'NexSphere', desc: '系统名称' },
    { key: 'sys.version', value: 'v2.4.1', desc: '系统版本' },
    { key: 'member.level', value: '4', desc: '会员等级数' }
  ]
}

/** 保留原有数据供图表组件复用 */
export const trendData = {
  xAxis: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'],
  series: [
    { name: '营收', data: [82, 93, 105, 112, 120, 135, 128, 142, 155, 148, 160, 175] },
    { name: '会员增长', data: [65, 72, 80, 88, 95, 102, 98, 110, 125, 118, 130, 140] }
  ]
}

export const pieData = [
  { name: '餐饮消费', value: 435 },
  { name: '娱乐消费', value: 310 },
  { name: '住宿消费', value: 234 },
  { name: '其他消费', value: 135 }
]

export const barData = {
  xAxis: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
  series: [
    { name: '本周', data: [120, 132, 101, 134, 90, 230, 210] },
    { name: '上周', data: [220, 182, 191, 234, 290, 330, 310] }
  ]
}

export const realtimeList = [
  { time: '14:32:05', content: '会员 #1024 完成充值 500 元', type: 'success' as const },
  { time: '14:30:18', content: '设备 #A-03 离线告警', type: 'warning' as const },
  { time: '14:28:55', content: '会员 #8891 注册成功', type: 'info' as const },
  { time: '14:23:48', content: '会员 #1023 消费 128 元', type: 'info' as const },
  { time: '14:21:05', content: '系统定时任务执行完成', type: 'info' as const }
]
