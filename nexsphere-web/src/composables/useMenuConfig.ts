import { ref, computed, watch } from 'vue'
import { getStrategyByKey } from '@/api/strategy'
import { routes } from '@/router/index'
import type { RouteRecordRaw } from 'vue-router'

export interface MenuConfigItem {
  path: string
  visible: boolean
  quickEntry: boolean
}

export interface MenuConfig {
  menus: MenuConfigItem[]
}

const STRATEGY_MENU_FORCE_VISIBLE_KEY = 'nexsphere_strategy_menu_force_visible'

const menuConfig = ref<MenuConfig | null>(null)
const isLoaded = ref(false)

// 策略配置菜单强制显示开关（保底机制，防止用户在菜单配置中误隐藏策略配置后无法找回）
const strategyMenuForceVisible = ref(localStorage.getItem(STRATEGY_MENU_FORCE_VISIBLE_KEY) !== 'false')

watch(strategyMenuForceVisible, (val) => {
  localStorage.setItem(STRATEGY_MENU_FORCE_VISIBLE_KEY, String(val))
})

function getAllMenuRoutes(): RouteRecordRaw[] {
  const layoutRoute = routes.find((r) => r.path === '/')
  const children = layoutRoute?.children || []
  return children.filter((r) => r.meta?.title && !r.meta?.hidden)
}

export function getDefaultMenuConfig(): MenuConfig {
  const allMenus = getAllMenuRoutes()
  return {
    menus: allMenus.map((r) => ({
      path: r.path,
      visible: true,
      quickEntry: r.path === 'workbench' ? false : ['knowledge', 'dispatch', 'device', 'member', 'dashboard', 'strategy', 'password', 'workshop', 'smart-space'].includes(r.path)
    }))
  }
}

export function useMenuConfig() {
  const allMenuRoutes = computed(() => getAllMenuRoutes())

  const visibleMenuRoutes = computed(() => {
    const cfg = menuConfig.value
    if (!cfg?.menus?.length) return allMenuRoutes.value
    const configMap = new Map(cfg.menus.map(m => [m.path, m]))
    return allMenuRoutes.value
      .filter(r => {
        // 策略配置菜单由系统设置中的独立开关直接控制
        if (r.path === 'strategy') return strategyMenuForceVisible.value
        return configMap.get(r.path)?.visible !== false
      })
      .sort((a, b) => {
        const idxA = cfg.menus.findIndex(m => m.path === a.path)
        const idxB = cfg.menus.findIndex(m => m.path === b.path)
        return (idxA === -1 ? 999 : idxA) - (idxB === -1 ? 999 : idxB)
      })
  })

  const quickEntryMenus = computed(() => {
    const cfg = menuConfig.value
    if (!cfg?.menus?.length) {
      return allMenuRoutes.value.filter(r => r.path !== 'workbench').slice(0, 4)
    }
    return cfg.menus
      .filter(m => m.quickEntry && m.visible !== false && m.path !== 'workbench')
      .map(m => allMenuRoutes.value.find(r => r.path === m.path))
      .filter(Boolean) as RouteRecordRaw[]
  })

  async function loadMenuConfig() {
    if (isLoaded.value) return
    try {
      const res = await getStrategyByKey('menu_config')
      if (res?.configValue) {
        menuConfig.value = JSON.parse(res.configValue)
      } else {
        menuConfig.value = getDefaultMenuConfig()
      }
    } catch (e) {
      console.warn('加载菜单配置失败', e)
      menuConfig.value = getDefaultMenuConfig()
    }
    isLoaded.value = true
  }

  function updateMenuConfig(cfg: MenuConfig) {
    menuConfig.value = cfg
  }

  async function reloadMenuConfig() {
    isLoaded.value = false
    await loadMenuConfig()
  }

  return {
    menuConfig,
    allMenuRoutes,
    visibleMenuRoutes,
    quickEntryMenus,
    strategyMenuForceVisible,
    loadMenuConfig,
    reloadMenuConfig,
    updateMenuConfig,
    getDefaultMenuConfig
  }
}
