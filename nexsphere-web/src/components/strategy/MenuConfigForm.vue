<template>
  <div class="menu-config-form">
    <div class="menu-table-header">
      <span class="col-name">菜单名称</span>
      <span class="col-switch">显示</span>
      <span class="col-switch col-switch-wide">
        <span>快捷入口</span>
        <div class="col-switch-actions">
          <el-button link type="success" size="small" @click="setAllQuickEntry(true)">全开</el-button>
          <el-button link type="danger" size="small" @click="setAllQuickEntry(false)">全关</el-button>
        </div>
      </span>
      <span class="col-action">排序</span>
    </div>
    <div class="menu-list">
      <div
        v-for="(item, index) in modelValue.menus"
        :key="item.path"
        class="menu-item-row"
        :class="{ 'row-flash-active': flashingRows.has(index) }"
      >
        <div class="menu-info">
          <el-icon size="16"><component :is="iconMap[getMenuIcon(item.path)]" /></el-icon>
          <span>{{ getMenuTitle(item.path) }}</span>
          <el-tag v-if="item.path === 'strategy'" size="small" type="info" style="margin-left: 4px">系统设置双向控制</el-tag>
        </div>
        <div class="menu-switches">
          <el-switch
            :model-value="item.visible ?? true"
            inline-prompt
            active-text="开"
            inactive-text="关"
            style="--el-switch-on-color: #409EFF"
            @update:model-value="val => toggleVisible(index, Boolean(val))"
          />
        </div>
        <div class="menu-switches menu-switches-wide">
          <el-switch
            :model-value="item.quickEntry ?? false"
            inline-prompt
            active-text="开"
            inactive-text="关"
            :disabled="item.path === 'workbench'"
            style="--el-switch-on-color: #67C23A"
            @update:model-value="val => toggleQuickEntry(index, Boolean(val))"
          />
        </div>
        <div class="menu-actions">
          <el-button link :disabled="index === 0" @click="moveUp(index)">
            <el-icon><ArrowUp /></el-icon>
          </el-button>
          <el-button link :disabled="index === modelValue.menus.length - 1" @click="moveDown(index)">
            <el-icon><ArrowDown /></el-icon>
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, watch, onMounted, onUnmounted, ref } from 'vue'
import { ArrowUp, ArrowDown, HomeFilled, Odometer, User, Setting, Cpu, Collection, Lock, MagicStick, Monitor } from '@element-plus/icons-vue'
import { BugPlay } from 'lucide-vue-next'
import { routes } from '@/router/index'
import type { MenuConfig } from '@/composables/useMenuConfig'
import { useMenuConfig } from '@/composables/useMenuConfig'

const props = defineProps<{
  modelValue: MenuConfig
}>()

const emit = defineEmits<{
  'update:modelValue': [val: MenuConfig]
}>()

const flashingRows = ref<Set<number>>(new Set())

function triggerFlash(index: number) {
  flashingRows.value.add(index)
  setTimeout(() => {
    flashingRows.value.delete(index)
  }, 1200)
}

const { strategyMenuForceVisible } = useMenuConfig()

// 同步策略配置菜单可见性到表单
function syncStrategyVisible(val: boolean) {
  const idx = props.modelValue.menus.findIndex(m => m.path === 'strategy')
  if (idx !== -1 && props.modelValue.menus[idx].visible !== val) {
    const menus = [...props.modelValue.menus]
    menus[idx] = { ...menus[idx], visible: val }
    emit('update:modelValue', { ...props.modelValue, menus })
  }
}

// 系统设置抽屉中开关变化时，同步更新表单 modelValue
const stopWatch = watch(strategyMenuForceVisible, syncStrategyVisible)

// 挂载时手动同步一次，避免 immediate: true 在组件创建初期强制触发更新导致 vnode 不一致
onMounted(() => {
  syncStrategyVisible(strategyMenuForceVisible.value)
})

onUnmounted(() => {
  stopWatch()
})

const iconMap: Record<string, any> = {
  HomeFilled,
  Odometer,
  User,
  Setting,
  Cpu,
  BugPlay,
  Collection,
  Lock,
  MagicStick,
  Monitor
}

const allRoutes = (() => {
  const layoutRoute = routes.find((r) => r.path === '/')
  return (layoutRoute?.children || []).filter((r) => r.meta?.title && !r.meta?.hidden)
})()

function getMenuIcon(path: string) {
  const route = allRoutes.find(r => r.path === path)
  return (route?.meta?.icon as string) || 'HomeFilled'
}

function getMenuTitle(path: string) {
  const route = allRoutes.find(r => r.path === path)
  return (route?.meta?.title as string) || path
}

function moveUp(index: number) {
  if (index <= 0) return
  const menus = [...props.modelValue.menus]
  const temp = menus[index]
  menus[index] = menus[index - 1]
  menus[index - 1] = temp
  emit('update:modelValue', { ...props.modelValue, menus })
}

function moveDown(index: number) {
  const menus = [...props.modelValue.menus]
  if (index >= menus.length - 1) return
  const temp = menus[index]
  menus[index] = menus[index + 1]
  menus[index + 1] = temp
  emit('update:modelValue', { ...props.modelValue, menus })
}

function toggleVisible(index: number, val: boolean) {
  triggerFlash(index)
  const menus = [...props.modelValue.menus]
  menus[index] = { ...menus[index], visible: val }
  emit('update:modelValue', { ...props.modelValue, menus })
}

function toggleQuickEntry(index: number, val: boolean) {
  triggerFlash(index)
  const menus = [...props.modelValue.menus]
  menus[index] = { ...menus[index], quickEntry: val }
  emit('update:modelValue', { ...props.modelValue, menus })
}

function setAllQuickEntry(val: boolean) {
  const menus = [...props.modelValue.menus]
  let changed = false
  menus.forEach((menu, index) => {
    if (menu.path === 'workbench') return
    if (menu.quickEntry !== val) {
      menus[index] = { ...menus[index], quickEntry: val }
      changed = true
      triggerFlash(index)
    }
  })
  if (changed) {
    emit('update:modelValue', { ...props.modelValue, menus })
  }
}
</script>

<style scoped lang="scss">
.menu-config-form {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.menu-table-header {
  display: flex;
  align-items: center;
  padding: 0 12px;
  font-size: 13px;
  color: var(--text-secondary);
  font-weight: 600;

  .col-name { flex: 1; }
  .col-switch { width: 80px; text-align: center; }
  .col-switch-wide { width: 120px; display: flex; flex-direction: column; align-items: center; gap: 2px; }
  .col-switch-actions { display: flex; gap: 2px; justify-content: center; }
  .col-action { width: 80px; text-align: center; }
}

.menu-item-row {
  display: flex;
  align-items: center;
  padding: 10px 12px;
  border-radius: var(--radius-base);
  background: var(--bg-primary);
  border: 1px solid var(--border-color);
  transition: var(--transition-base);

  &:hover {
    border-color: var(--border-glow);
  }
}

.menu-info {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: var(--text-primary);
}

.menu-switches {
  width: 80px;
  display: flex;
  justify-content: center;
}

.menu-switches-wide {
  width: 120px;
}

.menu-actions {
  width: 80px;
  display: flex;
  justify-content: center;
  gap: 4px;
}
</style>
