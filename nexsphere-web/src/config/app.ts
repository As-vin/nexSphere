/**
 * 应用全局配置
 * 集中管理所有可快速调整的常量
 * 登录密码支持 localStorage 持久化
 */

import { reactive } from 'vue'

const LOGIN_KEY = 'nexsphere_login'

function getStoredLogin() {
  try {
    const stored = localStorage.getItem(LOGIN_KEY)
    if (stored) return JSON.parse(stored)
  } catch { /* empty */ }
  return { username: 'admin', password: 'admin' }
}

export const appConfig = reactive({
  login: getStoredLogin(),
  name: 'NexSphere',
  subtitle: '智慧空间综合运营平台',
  defaults: {
    // 会员编号规则默认配置
    memberNoPrefix: 'HY',
    memberNoStartNum: 1,
    memberNoLength: 4,
    memberNoAllowDuplicate: false,
    // 会员等级颜色配置默认配色
    memberCardColors: [
      { id: 1, gradient: 'linear-gradient(135deg, #909399, #C0C4CC)' },
      { id: 2, gradient: 'linear-gradient(135deg, #409EFF, #A0CFFF)' },
      { id: 3, gradient: 'linear-gradient(135deg, #E6A23C, #F5D78E)' },
      { id: 4, gradient: 'linear-gradient(135deg, #F56C6C, #FAB6B6)' },
      { id: 5, gradient: 'linear-gradient(135deg, #67C23A, #B3E19D)' }
    ],
    // 会员等级配置默认配置（minAmount 为档位最小值，第一档固定为0）
    memberLevels: [
      { code: 1, name: '普通会员', minAmount: 0, gradient: 'linear-gradient(135deg, #909399, #C0C4CC)' },
      { code: 2, name: '银卡会员', minAmount: 500, gradient: 'linear-gradient(135deg, #409EFF, #A0CFFF)' },
      { code: 3, name: '金卡会员', minAmount: 1000, gradient: 'linear-gradient(135deg, #E6A23C, #F5D78E)' }
    ],
    // 余额颜色策略默认配置（OKLCH 感知均匀色彩空间）
    balanceColorRanges: [
      { min: 0, max: 100, color: 'oklch(65% 0.18 25)' },
      { min: 100.01, max: 999999.99, color: 'oklch(70% 0.15 145)' }
    ],
    // 会员删除按钮开关默认配置
    showDeleteButton: false,
    // 积分计算规则默认配置
    pointsRate: 10,
    // 登录超时策略默认配置
    loginTimeoutEnabled: false,
    loginTimeoutMinutes: 30,
    // Dashboard 统计卡片配色
    dashboardColors: {
      revenue: '#00d4ff',
      member: '#a855f7',
      device: '#10b981',
      chartAxis: '#5a6a8a',
      chartSplitLine: 'rgba(0,212,255,0.1)',
      chartAreaStart: 'rgba(0,212,255,0.4)',
      chartAreaEnd: 'rgba(0,212,255,0)',
      pieBorder: '#0a0e27',
      legendText: '#8b9dc3'
    },
    // 快捷入口卡片背景色
    quickLinkColors: [
      'linear-gradient(135deg, #00d4ff, #0099cc)',
      'linear-gradient(135deg, #a855f7, #7c3aed)',
      'linear-gradient(135deg, #10b981, #059669)',
      'linear-gradient(135deg, #f59e0b, #d97706)'
    ]
  }
})

export function updateLoginPassword(newPassword: string) {
  appConfig.login.password = newPassword
  localStorage.setItem(LOGIN_KEY, JSON.stringify(appConfig.login))
}
