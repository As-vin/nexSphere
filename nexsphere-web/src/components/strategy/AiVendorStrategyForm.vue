<template>
  <div class="ai-vendor-strategy-form">
    <el-form label-width="140px">
      <el-form-item label="启用AI大模型">
        <el-switch
          v-model="form.enabled"
          inline-prompt
          active-text="开启"
          inactive-text="关闭"
          style="--el-switch-on-color: var(--color-success)"
        />
        <span class="form-hint">开启后将优先使用配置的第三方AI大模型进行对话</span>
      </el-form-item>

      <template v-if="form.enabled">
        <el-form-item label="混用模式">
          <el-switch
            v-model="form.mixedMode"
            inline-prompt
            active-text="开启"
            inactive-text="关闭"
          />
          <span class="form-hint">开启后本地智能助手与第三方AI大模型可同时响应</span>
        </el-form-item>

        <el-form-item label="响应优先级">
          <el-radio-group v-model="form.priority" :disabled="!form.mixedMode">
            <el-radio-button label="local">本地优先</el-radio-button>
            <el-radio-button label="vendor">AI大模型优先</el-radio-button>
          </el-radio-group>
          <span class="form-hint">混用模式下，优先采用哪一方的回复</span>
        </el-form-item>

        <el-form-item label="AI大模型配置">
          <div class="vendor-list">
            <div
              v-for="(vendor, index) in form.vendors"
              :key="vendor.id"
              class="vendor-card"
              :class="{ collapsed: collapsedVendorIds.has(vendor.id) }"
            >
              <!-- 折叠态头部 -->
              <div class="vendor-header" @click="toggleCollapse(vendor)">
                <el-icon class="collapse-icon" size="16">
                  <ArrowRight v-if="collapsedVendorIds.has(vendor.id)" />
                  <ArrowDown v-else />
                </el-icon>
                <span class="vendor-name">{{ vendor.name || `AI大模型 ${index + 1}` }}</span>
                <span class="conn-status" :class="getTestState(vendor.id).testStatus">
                  <span class="conn-dot" />
                  {{ getTestState(vendor.id).testStatus === 'success' ? '已连接' : '未连接' }}
                </span>
                <div class="header-meta">
                  <span v-if="vendor.remainingTokens" class="meta-item">
                    余量 {{ vendor.remainingTokens }}T
                  </span>
                  <span v-else-if="vendor.remainingCost" class="meta-item">
                    余额 ¥{{ vendor.remainingCost }}
                  </span>
                </div>
                <el-radio
                  v-model="activeVendorId"
                  :label="vendor.id"
                  @click.stop
                  @change="handleActiveChange(vendor.id)"
                >
                  启用
                </el-radio>
                <div class="header-actions" @click.stop>
                  <el-button size="small" @click="testVendor(vendor)" :loading="getTestState(vendor.id).testing">
                    <el-icon><Connection /></el-icon>
                    测试
                  </el-button>
                  <el-button
                    size="small"
                    type="danger"
                    plain
                    :icon="Delete"
                    @click="removeVendor(index)"
                  >
                    删除
                  </el-button>
                </div>
              </div>

              <!-- 展开态内容 -->
              <div v-show="!collapsedVendorIds.has(vendor.id)" class="vendor-body">
                <el-form-item label="AI大模型名称" :label-width="'110px'">
                  <el-input
                    v-model="vendor.name"
                    placeholder="如：OpenAI、文心一言、通义千问"
                    maxlength="30"
                  />
                </el-form-item>
                <el-form-item label="API地址" :label-width="'110px'">
                  <el-input
                    v-model="vendor.apiUrl"
                    placeholder="如：https://api.openai.com/v1/chat/completions"
                  />
                </el-form-item>
                <el-form-item label="API Key" :label-width="'110px'">
                  <el-input
                    v-model="vendor.apiKey"
                    :name="'ai-apikey-' + vendor.id"
                    type="password"
                    show-password
                    autocomplete="new-password"
                    :placeholder="hasSecretConfigured(vendor.id) ? '已配置（输入新值可替换）' : '请输入API密钥'"
                  />
                </el-form-item>
                <el-form-item label="模型" :label-width="'110px'">
                  <el-input
                    v-model="vendor.model"
                    placeholder="如：gpt-4o、ERNIE-Bot、qwen-turbo"
                  />
                </el-form-item>
                <el-row :gutter="16">
                  <el-col :span="12">
                    <el-form-item label="温度" :label-width="'110px'">
                      <el-tooltip
                        content="温度控制生成文本的随机性。值越低（接近0）回答越确定、保守；值越高（接近2）回答越随机、有创意。一般0.7为平衡值。"
                        placement="top"
                      >
                        <el-slider
                          v-model="vendor.temperature"
                          :min="0"
                          :max="2"
                          :step="0.1"
                          show-stops
                          show-input
                        />
                      </el-tooltip>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="最大Token" :label-width="'110px'">
                      <el-input-number
                        v-model="vendor.maxTokens"
                        :min="256"
                        :max="8192"
                        :step="256"
                        controls-position="right"
                        style="width: 100%"
                      />
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-row :gutter="16">
                  <el-col :span="12">
                    <el-form-item label="剩余Token" :label-width="'110px'">
                      <el-input-number
                        v-model="vendor.remainingTokens"
                        :min="0"
                        :max="999999999"
                        controls-position="right"
                        placeholder="可选"
                        style="width: 100%"
                      />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="剩余费用" :label-width="'110px'">
                      <el-input-number
                        v-model="vendor.remainingCost"
                        :min="0"
                        :precision="2"
                        controls-position="right"
                        placeholder="可选"
                        style="width: 100%"
                      />
                    </el-form-item>
                  </el-col>
                </el-row>
              </div>
            </div>

            <el-button
              v-if="form.vendors.length < 5"
              class="add-vendor-btn"
              @click="addVendor"
            >
              <el-icon><Plus /></el-icon>
              添加AI大模型
            </el-button>
          </div>
        </el-form-item>
      </template>

      <el-form-item label="功能说明">
        <div class="feature-desc">
          <p>AI大模型配置用于接入第三方大模型API，实现更智能的对话能力：</p>
          <ul>
            <li>支持配置多个AI大模型（OpenAI、百度文心、阿里通义、讯飞星火等）</li>
            <li>一次只能启用一个AI大模型，可随时切换</li>
            <li>标题栏显示连接状态（已连接/未连接），测试通过后才可使用</li>
            <li>若AI大模型配置不可用或关闭，自动回退到本地智能助手</li>
            <li>混用模式下可本地与AI大模型同时响应，按优先级展示</li>
            <li>温度参数控制回答的随机性，0.7为常用平衡值</li>
          </ul>
        </div>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { reactive, computed, watch, ref, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Delete, Plus, ArrowRight, ArrowDown, Connection } from '@element-plus/icons-vue'
import { testAiVendor } from '@/api/aiVendor'
import { getSecretStatus } from '@/api/secret'

export interface AiVendorItem {
  id: string
  name: string
  apiUrl: string
  apiKey: string
  model: string
  temperature: number
  maxTokens: number
  remainingTokens: number | null
  remainingCost: number | null
  enabled: boolean
  collapsed?: boolean
  testing?: boolean
  testStatus?: '' | 'success' | 'fail'
}

export interface AiVendorStrategy {
  enabled: boolean
  mixedMode: boolean
  priority: 'local' | 'vendor'
  vendors: AiVendorItem[]
}

const props = defineProps<{
  modelValue: AiVendorStrategy
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', val: AiVendorStrategy): void
  (e: 'secret-dirty', isDirty: boolean): void
}>()

function genId() {
  return 'vendor_' + Date.now() + '_' + Math.random().toString(36).slice(2, 8)
}

const form = reactive<AiVendorStrategy>({
  enabled: props.modelValue.enabled ?? false,
  mixedMode: props.modelValue.mixedMode ?? false,
  priority: props.modelValue.priority ?? 'vendor',
  vendors: (props.modelValue.vendors ?? []).map((v: any) => ({
    id: v.id,
    name: v.name,
    apiUrl: v.apiUrl,
    model: v.model,
    temperature: v.temperature ?? 0.7,
    maxTokens: v.maxTokens ?? 2048,
    remainingTokens: v.remainingTokens ?? null,
    remainingCost: v.remainingCost ?? null,
    enabled: v.enabled ?? false,
    apiKey: '',
    testStatus: v.testStatus || ''
  }))
})

// 测试状态：testStatus 随配置持久化，testing 为临时状态
function getTestState(vendorId: string) {
  const vendor = form.vendors.find(v => v.id === vendorId)
  if (!vendor) return { testing: false, testStatus: '' as '' | 'success' | 'fail' }
  return {
    testing: vendor.testing || false,
    testStatus: vendor.testStatus || ''
  }
}

// 密钥存在状态（仅布尔，不存明文）
const secretStatusMap = ref<Map<string, boolean>>(new Map())

async function loadSecretStatus(vendorId: string) {
  try {
    const status = await getSecretStatus('ai_vendor', vendorId)
    secretStatusMap.value.set(vendorId, status.apiKey || false)
  } catch (e) {
    secretStatusMap.value.set(vendorId, false)
  }
}

function hasSecretConfigured(vendorId: string): boolean {
  return secretStatusMap.value.get(vendorId) || false
}

// 厂商折叠状态仅前端管理，不保存
const collapsedVendorIds = ref<Set<string>>(new Set())

let syncingFromProps = false

// 同步顶层字段（enabled / mixedMode / priority）
watch(() => [props.modelValue.enabled, props.modelValue.mixedMode, props.modelValue.priority], ([en, mm, pr]) => {
  syncingFromProps = true
  form.enabled = en ?? false
  form.mixedMode = mm ?? false
  form.priority = (pr as 'local' | 'vendor') ?? 'vendor'
  nextTick(() => { syncingFromProps = false })
}, { immediate: true })

// 初始化时所有厂商默认折叠，并加载密钥存在状态
watch(() => props.modelValue.vendors, (vendors) => {
  const arr = vendors ?? []
  // 防止子组件自身 emit 导致父组件更新后循环覆盖
  if (form.vendors === arr) return
  syncingFromProps = true
  form.vendors = arr.map((v: any) => ({
    id: v.id,
    name: v.name,
    apiUrl: v.apiUrl,
    model: v.model,
    temperature: v.temperature ?? 0.7,
    maxTokens: v.maxTokens ?? 2048,
    remainingTokens: v.remainingTokens ?? null,
    remainingCost: v.remainingCost ?? null,
    enabled: v.enabled ?? false,
    apiKey: '',
    testStatus: v.testStatus || ''
  }))
  collapsedVendorIds.value = new Set(arr.map(v => v.id))
  arr.forEach(v => loadSecretStatus(v.id))
  nextTick(() => { syncingFromProps = false })
}, { immediate: true })

const activeVendorId = computed({
  get: () => {
    const active = form.vendors.find(v => v.enabled)
    return active ? active.id : ''
  },
  set: (val: string) => {
    form.vendors.forEach(v => {
      v.enabled = v.id === val
    })
  }
})

function handleActiveChange(id: string) {
  form.vendors.forEach(v => {
    v.enabled = v.id === id
  })
}

function toggleCollapse(vendor: AiVendorItem) {
  const set = new Set(collapsedVendorIds.value)
  if (set.has(vendor.id)) {
    set.delete(vendor.id)
  } else {
    set.add(vendor.id)
  }
  collapsedVendorIds.value = set
}

function addVendor() {
  if (form.vendors.length >= 5) {
    ElMessage.warning('最多配置5个AI大模型')
    return
  }
  const id = genId()
  form.vendors.push({
    id,
    name: '',
    apiUrl: '',
    apiKey: '',
    model: '',
    temperature: 0.7,
    maxTokens: 2048,
    remainingTokens: null,
    remainingCost: null,
    enabled: form.vendors.length === 0
  })
  collapsedVendorIds.value.add(id)
}

function removeVendor(index: number) {
  const vendor = form.vendors[index]
  form.vendors.splice(index, 1)
  if (vendor.enabled && form.vendors.length > 0) {
    form.vendors[0].enabled = true
  }
}

async function testVendor(vendor: AiVendorItem) {
  if (!vendor.apiUrl) {
    ElMessage.warning('请填写 API 地址')
    return
  }
  if (!vendor.model) {
    ElMessage.warning('请填写模型名称')
    return
  }
  // 输入框为空且未配置密钥时才阻止
  if (!vendor.apiKey && !hasSecretConfigured(vendor.id)) {
    ElMessage.warning('请填写 API Key')
    return
  }
  const target = form.vendors.find(v => v.id === vendor.id)
  if (target) {
    target.testing = true
    target.testStatus = ''
  }
  try {
    const success = await testAiVendor({
      vendorId: vendor.id,
      apiUrl: vendor.apiUrl,
      apiKey: vendor.apiKey,
      model: vendor.model
    })
    if (target) {
      target.testStatus = success ? 'success' : 'fail'
    }
    ElMessage[success ? 'success' : 'error'](success ? '连接成功' : '连接失败，请检查配置')
  } catch (e: any) {
    if (target) {
      target.testStatus = 'fail'
    }
    ElMessage.error('测试异常: ' + (e.message || '未知错误'))
  } finally {
    if (target) {
      target.testing = false
    }
  }
}

// 监听 API Key 变化，通知父组件密钥是否已修改
watch(() => form.vendors.map(v => v.apiKey), (newKeys, oldKeys) => {
  if (syncingFromProps) return
  if (!oldKeys || oldKeys.length === 0) return
  const dirty = newKeys.some((k, i) => k !== oldKeys[i] && (k || oldKeys[i]))
  emit('secret-dirty', dirty)
})

watch(form, (val) => {
  emit('update:modelValue', { ...val })
}, { deep: true })
</script>

<style scoped lang="scss">
.ai-vendor-strategy-form {
  .form-hint {
    margin-left: 12px;
    font-size: 13px;
    color: var(--text-secondary);
  }

  .vendor-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
    width: 100%;
  }

  .vendor-card {
    border: 1px solid var(--border-color);
    border-radius: var(--radius-card);
    background: var(--bg-primary);
    overflow: hidden;
    transition: var(--transition-base);

    &.collapsed {
      .vendor-header {
        border-bottom: none;
        margin-bottom: 0;
        padding-bottom: 12px;
      }
    }
  }

  .vendor-header {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 16px;
    border-bottom: 1px solid var(--border-color);
    cursor: pointer;
    transition: background 0.2s;

    &:hover {
      background: var(--bg-hover);
    }

    .collapse-icon {
      color: var(--text-secondary);
      flex-shrink: 0;
    }

    .vendor-name {
      flex: 1;
      font-size: 14px;
      font-weight: 600;
      color: var(--text-primary);
      min-width: 0;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .conn-status {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 12px;
      color: var(--text-secondary);
      flex-shrink: 0;

      .conn-dot {
        width: 8px;
        height: 8px;
        border-radius: 50%;
        background: var(--text-muted);
      }

      &.success {
        color: var(--color-success);

        .conn-dot {
          background: var(--color-success);
        }
      }

      &.fail {
        color: var(--text-secondary);

        .conn-dot {
          background: var(--text-muted);
        }
      }
    }

    .header-meta {
      display: flex;
      align-items: center;
      gap: 8px;
      flex-shrink: 0;

      .meta-item {
        font-size: 12px;
        color: var(--text-secondary);
        background: var(--bg-secondary);
        padding: 2px 8px;
        border-radius: 4px;
      }
    }

    .header-actions {
      display: flex;
      align-items: center;
      gap: 10px;
      flex-shrink: 0;
    }
  }

  .vendor-body {
    padding: 16px;

    :deep(.el-form-item) {
      margin-bottom: 14px;
    }
  }

  .add-vendor-btn {
    width: 100%;
    height: 44px;
    border-style: dashed;
    color: var(--text-secondary);

    &:hover {
      color: var(--color-primary);
      border-color: var(--color-primary);
    }
  }

  .feature-desc {
    font-size: 13px;
    color: var(--text-regular);
    line-height: 1.8;

    p {
      margin: 0 0 6px;
    }

    ul {
      margin: 0;
      padding-left: 18px;

      li {
        margin-bottom: 4px;
      }
    }
  }
}
</style>
