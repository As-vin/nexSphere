/**
 * 颜色工具类
 * 提供渐变色解析、HEX转RGB、文字对比色计算等通用能力
 * 纯函数设计，不依赖Vue响应式，便于独立维护与替换
 */

/** 默认颜色常量 */
export const DEFAULT_COLORS = {
  /** 默认主色（OKLCH） */
  primary: 'oklch(65% 0.15 255)',
  /** 默认浅色（OKLCH） */
  light: 'oklch(80% 0.10 255)',
  /** 默认文字白色 */
  textWhite: '#ffffff',
  /** 默认文字黑色 */
  textBlack: '#333333',
  /** 默认灰色 */
  gray: '#909399',
  /** 默认灰色浅色 */
  grayLight: '#C0C4CC',
  /** 默认渐变色（主色→浅色） */
  defaultGradient: 'linear-gradient(135deg, oklch(65% 0.15 255), oklch(80% 0.10 255))',
  /** 默认余额区间颜色（低余额警告色，OKLCH） */
  balanceWarning: 'oklch(65% 0.18 25)',
  /** 默认余额区间颜色（正常色，OKLCH） */
  balanceNormal: 'oklch(70% 0.15 145)'
} as const

/**
 * 将任意颜色格式统一转换为 6 位大写 HEX
 * 支持 #RGB、#RRGGBB、#RRGGBBAA、rgb()、rgba()
 * @param color 任意颜色字符串
 * @returns 6 位 HEX 字符串，转换失败则原样返回
 */
export function toHex6(color: string): string {
  if (typeof color !== 'string') return color
  // 已经是 6 位 hex
  const hex6Match = color.match(/^#([0-9A-Fa-f]{6})$/)
  if (hex6Match) return color.toUpperCase()
  // 8 位 hex，截断 alpha
  const hex8Match = color.match(/^#([0-9A-Fa-f]{6})[0-9A-Fa-f]{2}$/)
  if (hex8Match) return `#${hex8Match[1].toUpperCase()}`
  // 3 位 hex
  const hex3Match = color.match(/^#([0-9A-Fa-f])([0-9A-Fa-f])([0-9A-Fa-f])$/)
  if (hex3Match) {
    return `#${hex3Match[1]}${hex3Match[1]}${hex3Match[2]}${hex3Match[2]}${hex3Match[3]}${hex3Match[3]}`.toUpperCase()
  }
  // rgb/rgba
  const rgbMatch = color.match(/rgba?\((\d+),\s*(\d+),\s*(\d+)/)
  if (rgbMatch) {
    const r = parseInt(rgbMatch[1], 10)
    const g = parseInt(rgbMatch[2], 10)
    const b = parseInt(rgbMatch[3], 10)
    return `#${r.toString(16).padStart(2, '0')}${g.toString(16).padStart(2, '0')}${b.toString(16).padStart(2, '0')}`.toUpperCase()
  }
  return color
}

/**
 * 从渐变色字符串中提取第一个颜色的RGB值
 * 支持 HEX、rgb()、rgba() 格式
 * @param gradient 渐变色字符串，如 linear-gradient(135deg, #409EFF, #A0CFFF)
 * @returns RGB对象或null
 */
export function extractFirstColor(gradient: string): { r: number; g: number; b: number } | null {
  if (typeof gradient !== 'string' || !gradient) return null
  // 优先匹配 HEX
  const hexMatch = gradient.match(/#[0-9A-Fa-f]{6}/)
  if (hexMatch) {
    const rgb = hexToRgb(hexMatch[0])
    if (rgb) return rgb
  }
  // 匹配 rgb/rgba
  const rgbMatch = gradient.match(/rgba?\((\d+),\s*(\d+),\s*(\d+)/)
  if (rgbMatch) {
    return {
      r: parseInt(rgbMatch[1], 10),
      g: parseInt(rgbMatch[2], 10),
      b: parseInt(rgbMatch[3], 10)
    }
  }
  return null
}

/**
 * HEX颜色字符串转RGB对象
 * @param hex HEX颜色，如 #409EFF
 * @returns RGB对象或null
 */
export function hexToRgb(hex: string): { r: number; g: number; b: number } | null {
  const m = hex.match(/^#([0-9A-Fa-f]{6})$/)
  if (!m) return null
  return {
    r: parseInt(m[1].slice(0, 2), 16),
    g: parseInt(m[1].slice(2, 4), 16),
    b: parseInt(m[1].slice(4, 6), 16)
  }
}

/**
 * 根据背景色自动判断文字颜色（黑/白）
 * 使用 YIQ 亮度公式，确保文字在任意背景上清晰可读
 * @param backgroundColor 背景色，支持 HEX 或渐变色字符串
 * @returns 文字颜色 HEX 字符串
 */
export function getContrastTextColor(backgroundColor: string): string {
  if (typeof backgroundColor !== 'string') return DEFAULT_COLORS.textWhite
  // 从渐变色中提取第一个 HEX 颜色
  const match = backgroundColor.match(/#[0-9A-Fa-f]{6}/)
  if (!match) return DEFAULT_COLORS.textWhite
  const hex = match[0]
  const r = parseInt(hex.slice(1, 3), 16)
  const g = parseInt(hex.slice(3, 5), 16)
  const b = parseInt(hex.slice(5, 7), 16)
  // YIQ 亮度公式
  const yiq = (r * 299 + g * 587 + b * 114) / 1000
  return yiq >= 160 ? DEFAULT_COLORS.textBlack : DEFAULT_COLORS.textWhite
}

/**
 * 解析渐变色字符串为起始色和结束色
 * @param gradient 渐变色字符串，如 linear-gradient(135deg, #409EFF, #A0CFFF)
 * @returns 解析结果，包含 start 和 end 两个颜色
 */
export function parseGradient(gradient: string): { start: string; end: string } {
  if (typeof gradient !== 'string') {
    return { start: DEFAULT_COLORS.primary, end: DEFAULT_COLORS.light }
  }
  // 去掉前缀 linear-gradient( 和 后缀 )
  const inner = gradient.replace(/^linear-gradient\(/, '').replace(/\)$/, '')
  // 方向是开头到第一个逗号
  const firstComma = inner.indexOf(',')
  if (firstComma === -1) {
    return { start: DEFAULT_COLORS.primary, end: DEFAULT_COLORS.light }
  }
  const rest = inner.slice(firstComma + 1)
  // 两个颜色从中间分割：找第一个不在括号内的逗号
  let depth = 0
  let splitIndex = -1
  for (let i = 0; i < rest.length; i++) {
    const ch = rest[i]
    if (ch === '(') depth++
    else if (ch === ')') depth--
    else if (ch === ',' && depth === 0) {
      splitIndex = i
      break
    }
  }
  if (splitIndex === -1) {
    return { start: DEFAULT_COLORS.primary, end: DEFAULT_COLORS.light }
  }
  return {
    start: rest.slice(0, splitIndex).trim(),
    end: rest.slice(splitIndex + 1).trim()
  }
}

/**
 * 获取等级标签的配色样式（浅色背景 + 主色文字）
 * @param gradient 渐变色字符串
 * @returns CSS样式对象
 */
export function getLevelTagStyle(gradient: string): Record<string, string> {
  const rgb = extractFirstColor(gradient)
  if (!rgb) {
    return {
      color: '#606266 !important',
      background: 'rgba(96,98,102,0.08) !important',
      border: '1px solid rgba(96,98,102,0.2) !important'
    }
  }
  return {
    color: `rgb(${rgb.r},${rgb.g},${rgb.b}) !important`,
    background: `rgba(${rgb.r},${rgb.g},${rgb.b},0.12) !important`,
    border: `1px solid rgba(${rgb.r},${rgb.g},${rgb.b},0.3) !important`
  }
}
