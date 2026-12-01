/**
 * 触发保存成功粒子爆发动效
 * @param target 触发源元素（如按钮）或 MouseEvent
 * @param count 粒子数量，默认 8
 */
export function triggerSuccessParticles(target: HTMLElement | EventTarget | MouseEvent | null, count = 8) {
  let el: HTMLElement | null = null

  if (target instanceof MouseEvent) {
    el = target.target as HTMLElement
  } else if (target instanceof HTMLElement) {
    el = target
  } else if (target) {
    el = target as HTMLElement
  }

  if (!el) return

  const rect = el.getBoundingClientRect()
  const centerX = rect.left + rect.width / 2
  const centerY = rect.top + rect.height / 2

  for (let i = 0; i < count; i++) {
    const particle = document.createElement('div')
    particle.className = 'particle'
    const angle = (Math.PI * 2 * i) / count + (Math.random() - 0.5) * 0.6
    const distance = 40 + Math.random() * 60
    const tx = Math.cos(angle) * distance
    const ty = Math.sin(angle) * distance
    particle.style.left = centerX + 'px'
    particle.style.top = centerY + 'px'
    particle.style.setProperty('--tx', tx + 'px')
    particle.style.setProperty('--ty', ty + 'px')
    document.body.appendChild(particle)
    setTimeout(() => particle.remove(), 700)
  }
}

/**
 * 触发表单抖动动效
 * @param shakeRef 控制抖动的 ref<boolean>
 */
export function triggerFormShake(shakeRef: { value: boolean }) {
  shakeRef.value = true
  setTimeout(() => {
    shakeRef.value = false
  }, 400)
}
