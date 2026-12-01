import { defineStore } from 'pinia'
import { ref } from 'vue'

export type ThemeType =
  | 'nordic'
  | 'galaxy'
  | 'sakura'
  | 'aurora'
  | 'champagne'
  | 'macaron'
  | 'cyber'
  | 'abyss'

export const themeConfig: Record<ThemeType, { name: string; desc: string }> = {
  nordic: { name: '北欧冰川', desc: '极简科技 · 安静蓝调' },
  galaxy: { name: '星河紫境', desc: 'AI未来 · 梦幻紫' },
  sakura: { name: '樱花幻境', desc: '温柔艺术 · 粉蓝渐变' },
  aurora: { name: '极光森林', desc: '生态绿 · 生命力' },
  champagne: { name: '香槟金曜', desc: '奢华金 · 尊贵' },
  macaron: { name: '画境流年', desc: '温暖相册 · 胶片记忆' },
  cyber: { name: '赛博霓虹', desc: '全息投影 · 赛博朋克' },
  abyss: { name: '深海潜航', desc: '深海荧光 · 神秘探索' }
}

/**
 * 主题状态管理（Theme Engine 2.0）
 * - 支持 8 种完整视觉系统一键切换
 * - 每种主题包含：品牌色、功能色、背景层级、文字层级、边框、阴影、
 *   图表色系、渐变、圆角、动效风格、光晕特效
 * - 持久化到 localStorage
 * - 通过修改 document.documentElement 的 data-theme 属性生效
 */
export const useThemeStore = defineStore('theme', () => {
  const currentTheme = ref<ThemeType>('nordic')

  /**
   * 初始化主题（从 localStorage 恢复）
   */
  function initTheme() {
    const saved = localStorage.getItem('app-theme') as ThemeType
    if (saved && themeConfig[saved]) {
      setTheme(saved)
    } else {
      // 清除旧版无效主题缓存，使用默认主题
      localStorage.removeItem('app-theme')
      setTheme('nordic')
    }
  }

  /**
   * 设置主题
   * @param theme 主题类型
   */
  function setTheme(theme: ThemeType) {
    currentTheme.value = theme
    document.documentElement.setAttribute('data-theme', theme)
    localStorage.setItem('app-theme', theme)
  }

  /**
   * 循环切换主题
   */
  function toggleTheme() {
    const order: ThemeType[] = [
      'nordic',
      'galaxy',
      'sakura',
      'aurora',
      'champagne',
      'macaron',
      'cyber',
      'abyss'
    ]
    const idx = order.indexOf(currentTheme.value)
    const next = order[(idx + 1) % order.length]
    setTheme(next)
  }

  return {
    currentTheme,
    initTheme,
    setTheme,
    toggleTheme
  }
})
