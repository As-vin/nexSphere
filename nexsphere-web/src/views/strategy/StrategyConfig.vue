<template>
  <div class="strategy-config fade-in">
    <div class="toolbar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索策略名称"
        clearable
        style="width: 260px"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <div class="toolbar-actions">
        <el-button @click="expandAll">
          <el-icon><ChevronsUpDown /></el-icon>一键展开
        </el-button>
        <el-button @click="collapseAll">
          <el-icon><ChevronsDownUp /></el-icon>一键收起
        </el-button>
        <el-button
          :disabled="!hasAnyChanged"
          type="warning"
          @click="handleResetAll"
        >
          <el-icon><RefreshLeft /></el-icon>一键复原
        </el-button>
        <el-button type="primary" :class="{ 'btn-ripple-active': hasAnyChanged }" @click="handleSaveAll($event)">
          <el-icon><Check /></el-icon>保存全部配置
        </el-button>
      </div>
    </div>

    <el-collapse v-model="activeCategories" class="strategy-collapse">
      <el-collapse-item
        v-for="group in filteredGroups"
        :key="group.category"
        :name="group.category"
        class="strategy-collapse-item"
      >
        <template #title>
          <div class="group-title">
            <el-icon class="group-icon" size="18"><Grid /></el-icon>
            <span class="group-label">{{ group.label }}</span>
            <el-tag size="small" type="info">{{ group.strategies.length }}项</el-tag>
          </div>
        </template>

        <div
          class="strategy-list"
          v-loading="loadingCategories.has(group.category)"
          element-loading-text="加载策略配置..."
        >
          <div
            v-for="(item, index) in group.strategies"
            :key="item.strategyKey"
            class="strategy-item glass-card"
          >
            <div class="item-header">
              <div class="item-title">
                <h4>{{ item.strategyName }}</h4>
                <el-tag size="small" :type="tagType(item.strategyType)">{{ item.strategyType }}</el-tag>
                <span v-if="hasChanged(item.strategyKey)" class="dirty-breathe-dot" />
              </div>
              <div class="item-actions">
                <el-button
                  link
                  :disabled="!hasChanged(item.strategyKey)"
                  :type="hasChanged(item.strategyKey) ? 'warning' : ''"
                  @click.stop="resetStrategy(item.strategyKey)"
                  title="复原"
                >
                  <el-icon><RefreshLeft /></el-icon>复原
                </el-button>
                <el-button
                  link
                  :disabled="index === 0"
                  @click.stop="moveUp(group.category, index)"
                  title="上移"
                >
                  <el-icon><CaretTop /></el-icon>
                </el-button>
                <el-button
                  link
                  :disabled="index === group.strategies.length - 1"
                  @click.stop="moveDown(group.category, index)"
                  title="下移"
                >
                  <el-icon><CaretBottom /></el-icon>
                </el-button>
              </div>
            </div>

            <MemberNoRuleForm
              v-if="item.strategyKey === 'member_no_rule'"
              v-model="form.memberNoRule"
            />
            <ColorPaletteForm
              v-if="item.strategyKey === 'member_card_color'"
              v-model="form.memberCardColor"
              @color-changed="handleColorChanged"
            />
            <MemberLevelForm
              v-if="item.strategyKey === 'member_level_strategy'"
              v-model="form.memberLevelStrategy"
              :color-palette="form.memberCardColor.colors"
            />
            <BalanceColorForm
              v-if="item.strategyKey === 'balance_color_strategy'"
              v-model="form.balanceColorStrategy"
            />
            <MemberDeleteSwitchForm
              v-if="item.strategyKey === 'member_delete_switch'"
              v-model="form.memberDeleteSwitch"
            />
            <PointsRuleForm
              v-if="item.strategyKey === 'points_rule'"
              v-model="form.pointsRule"
            />
            <LoginTimeoutForm
              v-if="item.strategyKey === 'login_timeout'"
              v-model="form.loginTimeout"
            />
            <MenuConfigForm
              v-if="item.strategyKey === 'menu_config'"
              v-model="form.menuConfig"
            />
            <AiChatStrategyForm
              v-if="item.strategyKey === 'ai_chat_strategy'"
              v-model="form.aiChatStrategy"
            />
            <AiVendorStrategyForm
              v-if="item.strategyKey === 'ai_vendor_strategy'"
              v-model="form.aiVendorStrategy"
              @secret-dirty="(d) => secretDirtyMap['ai_vendor_strategy'] = d"
            />
            <AsrConfigForm
              v-if="item.strategyKey === 'asr_config'"
              v-model="form.asrConfig"
              @secret-dirty="(d) => secretDirtyMap['asr_config'] = d"
            />
            <PasswordIdleTimeoutForm
              v-if="item.strategyKey === 'password_idle_timeout'"
              v-model="form.passwordIdleTimeout"
            />
          </div>
        </div>
      </el-collapse-item>
    </el-collapse>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch, nextTick } from 'vue'
import { onBeforeRouteLeave } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check, CaretTop, CaretBottom, Search, RefreshLeft, Grid } from '@element-plus/icons-vue'
import { ChevronsDownUp, ChevronsUpDown } from 'lucide-vue-next'
import { getStrategyList, updateStrategy, addStrategy, batchUpdateStrategy } from '@/api/strategy'
import type { StrategyConfig } from '@/api/strategy'
import { batchUpdateDictItems } from '@/api/dict'
import { appConfig } from '@/config/app'
import { triggerSuccessParticles } from '@/utils/animation'
import { saveSecret, saveSecretsBatch } from '@/api/secret'
import MemberNoRuleForm from '@/components/strategy/MemberNoRuleForm.vue'
import MemberLevelForm from '@/components/strategy/MemberLevelForm.vue'
import BalanceColorForm from '@/components/strategy/BalanceColorForm.vue'
import MemberDeleteSwitchForm from '@/components/strategy/MemberDeleteSwitchForm.vue'
import PointsRuleForm from '@/components/strategy/PointsRuleForm.vue'
import LoginTimeoutForm from '@/components/strategy/LoginTimeoutForm.vue'
import ColorPaletteForm from '@/components/strategy/ColorPaletteForm.vue'
import MenuConfigForm from '@/components/strategy/MenuConfigForm.vue'
import AiChatStrategyForm from '@/components/strategy/AiChatStrategyForm.vue'
import AiVendorStrategyForm from '@/components/strategy/AiVendorStrategyForm.vue'
import AsrConfigForm from '@/components/strategy/AsrConfigForm.vue'
import PasswordIdleTimeoutForm from '@/components/strategy/PasswordIdleTimeoutForm.vue'
import type { MenuConfig, MenuConfigItem } from '@/composables/useMenuConfig'
import { getDefaultMenuConfig, useMenuConfig } from '@/composables/useMenuConfig'
import type { AiChatStrategy } from '@/components/strategy/AiChatStrategyForm.vue'
import type { AiVendorStrategy } from '@/components/strategy/AiVendorStrategyForm.vue'
import type { AsrConfigStrategy } from '@/api/asr'

interface MemberNoRule {
  prefix: string
  startNum: number
  length: number
  allowDuplicate: boolean
}

interface LevelConfig {
  code: number
  name: string
  minAmount: number
  gradient: string
}

interface ColorRange {
  min: number
  max: number
  color: string
}

const strategies = ref<StrategyConfig[]>([])
const searchKeyword = ref('')
const STORAGE_KEY = 'nexsphere_strategy_active_categories'
const activeCategories = ref<string[]>(['MEMBER'])
const originalConfigs = reactive<Record<string, string>>({})
const originalSorts = reactive<Record<string, number>>({})
const secretDirtyMap = reactive<Record<string, boolean>>({})
const expandedOnce = reactive<Set<string>>(new Set(['MEMBER']))
const loadingCategories = reactive<Set<string>>(new Set())
const { reloadMenuConfig, strategyMenuForceVisible } = useMenuConfig()

const categoryMap: Record<string, string> = {
  MEMBER: '会员策略配置',
  ROOM: '房间策略配置',
  PRODUCT: '商品策略配置',
  ORDER: '订单策略配置',
  PAYMENT: '支付策略配置',
  SYSTEM: '系统策略配置',
  INTELLIGENT: '智能策略配置'
}

const tagTypeMap: Record<string, any> = {
  RULE: 'primary',
  SWITCH: 'info',
  COLOR: 'success',
  LEVEL: 'warning',
  CONFIG: 'info',
  MENU: 'primary'
}

function tagType(type: string) {
  return tagTypeMap[type] || ''
}

interface CardColor {
  id: number
  gradient: string
}

const form = reactive({
  memberNoRule: {
    prefix: appConfig.defaults.memberNoPrefix,
    startNum: appConfig.defaults.memberNoStartNum,
    length: appConfig.defaults.memberNoLength,
    allowDuplicate: appConfig.defaults.memberNoAllowDuplicate
  } as MemberNoRule,
  memberCardColor: {
    colors: JSON.parse(JSON.stringify(appConfig.defaults.memberCardColors)) as CardColor[]
  },
  memberLevelStrategy: {
    levels: JSON.parse(JSON.stringify(appConfig.defaults.memberLevels)) as LevelConfig[]
  },
  balanceColorStrategy: {
    ranges: JSON.parse(JSON.stringify(appConfig.defaults.balanceColorRanges)) as ColorRange[]
  },
  memberDeleteSwitch: {
    showDeleteButton: appConfig.defaults.showDeleteButton
  },
  pointsRule: {
    rate: appConfig.defaults.pointsRate
  },
  loginTimeout: {
    enabled: appConfig.defaults.loginTimeoutEnabled,
    timeout: appConfig.defaults.loginTimeoutMinutes
  },
  menuConfig: getDefaultMenuConfig() as MenuConfig,
  aiChatStrategy: {
    enabled: true,
    voiceInput: false,
    showTraining: true,
    functionTraining: true,
    style: 'casual',
    responseMode: 'normal',
    customQaList: [],
    enabledFunctions: []
  } as AiChatStrategy,
  aiVendorStrategy: {
    enabled: false,
    mixedMode: false,
    priority: 'vendor',
    vendors: []
  } as AiVendorStrategy,
  asrConfig: {
    enabled: false,
    providers: []
  } as AsrConfigStrategy,
  passwordIdleTimeout: {
    enabled: true,
    timeout: 60
  }
})

const strategyMetaMap: Record<string, { strategyName: string; strategyType: string; category: string; sort: number; description: string }> = {
  member_no_rule: { strategyName: '会员编号规则', strategyType: 'RULE', category: 'MEMBER', sort: 1, description: '会员编号自动生成规则：前缀+序号，序号不足位补0' },
  member_card_color: { strategyName: '会员等级颜色', strategyType: 'COLOR', category: 'MEMBER', sort: 2, description: '会员等级颜色预设，供会员等级配置选择' },
  member_level_strategy: { strategyName: '会员等级配置', strategyType: 'LEVEL', category: 'MEMBER', sort: 3, description: '会员等级根据累计消费金额自动计算' },
  balance_color_strategy: { strategyName: '余额颜色策略', strategyType: 'COLOR', category: 'MEMBER', sort: 4, description: '余额在不同区间展示不同颜色' },
  member_delete_switch: { strategyName: '会员删除按钮开关', strategyType: 'SWITCH', category: 'MEMBER', sort: 5, description: '控制会员列表是否显示删除按钮，默认不显示' },
  points_rule: { strategyName: '积分计算规则', strategyType: 'RULE', category: 'MEMBER', sort: 6, description: '每消费N元积1分，不足部分不计' },
  login_timeout: { strategyName: '登录失效时间', strategyType: 'SWITCH', category: 'SYSTEM', sort: 1, description: '定义登录后多久无操作自动退出，关闭则表示长期有效' },
  menu_config: { strategyName: '菜单配置', strategyType: 'MENU', category: 'SYSTEM', sort: 2, description: '控制菜单是否回显、排序及工作台快捷入口配置' },
  ai_chat_strategy: { strategyName: '智能助手策略配置', strategyType: 'SWITCH', category: 'INTELLIGENT', sort: 1, description: '控制智能助手功能的显隐、对话训练及功能训练等' },
  ai_vendor_strategy: { strategyName: 'AI大模型配置', strategyType: 'CONFIG', category: 'INTELLIGENT', sort: 2, description: '配置第三方AI大模型API，实现更智能的对话能力' },
  asr_config: { strategyName: 'ASR语音配置', strategyType: 'CONFIG', category: 'INTELLIGENT', sort: 3, description: '配置第三方语音识别ASR厂商API，支持多语言/方言识别及语音消费时长统计' },
  password_idle_timeout: { strategyName: '帕斯沃德空闲锁定', strategyType: 'SWITCH', category: 'SYSTEM', sort: 3, description: '帕斯沃德密码管理空闲自动锁定时间配置，最小15秒，关闭则不自动锁定' }
}

// 分类显示顺序：智能策略优先，系统策略始终置底
const categoryOrder = ['INTELLIGENT', 'MEMBER', 'ROOM', 'PRODUCT', 'ORDER', 'PAYMENT', 'SYSTEM']

// 按 category 分组，每组内部按 sort 排序
const groupedStrategies = computed(() => {
  const groups = new Map<string, StrategyConfig[]>()
  for (const s of strategies.value) {
    const list = groups.get(s.category) || []
    list.push(s)
    groups.set(s.category, list)
  }
  const result: { category: string; label: string; strategies: StrategyConfig[] }[] = []
  for (const [cat, list] of groups) {
    list.sort((a, b) => a.sort - b.sort)
    result.push({ category: cat, label: categoryMap[cat] || cat, strategies: list })
  }
  result.sort((a, b) => {
    const idxA = categoryOrder.indexOf(a.category)
    const idxB = categoryOrder.indexOf(b.category)
    return (idxA === -1 ? 999 : idxA) - (idxB === -1 ? 999 : idxB)
  })
  return result
})

// 搜索过滤后的分组
const filteredGroups = computed(() => {
  const kw = searchKeyword.value.trim().toLowerCase()
  if (!kw) return groupedStrategies.value

  const result: { category: string; label: string; strategies: StrategyConfig[] }[] = []
  for (const group of groupedStrategies.value) {
    const matched = group.strategies.filter(s =>
      s.strategyName.toLowerCase().includes(kw) ||
      s.strategyKey.toLowerCase().includes(kw)
    )
    if (matched.length > 0) {
      result.push({ ...group, strategies: matched })
    }
  }
  return result
})

// 搜索时自动展开匹配的分组
watch(filteredGroups, (groups) => {
  if (searchKeyword.value.trim()) {
    activeCategories.value = groups.map(g => g.category)
  }
})

function expandAll() {
  activeCategories.value = groupedStrategies.value.map(g => g.category)
}

function collapseAll() {
  activeCategories.value = []
}

function moveUp(groupCategory: string, index: number) {
  if (index <= 0) return
  const list = strategies.value
    .filter(s => s.category === groupCategory)
    .sort((a, b) => a.sort - b.sort)
  const current = list[index]
  const prev = list[index - 1]
  const tempSort = current.sort
  current.sort = prev.sort
  prev.sort = tempSort
}

function moveDown(groupCategory: string, index: number) {
  const list = strategies.value
    .filter(s => s.category === groupCategory)
    .sort((a, b) => a.sort - b.sort)
  if (index >= list.length - 1) return
  const current = list[index]
  const next = list[index + 1]
  const tempSort = current.sort
  current.sort = next.sort
  next.sort = tempSort
}

function getCurrentConfigValue(key: string): string {
  switch (key) {
    case 'member_no_rule': return JSON.stringify(form.memberNoRule)
    case 'member_card_color': return JSON.stringify(form.memberCardColor)
    case 'member_level_strategy': return JSON.stringify(form.memberLevelStrategy)
    case 'balance_color_strategy': return JSON.stringify(form.balanceColorStrategy)
    case 'member_delete_switch': return JSON.stringify(form.memberDeleteSwitch)
    case 'points_rule': return JSON.stringify(form.pointsRule)
    case 'login_timeout': return JSON.stringify(form.loginTimeout)
    case 'menu_config': return JSON.stringify(form.menuConfig)
    case 'ai_chat_strategy': return JSON.stringify(form.aiChatStrategy)
    case 'ai_vendor_strategy': {
      const vendors = form.aiVendorStrategy.vendors.map((v: any) => ({
        id: v.id,
        name: v.name,
        apiUrl: v.apiUrl,
        model: v.model,
        temperature: v.temperature,
        maxTokens: v.maxTokens,
        remainingTokens: v.remainingTokens,
        remainingCost: v.remainingCost,
        enabled: v.enabled,
        testStatus: v.testStatus || ''
      }))
      return JSON.stringify({
        enabled: form.aiVendorStrategy.enabled,
        mixedMode: form.aiVendorStrategy.mixedMode,
        priority: form.aiVendorStrategy.priority,
        vendors
      })
    }
    case 'asr_config': {
      const providers = form.asrConfig.providers.map((p: any) => ({
        id: p.id,
        provider: p.provider,
        apiUrl: p.apiUrl,
        language: p.language,
        enabled: p.enabled,
        testStatus: p.testStatus || ''
      }))
      return JSON.stringify({ enabled: form.asrConfig.enabled, providers })
    }
    case 'password_idle_timeout': return JSON.stringify(form.passwordIdleTimeout)
    default: return ''
  }
}

function hasChanged(key: string): boolean {
  const original = originalConfigs[key]
  if (original === undefined) return false
  return getCurrentConfigValue(key) !== original
}

const hasAnyChanged = computed(() => {
  const configChanged = Object.keys(originalConfigs).some(key => hasChanged(key))
  const sortChanged = strategies.value.some(
    s => originalSorts[s.strategyKey] !== undefined && originalSorts[s.strategyKey] !== s.sort
  )
  const secretChanged = Object.values(secretDirtyMap).some(v => v)
  return configChanged || sortChanged || secretChanged
})

/**
 * 当颜色配置中的某个颜色被修改时，同步更新等级配置中引用了该旧颜色的等级
 */
function handleColorChanged(payload: { oldGradient: string; newGradient: string }) {
  form.memberLevelStrategy.levels.forEach(level => {
    if (level.gradient === payload.oldGradient) {
      level.gradient = payload.newGradient
    }
  })
}

function doResetStrategy(key: string, silent = false) {
  const original = originalConfigs[key]
  if (!original) return
  try {
    const val = JSON.parse(original)
    switch (key) {
      case 'member_no_rule':
        Object.assign(form.memberNoRule, val)
        break
      case 'member_card_color': {
        const currentColors = form.memberCardColor.colors.map(c => ({ ...c }))
        if (val.colors) {
          // 颜色复原时，同步更新等级配置中引用了旧颜色的等级
          val.colors.forEach((newColor: CardColor) => {
            const oldColor = currentColors.find((c: CardColor) => c.id === newColor.id)
            if (oldColor && oldColor.gradient !== newColor.gradient) {
              form.memberLevelStrategy.levels.forEach(level => {
                if (level.gradient === oldColor.gradient) {
                  level.gradient = newColor.gradient
                }
              })
            }
          })
          form.memberCardColor.colors = val.colors
        }
        break
      }
      case 'member_level_strategy':
        if (val.levels) form.memberLevelStrategy.levels = val.levels
        break
      case 'balance_color_strategy':
        if (val.ranges) form.balanceColorStrategy.ranges = val.ranges
        break
      case 'member_delete_switch':
        Object.assign(form.memberDeleteSwitch, val)
        break
      case 'points_rule':
        Object.assign(form.pointsRule, val)
        break
      case 'login_timeout':
        Object.assign(form.loginTimeout, val)
        break
      case 'ai_chat_strategy':
        Object.assign(form.aiChatStrategy, val)
        break
      case 'ai_vendor_strategy': {
        const vendors = (val.vendors || []).map((v: any) => ({
          id: v.id,
          name: v.name,
          apiUrl: v.apiUrl,
          model: v.model,
          temperature: v.temperature ?? 0.7,
          maxTokens: v.maxTokens ?? 2048,
          remainingTokens: v.remainingTokens ?? null,
          remainingCost: v.remainingCost ?? null,
          enabled: v.enabled ?? false,
          testStatus: v.testStatus || ''
        }))
        form.aiVendorStrategy = {
          enabled: val.enabled ?? false,
          mixedMode: val.mixedMode ?? false,
          priority: val.priority ?? 'vendor',
          vendors
        }
        break
      }
      case 'asr_config': {
        const providers = (val.providers || []).map((p: any) => ({
          id: p.id,
          provider: p.provider,
          apiUrl: p.apiUrl,
          language: p.language ?? 'zh-CN',
          enabled: p.enabled ?? false,
          testStatus: p.testStatus || ''
        }))
        form.asrConfig = {
          enabled: val.enabled ?? false,
          providers
        }
        break
      }
      case 'menu_config':
        if (val.menus) form.menuConfig.menus = val.menus
        break
      case 'password_idle_timeout':
        Object.assign(form.passwordIdleTimeout, val)
        break
    }
    secretDirtyMap[key] = false
    if (!silent) ElMessage.success('已复原')
  } catch (e) {
    console.warn('复原失败', key)
  }
}

function resetStrategy(key: string) {
  doResetStrategy(key)
}

function handleResetAll() {
  for (const key of Object.keys(originalConfigs)) {
    if (hasChanged(key)) {
      doResetStrategy(key, true)
    }
  }
  ElMessage.success('已全部复原')
}

async function loadStrategies() {
  try {
    const res = await getStrategyList() as unknown as StrategyConfig[]
    strategies.value = res
    const parseErrors: string[] = []

    for (const s of res) {
      originalSorts[s.strategyKey] = s.sort
      try {
        const val = JSON.parse(s.configValue)
        switch (s.strategyKey) {
          case 'member_no_rule':
            Object.assign(form.memberNoRule, {
              prefix: appConfig.defaults.memberNoPrefix,
              startNum: appConfig.defaults.memberNoStartNum,
              length: appConfig.defaults.memberNoLength,
              allowDuplicate: appConfig.defaults.memberNoAllowDuplicate,
              ...val
            })
            break
          case 'member_card_color':
            if (val.colors) form.memberCardColor.colors = val.colors
            break
          case 'member_level_strategy':
            if (val.levels) form.memberLevelStrategy.levels = val.levels
            break
          case 'balance_color_strategy':
            if (val.ranges) form.balanceColorStrategy.ranges = val.ranges
            break
          case 'member_delete_switch':
            Object.assign(form.memberDeleteSwitch, {
              showDeleteButton: appConfig.defaults.showDeleteButton,
              ...val
            })
            break
          case 'points_rule':
            Object.assign(form.pointsRule, {
              rate: appConfig.defaults.pointsRate,
              ...val
            })
            break
          case 'login_timeout':
            Object.assign(form.loginTimeout, {
              enabled: appConfig.defaults.loginTimeoutEnabled,
              timeout: appConfig.defaults.loginTimeoutMinutes,
              ...val
            })
            break
          case 'ai_chat_strategy':
            Object.assign(form.aiChatStrategy, {
              enabled: true,
              voiceInput: false,
              showTraining: true,
              functionTraining: true,
              style: 'casual',
              responseMode: 'normal',
              customQaList: [],
              enabledFunctions: [],
              ...val
            })
            break
          case 'ai_vendor_strategy': {
            const cleanedVendors = (val.vendors || []).map((v: any) => ({
              id: v.id,
              name: v.name,
              apiUrl: v.apiUrl,
              model: v.model,
              temperature: v.temperature ?? 0.7,
              maxTokens: v.maxTokens ?? 2048,
              remainingTokens: v.remainingTokens ?? null,
              remainingCost: v.remainingCost ?? null,
              enabled: v.enabled ?? false,
              testStatus: v.testStatus || ''
            }))
            form.aiVendorStrategy = {
              enabled: val.enabled ?? false,
              mixedMode: val.mixedMode ?? false,
              priority: val.priority ?? 'vendor',
              vendors: cleanedVendors
            }
            break
          }
          case 'asr_config': {
            const cleanedProviders = (val.providers || []).map((p: any) => ({
              id: p.id,
              provider: p.provider,
              apiUrl: p.apiUrl,
              language: p.language ?? 'zh-CN',
              enabled: p.enabled ?? false,
              testStatus: p.testStatus || ''
            }))
            form.asrConfig = {
              enabled: val.enabled ?? false,
              providers: cleanedProviders
            }
            break
          }
          case 'password_idle_timeout':
            Object.assign(form.passwordIdleTimeout, {
              enabled: true,
              timeout: 60,
              ...val
            })
            break
          case 'menu_config': {
            const defaultMenus = getDefaultMenuConfig().menus
            const validPaths = new Set(defaultMenus.map(dm => dm.path))

            if (val.menus && Array.isArray(val.menus)) {
              const invalidItems: any[] = []
              const validMenus: MenuConfigItem[] = []

              // 以数据库配置的顺序为准，逐项校验
              for (const m of val.menus) {
                if (!m || typeof m !== 'object' || !m.path || !validPaths.has(m.path)) {
                  invalidItems.push(m)
                  continue
                }
                const dm = defaultMenus.find(d => d.path === m.path)!
                validMenus.push({
                  path: m.path,
                  visible: m.visible === true || m.visible === false ? m.visible : dm.visible,
                  quickEntry: m.quickEntry === true || m.quickEntry === false ? m.quickEntry : dm.quickEntry
                })
              }

              // 补充路由中有但数据库配置中缺失的菜单（放在末尾）
              for (const dm of defaultMenus) {
                if (!validMenus.find(m => m.path === dm.path)) {
                  validMenus.push({ ...dm })
                }
              }

              if (invalidItems.length > 0) {
                console.warn('菜单配置中存在无效项', invalidItems)
                ElMessage.warning('菜单配置数据异常已自动修复')
              }

              form.menuConfig.menus = validMenus

              // 系统设置开关优先于数据库值，确保策略配置菜单显示状态即时同步
              const strategyMenuItem = validMenus.find(m => m.path === 'strategy')
              if (strategyMenuItem) {
                strategyMenuItem.visible = strategyMenuForceVisible.value
              }
            } else {
              // 数据库中 menus 字段缺失或格式错误，使用全量默认配置
              form.menuConfig.menus = defaultMenus.map(dm => ({ ...dm }))
              ElMessage.warning('菜单配置格式异常已使用默认配置')
            }
            break
          }
        }
      } catch (e) {
        console.warn('解析策略配置失败', s.strategyKey)
        parseErrors.push(s.strategyKey)
      }
    }

    if (parseErrors.length > 0) {
      ElMessage.error(`策略配置 ${parseErrors.join(' ')} 数据格式错误已使用默认配置`)
    }

    // 自动补充数据库中缺失的默认策略（新增策略时首次使用）
    for (const [key, meta] of Object.entries(strategyMetaMap)) {
      if (!strategies.value.find(s => s.strategyKey === key)) {
        strategies.value.push({
          id: '',
          strategyKey: key,
          strategyName: meta.strategyName,
          strategyType: meta.strategyType,
          category: meta.category,
          sort: meta.sort,
          configValue: getCurrentConfigValue(key),
          description: meta.description,
          status: 1
        } as StrategyConfig)
      }
    }

    // 统一用前端序列化逻辑设置原始值，避免前后端 JSON 属性顺序不一致导致 hasChanged 误判
    for (const s of strategies.value) {
      originalConfigs[s.strategyKey] = getCurrentConfigValue(s.strategyKey)
    }

    // 加载完成后重置密钥变更标记（避免子组件初始化时误触发）
    Object.keys(secretDirtyMap).forEach(key => secretDirtyMap[key] = false)

    // 使用 nextTick 确保子组件完全初始化、watch 回调执行完毕后再最终统一重置
    // 防止 AsrConfigForm / AiVendorStrategyForm 的 immediate watch 误判为 dirty
    await nextTick()
    Object.keys(secretDirtyMap).forEach(key => secretDirtyMap[key] = false)
    for (const s of strategies.value) {
      originalConfigs[s.strategyKey] = getCurrentConfigValue(s.strategyKey)
    }

    // 将登录超时策略同步到 localStorage，供路由守卫使用
    const timeoutCfg = strategies.value.find(s => s.strategyKey === 'login_timeout')
    if (timeoutCfg) {
      localStorage.setItem('nexsphere_login_timeout', timeoutCfg.configValue)
    }
    // 将帕斯沃德空闲锁定策略同步到 localStorage
    const passwordIdleCfg = strategies.value.find(s => s.strategyKey === 'password_idle_timeout')
    if (passwordIdleCfg) {
      localStorage.setItem('nexsphere_password_idle_timeout', passwordIdleCfg.configValue)
    }
  } catch (e) {
    // 错误已在拦截器处理
  }
}

// 从 localStorage 恢复折叠状态
onMounted(() => {
  const saved = localStorage.getItem(STORAGE_KEY)
  if (saved) {
    try {
      const parsed = JSON.parse(saved)
      if (Array.isArray(parsed)) {
        activeCategories.value = parsed
      }
    } catch (e) {
      // 解析失败使用默认值
    }
  }
})

// 持久化折叠状态（仅在非搜索状态下保存，避免搜索临时展开状态被持久化）
watch(activeCategories, (val) => {
  if (!searchKeyword.value.trim()) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(val))
  }
  // 所有分类懒加载：首次展开时显示转圈加载，延迟渲染内容
  for (const cat of val) {
    if (!expandedOnce.has(cat)) {
      loadingCategories.add(cat)
      setTimeout(() => {
        expandedOnce.add(cat)
        loadingCategories.delete(cat)
      }, 400)
    }
  }
}, { deep: true })

async function handleSaveAll(e?: MouseEvent) {
  // 保存时将表单中策略配置菜单的可见性同步到系统设置开关，确保 Layout 实时响应
  const strategyItem = form.menuConfig.menus.find(m => m.path === 'strategy')
  if (strategyItem) {
    strategyMenuForceVisible.value = strategyItem.visible
  }

  // 收集所有策略的当前配置值
  const allConfigs: { key: string; value: string }[] = [
    { key: 'member_no_rule', value: JSON.stringify(form.memberNoRule) },
    { key: 'member_card_color', value: JSON.stringify(form.memberCardColor) },
    { key: 'member_level_strategy', value: JSON.stringify(form.memberLevelStrategy) },
    { key: 'balance_color_strategy', value: JSON.stringify(form.balanceColorStrategy) },
    { key: 'member_delete_switch', value: JSON.stringify(form.memberDeleteSwitch) },
    { key: 'points_rule', value: JSON.stringify(form.pointsRule) },
    { key: 'login_timeout', value: JSON.stringify(form.loginTimeout) },
    { key: 'menu_config', value: JSON.stringify(form.menuConfig) },
    { key: 'ai_chat_strategy', value: JSON.stringify(form.aiChatStrategy) },
    {
      key: 'ai_vendor_strategy',
      value: JSON.stringify({
        enabled: form.aiVendorStrategy.enabled,
        mixedMode: form.aiVendorStrategy.mixedMode,
        priority: form.aiVendorStrategy.priority,
        vendors: form.aiVendorStrategy.vendors.map((v: any) => ({
          id: v.id,
          name: v.name,
          apiUrl: v.apiUrl,
          model: v.model,
          temperature: v.temperature,
          maxTokens: v.maxTokens,
          remainingTokens: v.remainingTokens,
          remainingCost: v.remainingCost,
          enabled: v.enabled,
          testStatus: v.testStatus || ''
        }))
      })
    },
    { key: 'asr_config', value: JSON.stringify({ enabled: form.asrConfig.enabled, providers: form.asrConfig.providers.map((p: any) => ({ id: p.id, provider: p.provider, apiUrl: p.apiUrl, language: p.language, enabled: p.enabled, testStatus: p.testStatus || '' })) }) },
    { key: 'password_idle_timeout', value: JSON.stringify(form.passwordIdleTimeout) }
  ]

  // 筛选出仅变更的策略配置 + 排序变更的策略
  const changedConfigs: Partial<StrategyConfig>[] = []
  const changedKeys: string[] = []
  for (const cfg of allConfigs) {
    const original = originalConfigs[cfg.key]
    const strategy = strategies.value.find(s => s.strategyKey === cfg.key)
    const sortChanged = strategy && originalSorts[strategy.strategyKey] !== undefined && originalSorts[strategy.strategyKey] !== strategy.sort
    if (original !== undefined && original !== cfg.value) {
      changedKeys.push(cfg.key)
      if (strategy) {
        changedConfigs.push({ id: strategy.id, strategyKey: cfg.key, configValue: cfg.value, sort: strategy.sort })
      } else {
        const meta = strategyMetaMap[cfg.key]
        changedConfigs.push({
          strategyKey: cfg.key,
          strategyName: meta.strategyName,
          strategyType: meta.strategyType,
          category: meta.category,
          sort: meta.sort,
          configValue: cfg.value,
          description: meta.description,
          status: 1
        })
      }
    } else if (sortChanged && strategy) {
      changedKeys.push(cfg.key)
      changedConfigs.push({ id: strategy.id, strategyKey: cfg.key, configValue: cfg.value, sort: strategy.sort })
    }
  }

  // 无任何变更时直接提示
  if (changedConfigs.length === 0 && !Object.values(secretDirtyMap).some(v => v)) {
    ElMessage.info('没有需要保存的变更')
    return
  }

  try {
    // 批量保存变更的策略配置
    if (changedConfigs.length > 0) {
      await batchUpdateStrategy(changedConfigs)
      // 更新原始值
      for (const cfg of allConfigs) {
        if (changedKeys.includes(cfg.key)) {
          originalConfigs[cfg.key] = cfg.value
        }
      }
      for (const s of strategies.value) {
        originalSorts[s.strategyKey] = s.sort
      }
    }

    // 保存敏感密钥到独立加密表（仅当对应策略的密钥被用户主动修改过才保存，防止误覆盖）
    if (secretDirtyMap['ai_vendor_strategy']) {
      for (const v of form.aiVendorStrategy.vendors) {
        if (v.apiKey && v.apiKey.trim()) {
          try {
            await saveSecret({
              refType: 'ai_vendor',
              refId: v.id,
              secretType: 'apiKey',
              secretValue: v.apiKey.trim()
            })
          } catch (secretErr: any) {
            console.warn('保存AI vendor密钥失败', secretErr)
          }
        }
      }
    }
    if (secretDirtyMap['asr_config']) {
      for (const p of form.asrConfig.providers) {
        const secrets: Record<string, string> = {}
        if (p.apiKey && p.apiKey.trim()) secrets.apiKey = p.apiKey.trim()
        if (p.apiSecret && p.apiSecret.trim()) secrets.apiSecret = p.apiSecret.trim()
        if (p.appId && p.appId.trim()) secrets.appId = p.appId.trim()
        if (Object.keys(secrets).length > 0) {
          try {
            await saveSecretsBatch({
              refType: 'asr_provider',
              refId: p.provider,
              secrets
            })
          } catch (secretErr: any) {
            console.warn('保存ASR provider密钥失败', secretErr)
          }
        }
      }
    }

    // 会员等级策略变更时同步字典项
    if (changedKeys.includes('member_level_strategy')) {
      try {
        const levelCfg = form.memberLevelStrategy
        const dictItems = (levelCfg.levels || []).map((l: any) => ({
          itemCode: String(l.code),
          itemName: l.name,
          itemValue: JSON.stringify({ gradient: l.gradient }),
          sort: l.code
        }))
        if (dictItems.length > 0) {
          await batchUpdateDictItems('member_level', dictItems)
        }
      } catch (dictErr: any) {
        console.warn('同步字典项失败', dictErr)
        ElMessage.warning('策略已保存但字典项同步失败等级名称可能不一致')
      }
    }

    // 将登录超时策略同步到 localStorage，供路由守卫使用
    localStorage.setItem('nexsphere_login_timeout', JSON.stringify(form.loginTimeout))
    // 将帕斯沃德空闲锁定策略同步到 localStorage
    localStorage.setItem('nexsphere_password_idle_timeout', JSON.stringify(form.passwordIdleTimeout))
    // 保存成功后清空密钥变更标记
    Object.keys(secretDirtyMap).forEach(key => secretDirtyMap[key] = false)
    form.aiVendorStrategy.vendors.forEach(v => { v.apiKey = '' })
    form.asrConfig.providers.forEach(p => { p.apiKey = ''; p.apiSecret = ''; p.appId = '' })
    if (e) triggerSuccessParticles(e)
    ElMessage.success('保存成功')
    await loadStrategies()
    // 菜单配置保存后实时刷新 Layout 和 Workbench
    await reloadMenuConfig()
  } catch (e) {
    // 错误已在拦截器处理
  }
}

onMounted(loadStrategies)

// 路由守卫：未保存配置时离开页面弹窗提示
onBeforeRouteLeave(async (to, from, next) => {
  if (!hasAnyChanged.value) {
    next()
    return
  }
  try {
    await ElMessageBox.confirm('是否保存修改后的配置', '提示', {
      confirmButtonText: '保存',
      cancelButtonText: '不保存',
      type: 'warning',
      distinguishCancelAndClose: true
    })
    await handleSaveAll()
    next()
  } catch (action: any) {
    if (action === 'cancel') {
      next()
    } else {
      next(false)
    }
  }
})
</script>

<style scoped lang="scss">
.strategy-config {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
  overflow: hidden;
}

.toolbar {
  position: sticky;
  top: 0;
  z-index: 10;
  background: var(--bg-page);
  padding: 8px 0;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.toolbar-actions {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 12px;
  padding-right: 16px;
}

.strategy-collapse {
  flex: 1;
  overflow-y: auto;
  padding-right: 4px;

  :deep(.el-collapse-item__header) {
    position: sticky;
    top: 0;
    z-index: 5;
    border-radius: var(--radius-base);
    background: var(--bg-card);
    backdrop-filter: blur(12px);
    -webkit-backdrop-filter: blur(12px);
    border: 1px solid var(--border-color);
    margin-bottom: 8px;
    padding-left: 16px;
    padding-right: 16px;
    font-size: 16px;
    font-weight: 600;
    color: var(--text-primary);
    transition: var(--transition-base);

    &:hover {
      border-color: var(--border-glow);
      box-shadow: var(--shadow-glow);
    }
  }

  :deep(.el-collapse-item__wrap) {
    border-radius: var(--radius-base);
    background: transparent;
    border: none;
  }

  :deep(.el-collapse-item__content) {
    padding-bottom: 16px;
  }
}

.group-title {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-left: 12px;
}

.group-icon {
  color: var(--color-primary);
  opacity: 0.9;
}

.strategy-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.strategy-item {
  padding: 20px;
}

.item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.item-title {
  display: flex;
  align-items: center;
  gap: 10px;

  h4 {
    margin: 0;
    font-size: 15px;
    color: var(--text-primary);
  }

  .dirty-breathe-dot {
    margin-left: 4px;
  }
}

.item-actions {
  display: flex;
  align-items: center;
  gap: 4px;
}

.level-list,
.color-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.level-item,
.color-item {
  padding: 10px;
  border-radius: 6px;
  background: var(--bg-primary);
}


</style>
