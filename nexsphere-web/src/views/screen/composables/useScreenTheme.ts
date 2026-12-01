/**
 * 大屏独立主题系统
 * 浅色「云境」/ 深色「暗域」两套配色，与系统主题解耦
 */

import { ref, computed } from 'vue'

export type ScreenTheme = 'light' | 'dark'

const STORAGE_KEY = 'nexsphere_screen_theme'

const lightTheme = {
  '--sc-bg': '#F7F9FC',
  '--sc-bg-deep': '#EFF2F7',
  '--sc-primary': '#2D6BFF',
  '--sc-secondary': '#00B8D9',
  '--sc-accent': '#7C4DFF',
  '--sc-danger': '#EF4444',
  '--sc-success': '#10B981',
  '--sc-warning': '#F59E0B',
  '--sc-text-primary': '#1F2937',
  '--sc-text-secondary': '#6B7280',
  '--sc-text-muted': '#9CA3AF',
  '--sc-card-bg': 'rgba(255,255,255,0.72)',
  '--sc-card-border': 'rgba(0,0,0,0.06)',
  '--sc-shadow': '0 4px 20px rgba(0,0,0,0.06)',
  '--sc-glow': 'rgba(45,107,255,0.12)',
  '--sc-glow-strong': 'rgba(45,107,255,0.25)',
  '--sc-header-bg': 'linear-gradient(180deg, rgba(255,255,255,0.9) 0%, rgba(247,249,252,0.6) 100%)',
  '--sc-header-border': 'rgba(0,0,0,0.08)',
  '--sc-grid-line': 'rgba(0,0,0,0.04)',
  '--sc-chart-grid': 'rgba(0,0,0,0.05)',
  '--sc-chart-text': '#6B7280',
}

const darkTheme = {
  '--sc-bg': '#05060A',
  '--sc-bg-deep': '#020205',
  '--sc-primary': '#00F5FF',
  '--sc-secondary': '#7C3AED',
  '--sc-accent': '#FF2E88',
  '--sc-danger': '#FF2E88',
  '--sc-success': '#00E5A0',
  '--sc-warning': '#FFB800',
  '--sc-text-primary': '#E6EDF3',
  '--sc-text-secondary': '#94A3B8',
  '--sc-text-muted': '#475569',
  '--sc-card-bg': 'rgba(10,14,25,0.72)',
  '--sc-card-border': 'rgba(0,245,255,0.15)',
  '--sc-shadow': '0 0 24px rgba(0,245,255,0.08)',
  '--sc-glow': 'rgba(0,245,255,0.15)',
  '--sc-glow-strong': 'rgba(0,245,255,0.35)',
  '--sc-header-bg': 'linear-gradient(180deg, rgba(5,6,10,0.95) 0%, rgba(5,6,10,0.6) 100%)',
  '--sc-header-border': 'rgba(0,245,255,0.12)',
  '--sc-grid-line': 'rgba(0,245,255,0.04)',
  '--sc-chart-grid': 'rgba(255,255,255,0.05)',
  '--sc-chart-text': '#94A3B8',
}

function getStoredTheme(): ScreenTheme {
  try {
    const stored = localStorage.getItem(STORAGE_KEY)
    if (stored === 'light' || stored === 'dark') return stored
  } catch { /* empty */ }
  return 'dark'
}

export function useScreenTheme() {
  const theme = ref<ScreenTheme>(getStoredTheme())

  const themeVars = computed(() => {
    return theme.value === 'light' ? lightTheme : darkTheme
  })

  function toggleTheme() {
    theme.value = theme.value === 'dark' ? 'light' : 'dark'
    try {
      localStorage.setItem(STORAGE_KEY, theme.value)
    } catch { /* empty */ }
  }

  return {
    theme,
    themeVars,
    toggleTheme,
    isDark: computed(() => theme.value === 'dark'),
    isLight: computed(() => theme.value === 'light'),
  }
}
