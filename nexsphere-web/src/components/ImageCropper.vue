<template>
  <el-dialog
    v-model="dialogVisible"
    title="裁剪封面"
    width="540px"
    :close-on-click-modal="false"
    @close="handleCancel"
  >
    <div ref="cropperContainerRef" class="cropper-container">
      <div ref="canvasWrapRef" class="canvas-wrap" @mousedown="handleMouseDown">
        <canvas ref="canvasRef" class="cropper-canvas" />
        <div class="crop-frame">
          <div class="frame-line frame-top" />
          <div class="frame-line frame-right" />
          <div class="frame-line frame-bottom" />
          <div class="frame-line frame-left" />
          <div class="frame-corner corner-tl" />
          <div class="frame-corner corner-tr" />
          <div class="frame-corner corner-bl" />
          <div class="frame-corner corner-br" />
        </div>
      </div>
      <div class="cropper-mask">
        <div class="mask-top" />
        <div class="mask-bottom" />
        <div class="mask-left" />
        <div class="mask-right" />
      </div>
    </div>

    <div class="cropper-toolbar">
      <el-button text @click="handleRotate(-90)">
        <el-icon><RefreshLeft /></el-icon>左转
      </el-button>
      <el-button text @click="handleRotate(90)">
        <el-icon><RefreshRight /></el-icon>右转
      </el-button>
      <div class="zoom-slider">
        <el-icon><ZoomOut /></el-icon>
        <el-slider v-model="sliderValue" :min="0" :max="100" :step="1" style="width: 180px" @input="handleSliderInput" />
        <el-icon><ZoomIn /></el-icon>
      </div>
      <span class="zoom-percent">{{ Math.round(scale * 100) }}%</span>
    </div>

    <template #footer>
      <el-button @click="handleCancel">取消</el-button>
      <el-button type="primary" @click="handleConfirm">确认</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, watch, nextTick } from 'vue'
import { RefreshLeft, RefreshRight, ZoomOut, ZoomIn } from '@element-plus/icons-vue'

const props = defineProps<{
  visible: boolean
  imageFile: File | null
}>()

const emit = defineEmits<{
  confirm: [file: File]
  cancel: []
}>()

const dialogVisible = ref(false)
const canvasRef = ref<HTMLCanvasElement | null>(null)
const canvasWrapRef = ref<HTMLDivElement | null>(null)
const cropperContainerRef = ref<HTMLDivElement | null>(null)

// 图片状态
let img: HTMLImageElement | null = null
let offsetX = 0
let offsetY = 0
let scale = 1
let rotation = 0 // 0, 1, 2, 3 分别对应 0°, 90°, 180°, 270°

const sliderValue = ref(50)

// 对数滑块映射：slider 0~100 → scale 0.05~5.0
const SCALE_MIN = 0.05
const SCALE_MAX = 5.0

const CANVAS_W = 480
const CANVAS_H = 280
const FRAME_W = 247
const FRAME_H = 130
const FRAME_X = (CANVAS_W - FRAME_W) / 2
const FRAME_Y = (CANVAS_H - FRAME_H) / 2
const EXPORT_W = 988
const EXPORT_H = 520
const EXPORT_RATIO = EXPORT_W / FRAME_W

watch(() => props.visible, (val) => {
  dialogVisible.value = val
  if (val && props.imageFile) {
    nextTick(() => {
      loadImage()
      bindWheel()
    })
  } else {
    unbindWheel()
  }
})

function bindWheel() {
  const el = cropperContainerRef.value
  if (!el) return
  el.addEventListener('wheel', handleWheel, { passive: false })
}

function unbindWheel() {
  const el = cropperContainerRef.value
  if (!el) return
  el.removeEventListener('wheel', handleWheel)
}

function loadImage() {
  if (!props.imageFile) return
  const url = URL.createObjectURL(props.imageFile)
  img = new Image()
  img.onload = () => {
    resetTransform()
    draw()
    URL.revokeObjectURL(url)
  }
  img.src = url
}

// 对数映射：slider(0~100) → scale(SCALE_MIN~SCALE_MAX)
function sliderToScale(v: number) {
  const t = v / 100
  return SCALE_MIN * Math.pow(SCALE_MAX / SCALE_MIN, t)
}

// 反向映射：scale → slider(0~100)
function scaleToSlider(s: number) {
  const clamped = Math.max(SCALE_MIN, Math.min(SCALE_MAX, s))
  return (Math.log(clamped / SCALE_MIN) / Math.log(SCALE_MAX / SCALE_MIN)) * 100
}

function resetTransform() {
  if (!img) return
  rotation = 0
  const { w: rw, h: rh } = getRotatedSize()

  // 初始缩放使图片至少覆盖裁剪框
  const coverScale = Math.max(FRAME_W / rw, FRAME_H / rh)
  scale = Math.max(SCALE_MIN, Math.min(SCALE_MAX, coverScale))
  sliderValue.value = scaleToSlider(scale)

  // 居中
  offsetX = 0
  offsetY = 0
}

function getRotatedSize() {
  if (!img) return { w: 0, h: 0 }
  const isRotated90 = rotation % 2 === 1
  return {
    w: isRotated90 ? img.naturalHeight : img.naturalWidth,
    h: isRotated90 ? img.naturalWidth : img.naturalHeight
  }
}

function clampScale(s: number) {
  return Math.max(SCALE_MIN, Math.min(SCALE_MAX, s))
}

function draw() {
  const canvas = canvasRef.value
  if (!canvas || !img) return
  const ctx = canvas.getContext('2d')
  if (!ctx) return

  canvas.width = CANVAS_W
  canvas.height = CANVAS_H

  // 清空画布
  ctx.fillStyle = '#1a1a2e'
  ctx.fillRect(0, 0, CANVAS_W, CANVAS_H)

  ctx.save()
  // 移动画布中心到裁剪框中心
  ctx.translate(CANVAS_W / 2 + offsetX, CANVAS_H / 2 + offsetY)
  ctx.scale(scale, scale)
  // 旋转图片
  ctx.rotate((rotation * Math.PI) / 2)
  // 绘制图片，居中
  ctx.drawImage(img, -img.naturalWidth / 2, -img.naturalHeight / 2)
  ctx.restore()
}

function handleRotate(deg: number) {
  rotation = (rotation + (deg === 90 ? 1 : -1) + 4) % 4
  // 重新计算旋转后的最小覆盖缩放
  const { w: rw, h: rh } = getRotatedSize()
  const coverScale = Math.max(FRAME_W / rw, FRAME_H / rh)
  // 如果当前缩放不足以覆盖裁剪框，则提升到覆盖比例；否则保持当前缩放
  if (scale < coverScale) {
    scale = clampScale(coverScale)
  }
  sliderValue.value = scaleToSlider(scale)
  offsetX = 0
  offsetY = 0
  draw()
}

function handleSliderInput(val: number) {
  scale = sliderToScale(val)
  draw()
}

function handleWheel(e: WheelEvent) {
  e.preventDefault()
  e.stopPropagation()
  // 滚轮缩放：以当前 scale 为基准，按相对比例缩放
  const absDelta = Math.abs(e.deltaY)
  const ratio = absDelta > 50 ? 0.95 : absDelta > 20 ? 0.97 : 0.99
  const nextScale = e.deltaY > 0 ? scale * ratio : scale / ratio
  scale = clampScale(nextScale)
  sliderValue.value = scaleToSlider(scale)
  draw()
}

// 拖拽
let dragging = false
let lastX = 0
let lastY = 0

function handleMouseDown(e: MouseEvent) {
  dragging = true
  lastX = e.clientX
  lastY = e.clientY
  const handleMove = (ev: MouseEvent) => {
    if (!dragging) return
    const dx = ev.clientX - lastX
    const dy = ev.clientY - lastY
    offsetX += dx
    offsetY += dy
    lastX = ev.clientX
    lastY = ev.clientY
    draw()
  }
  const handleUp = () => {
    dragging = false
    window.removeEventListener('mousemove', handleMove)
    window.removeEventListener('mouseup', handleUp)
  }
  window.addEventListener('mousemove', handleMove)
  window.addEventListener('mouseup', handleUp)
}

function handleConfirm() {
  if (!img) return
  // 在离屏 canvas 上绘制裁剪区域
  const outCanvas = document.createElement('canvas')
  const outCtx = outCanvas.getContext('2d')
  if (!outCtx) return

  outCanvas.width = EXPORT_W
  outCanvas.height = EXPORT_H

  outCtx.save()
  outCtx.translate(EXPORT_W / 2 + offsetX * EXPORT_RATIO, EXPORT_H / 2 + offsetY * EXPORT_RATIO)
  outCtx.scale(scale * EXPORT_RATIO, scale * EXPORT_RATIO)
  outCtx.rotate((rotation * Math.PI) / 2)
  outCtx.drawImage(img, -img.naturalWidth / 2, -img.naturalHeight / 2)
  outCtx.restore()

  outCanvas.toBlob((blob) => {
    if (!blob) return
    const file = new File([blob], props.imageFile?.name || 'cover.jpg', { type: 'image/jpeg' })
    emit('confirm', file)
    dialogVisible.value = false
  }, 'image/jpeg', 0.92)
}

function handleCancel() {
  dialogVisible.value = false
  emit('cancel')
}
</script>

<style scoped lang="scss">
.cropper-container {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #0f0f23;
  border-radius: 8px;
  overflow: hidden;
  user-select: none;
}

.canvas-wrap {
  position: relative;
  width: 480px;
  height: 280px;
  cursor: grab;
  overflow: hidden;
}

.canvas-wrap:active {
  cursor: grabbing;
}

.cropper-canvas {
  display: block;
}

.crop-frame {
  position: absolute;
  left: 116px;
  top: 75px;
  width: 247px;
  height: 130px;
  pointer-events: none;
  z-index: 2;
}

.frame-line {
  position: absolute;
  background: var(--color-primary);
}

.frame-top {
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
}

.frame-right {
  top: 0;
  right: 0;
  bottom: 0;
  width: 2px;
}

.frame-bottom {
  bottom: 0;
  left: 0;
  right: 0;
  height: 2px;
}

.frame-left {
  top: 0;
  left: 0;
  bottom: 0;
  width: 2px;
}

.frame-corner {
  position: absolute;
  width: 12px;
  height: 12px;
  border-color: var(--color-primary);
  border-style: solid;
}

.corner-tl {
  top: -2px;
  left: -2px;
  border-width: 3px 0 0 3px;
}

.corner-tr {
  top: -2px;
  right: -2px;
  border-width: 3px 3px 0 0;
}

.corner-bl {
  bottom: -2px;
  left: -2px;
  border-width: 0 0 3px 3px;
}

.corner-br {
  bottom: -2px;
  right: -2px;
  border-width: 0 3px 3px 0;
}

.cropper-mask {
  position: absolute;
  inset: 0;
  pointer-events: none;
  z-index: 1;
}

.mask-top,
.mask-bottom,
.mask-left,
.mask-right {
  position: absolute;
  background: rgba(0, 0, 0, 0.65);
}

.mask-top {
  top: 0;
  left: 0;
  right: 0;
  height: 75px;
}

.mask-bottom {
  bottom: 0;
  left: 0;
  right: 0;
  height: 75px;
}

.mask-left {
  top: 75px;
  left: 0;
  width: 116px;
  bottom: 75px;
}

.mask-right {
  top: 75px;
  right: 0;
  width: 117px;
  bottom: 75px;
}

.cropper-toolbar {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-top: 16px;
  padding: 0 12px;
}

.zoom-slider {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: 8px;
}

.zoom-percent {
  font-size: 13px;
  color: var(--text-secondary);
  min-width: 44px;
  text-align: right;
}

:deep(.el-slider__bar) {
  background-color: var(--color-primary);
}

:deep(.el-slider__button) {
  border-color: var(--color-primary);
}
</style>
