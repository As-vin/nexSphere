<template>
  <canvas ref="canvasRef" class="particle-background"></canvas>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'

const canvasRef = ref<HTMLCanvasElement | null>(null)

interface Particle {
  x: number
  y: number
  vx: number
  vy: number
  baseRadius: number
  baseOpacity: number
  glow: number
}

let ctx: CanvasRenderingContext2D | null = null
let particles: Particle[] = []
let animationId = 0
let mouseX = -1000
let mouseY = -1000
let isVisible = true
let themeRgb = '111, 168, 255'
let isDark = false
let themeObserver: MutationObserver | null = null

const PARTICLE_COUNT = 55
const GLOW_DISTANCE = 60

/**
 * 通过临时 DOM 元素获取 CSS 变量解析后的 RGB 值
 * 解决 Canvas 不支持 oklch() 及 CSS 变量的问题
 */
function getCSSColor(varName: string): string {
  const el = document.createElement('div')
  el.style.position = 'absolute'
  el.style.visibility = 'hidden'
  el.style.color = `var(${varName})`
  document.body.appendChild(el)
  const computed = getComputedStyle(el).color
  document.body.removeChild(el)
  return computed
}

function parseRgb(color: string): string {
  const match = color.match(/rgba?\((\d+),\s*(\d+),\s*(\d+)/)
  if (match) return `${match[1]}, ${match[2]}, ${match[3]}`
  return '111, 168, 255'
}

function checkDarkTheme(): boolean {
  const textColor = getCSSColor('--text-primary')
  const match = textColor.match(/rgba?\((\d+),\s*(\d+),\s*(\d+)/)
  if (match) {
    const r = parseInt(match[1])
    const g = parseInt(match[2])
    const b = parseInt(match[3])
    // 深色主题下文字为白色或接近白色
    return r > 240 && g > 240 && b > 240
  }
  return false
}

function refreshTheme() {
  const primaryColor = getCSSColor('--color-primary')
  themeRgb = parseRgb(primaryColor)
  isDark = checkDarkTheme()
}

function createParticles(width: number, height: number) {
  particles = []
  for (let i = 0; i < PARTICLE_COUNT; i++) {
    particles.push({
      x: Math.random() * width,
      y: Math.random() * height,
      vx: (Math.random() - 0.5) * 0.25,
      vy: (Math.random() - 0.5) * 0.25,
      baseRadius: Math.random() * 1.4 + 0.6,
      baseOpacity: Math.random() * 0.3 + 0.2,
      glow: 0
    })
  }
}

function drawParticles() {
  if (!ctx || !canvasRef.value) return
  const width = canvasRef.value.width
  const height = canvasRef.value.height

  ctx.clearRect(0, 0, width, height)

  for (const p of particles) {
    p.x += p.vx
    p.y += p.vy

    if (p.x < 0 || p.x > width) p.vx *= -1
    if (p.y < 0 || p.y > height) p.vy *= -1
    p.x = Math.max(0, Math.min(width, p.x))
    p.y = Math.max(0, Math.min(height, p.y))

    // 鼠标 hover 点亮，缓慢恢复
    const dx = p.x - mouseX
    const dy = p.y - mouseY
    const dist = Math.sqrt(dx * dx + dy * dy)
    if (dist < GLOW_DISTANCE) {
      p.glow = Math.min(p.glow + 0.06, 1)
    } else {
      p.glow = Math.max(p.glow - 0.012, 0)
    }
  }

  // 绘制星星（粒子）
  for (const p of particles) {
    const radius = p.baseRadius + p.glow * 2.5
    const opacity = Math.min(p.baseOpacity + p.glow * 0.6, 1)

    ctx.beginPath()
    ctx.arc(p.x, p.y, radius, 0, Math.PI * 2)

    const alpha = isDark ? opacity : opacity * 0.6
    ctx.fillStyle = `rgba(${themeRgb}, ${alpha})`

    const shadowBlur = isDark ? 10 + p.glow * 25 : p.glow * 12
    const shadowAlpha = isDark ? 0.35 + p.glow * 0.55 : p.glow * 0.22
    ctx.shadowBlur = shadowBlur
    ctx.shadowColor = `rgba(${themeRgb}, ${shadowAlpha})`

    ctx.fill()
    ctx.shadowBlur = 0
  }
}

function animate() {
  animationId = requestAnimationFrame(animate)
  if (!isVisible) return
  drawParticles()
}

function resize() {
  if (!canvasRef.value) return
  const w = window.innerWidth
  const h = window.innerHeight
  canvasRef.value.width = w
  canvasRef.value.height = h
  createParticles(w, h)
  refreshTheme()
}

function handleMouseMove(e: MouseEvent) {
  mouseX = e.clientX
  mouseY = e.clientY
}

function handleVisibilityChange() {
  isVisible = !document.hidden
}

onMounted(() => {
  if (!canvasRef.value) return
  ctx = canvasRef.value.getContext('2d')
  resize()
  animate()

  window.addEventListener('resize', resize)
  document.addEventListener('mousemove', handleMouseMove)
  document.addEventListener('visibilitychange', handleVisibilityChange)

  themeObserver = new MutationObserver(() => {
    refreshTheme()
  })
  themeObserver.observe(document.documentElement, {
    attributes: true,
    attributeFilter: ['data-theme']
  })
})

onUnmounted(() => {
  cancelAnimationFrame(animationId)
  window.removeEventListener('resize', resize)
  document.removeEventListener('mousemove', handleMouseMove)
  document.removeEventListener('visibilitychange', handleVisibilityChange)
  themeObserver?.disconnect()
})
</script>

<style scoped>
.particle-background {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 0;
}
</style>
