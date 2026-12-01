<template>
  <div class="asr-config-form">
    <el-form label-width="140px">
      <el-form-item label="启用ASR配置">
        <el-switch
          v-model="form.enabled"
          inline-prompt
          active-text="开启"
          inactive-text="关闭"
          style="--el-switch-on-color: var(--color-success)"
        />
        <span class="form-hint">开启后优先使用配置的第三方ASR接口进行语音识别</span>
      </el-form-item>

      <template v-if="form.enabled">
        <el-form-item label="ASR厂商配置">
          <div class="provider-list">
            <div
              v-for="(provider, index) in form.providers"
              :key="provider.id"
              class="provider-card"
              :class="{ collapsed: collapsedIds.has(provider.id) }"
            >
              <!-- 折叠态头部 -->
              <div class="provider-header" @click="toggleCollapse(provider)">
                <el-icon class="collapse-icon" size="16">
                  <ArrowRight v-if="collapsedIds.has(provider.id)" />
                  <ArrowDown v-else />
                </el-icon>
                <span class="provider-name">{{ providerTypeLabel(provider.provider) || `ASR厂商 ${index + 1}` }}</span>
                <span class="conn-status" :class="getTestState(provider.id).testStatus">
                  <span class="conn-dot" />
                  {{ getTestState(provider.id).testStatus === 'success' ? '已连接' : '未连接' }}
                </span>
                <el-radio
                  v-model="activeProviderId"
                  :label="provider.id"
                  @click.stop
                  @change="handleActiveChange(provider.id)"
                >
                  启用
                </el-radio>
                <div class="header-actions" @click.stop>
                  <el-button size="small" @click="testProvider(provider)" :loading="getTestState(provider.id).testing">
                    <el-icon><Connection /></el-icon>
                    测试
                  </el-button>
                  <el-button
                    size="small"
                    type="danger"
                    plain
                    :icon="Delete"
                    @click="removeProvider(index)"
                  >
                    删除
                  </el-button>
                </div>
              </div>

              <!-- 展开态内容 -->
              <div v-show="!collapsedIds.has(provider.id)" class="provider-body">
                <el-form-item label="ASR厂商" :label-width="'110px'">
                  <el-select v-model="provider.provider" style="width: 100%" @change="(val: string) => onProviderChange(provider, val)">
                    <el-option label="讯飞语音识别" value="iflytek" />
                    <el-option label="阿里云语音识别" value="aliyun" />
                    <el-option label="腾讯云语音识别" value="tencent" />
                    <el-option label="百度语音识别" value="baidu" />
                    <el-option label="自定义接口" value="custom" />
                  </el-select>
                </el-form-item>
                <el-form-item v-if="provider.provider === 'custom'" label="API地址" :label-width="'110px'">
                  <el-input
                    v-model="provider.apiUrl"
                    placeholder="请输入自定义接口地址"
                  />
                </el-form-item>
                <el-form-item v-else label="API地址" :label-width="'110px'">
                  <el-input
                    v-model="provider.apiUrl"
                    disabled
                    placeholder="该厂商API地址已内置"
                  />
                </el-form-item>
                <el-form-item label="App ID" :label-width="'110px'">
                  <el-input
                    v-model="provider.appId"
                    :name="'asr-appid-' + provider.id"
                    autocomplete="off"
                    :placeholder="isSecretConfigured(provider.provider, 'appId') ? '已配置（输入新值可替换）' : '部分厂商需要，如讯飞的 AppID'"
                  />
                </el-form-item>
                <el-form-item label="API Key" :label-width="'110px'">
                  <el-input
                    v-model="provider.apiKey"
                    :name="'asr-apikey-' + provider.id"
                    type="password"
                    show-password
                    autocomplete="new-password"
                    :placeholder="isSecretConfigured(provider.provider, 'apiKey') ? '已配置（输入新值可替换）' : '请输入API密钥'"
                  />
                </el-form-item>
                <el-form-item label="API Secret" :label-width="'110px'">
                  <el-input
                    v-model="provider.apiSecret"
                    :name="'asr-apisecret-' + provider.id"
                    type="password"
                    show-password
                    autocomplete="new-password"
                    :placeholder="isSecretConfigured(provider.provider, 'apiSecret') ? '已配置（输入新值可替换）' : '部分厂商需要，如讯飞的 API Secret'"
                  />
                </el-form-item>
                <el-form-item label="语言/方言" :label-width="'110px'">
                  <el-select v-model="provider.language" style="width: 100%">
                    <el-option label="普通话 (zh-CN)" value="zh-CN" />
                    <el-option label="台湾国语 (zh-TW)" value="zh-TW" />
                    <el-option label="粤语 (yue-Hant-HK)" value="yue-Hant-HK" />
                    <el-option label="四川话 (zh-CN-sichuan)" value="zh-CN-sichuan" />
                    <el-option label="英语 (en-US)" value="en-US" />
                  </el-select>
                </el-form-item>
              </div>
            </div>

            <el-button
              v-if="form.providers.length < 5"
              class="add-provider-btn"
              @click="addProvider"
            >
              <el-icon><Plus /></el-icon>
              添加ASR厂商
            </el-button>
          </div>
        </el-form-item>
      </template>

      <el-form-item label="功能说明">
        <div class="feature-desc">
          <p>ASR 配置用于接入第三方语音识别服务，替代浏览器原生的 Web Speech API：</p>
          <ul>
            <li>支持配置多个 ASR 厂商（讯飞、阿里云、腾讯云、百度等）</li>
            <li>一次只能启用一个厂商，可随时切换</li>
            <li>标题栏显示连接状态（已连接/未连接），测试通过后才可使用</li>
            <li>若 ASR 配置关闭或测试未通过，自动回退到浏览器原生语音识别</li>
            <li>支持多种语言/方言识别（普通话、粤语、四川话等）</li>
            <li>API Key 等敏感信息仅保存在服务端，前端通过后端代理转发请求</li>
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
import { testAsrProvider } from '@/api/asr'
import { getSecretStatus } from '@/api/secret'
import type { AsrConfigStrategy, AsrProviderItem } from '@/api/asr'

const props = defineProps<{
  modelValue: AsrConfigStrategy
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', val: AsrConfigStrategy): void
  (e: 'secret-dirty', isDirty: boolean): void
}>()

function genId() {
  return 'asr_' + Date.now() + '_' + Math.random().toString(36).slice(2, 8)
}

const form = reactive<AsrConfigStrategy>({
  enabled: props.modelValue.enabled ?? false,
  providers: (props.modelValue.providers ?? []).map((p: any) => ({
    id: p.id,
    provider: p.provider,
    apiUrl: p.apiUrl,
    language: p.language ?? 'zh-CN',
    enabled: p.enabled ?? false,
    apiKey: '',
    apiSecret: '',
    appId: '',
    testStatus: p.testStatus || ''
  }))
})

// 测试状态：testStatus 随配置持久化，testing 为临时状态
function getTestState(providerId: string) {
  const provider = form.providers.find(p => p.id === providerId)
  if (!provider) return { testing: false, testStatus: '' as '' | 'success' | 'fail' }
  return {
    testing: provider.testing || false,
    testStatus: provider.testStatus || ''
  }
}

// 密钥存在状态（按 provider 类型查询，因密钥表 refId 为 provider 类型）
const secretStatusMap = ref<Map<string, Record<string, boolean>>>(new Map())

async function loadSecretStatus(providerType: string) {
  try {
    const status = await getSecretStatus('asr_provider', providerType)
    secretStatusMap.value.set(providerType, status)
  } catch (e) {
    secretStatusMap.value.set(providerType, {})
  }
}

function isSecretConfigured(providerType: string, secretType: string): boolean {
  return secretStatusMap.value.get(providerType)?.[secretType] || false
}

const collapsedIds = ref<Set<string>>(new Set())

let syncingFromProps = false

watch(() => props.modelValue.enabled, (val) => {
  form.enabled = val ?? false
}, { immediate: true })

watch(() => props.modelValue.providers, (providers) => {
  const arr = providers ?? []
  // 如果 props 中的数组和当前 form.providers 是同一引用（由子组件自身 emit 导致），避免覆盖用户输入
  if (form.providers === arr) return
  syncingFromProps = true
  form.providers = arr.map((p: any) => ({
    id: p.id,
    provider: p.provider,
    apiUrl: p.apiUrl,
    language: p.language ?? 'zh-CN',
    enabled: p.enabled ?? false,
    apiKey: '',
    apiSecret: '',
    appId: '',
    testStatus: p.testStatus || ''
  }))
  collapsedIds.value = new Set(arr.map(p => p.id))
  // 去重后加载各 provider 类型的密钥状态
  const uniqueTypes = new Set(arr.map(p => p.provider))
  uniqueTypes.forEach(type => loadSecretStatus(type))
  nextTick(() => { syncingFromProps = false })
}, { immediate: true })

const activeProviderId = computed({
  get: () => {
    const active = form.providers.find(p => p.enabled)
    return active ? active.id : ''
  },
  set: (val: string) => {
    form.providers.forEach(p => {
      p.enabled = p.id === val
    })
  }
})

function handleActiveChange(id: string) {
  form.providers.forEach(p => {
    p.enabled = p.id === id
  })
}

function toggleCollapse(provider: AsrProviderItem) {
  const set = new Set(collapsedIds.value)
  if (set.has(provider.id)) {
    set.delete(provider.id)
  } else {
    set.add(provider.id)
  }
  collapsedIds.value = set
}

function providerTypeLabel(type: string): string {
  const map: Record<string, string> = {
    iflytek: '讯飞语音识别',
    aliyun: '阿里云语音识别',
    tencent: '腾讯云语音识别',
    baidu: '百度语音识别',
    custom: '自定义接口'
  }
  return map[type] || type
}

function getDefaultApiUrl(providerType: string): string {
  const defaults: Record<string, string> = {
    iflytek: 'wss://iat-api.xfyun.cn/v2/iat'
  }
  return defaults[providerType] || ''
}

function onProviderChange(provider: AsrProviderItem, val: string) {
  provider.apiUrl = getDefaultApiUrl(val)
}

function addProvider() {
  if (form.providers.length >= 5) {
    ElMessage.warning('最多配置5个ASR厂商')
    return
  }
  const id = genId()
  const providerType = 'iflytek'
  form.providers.push({
    id,
    provider: providerType,
    apiUrl: getDefaultApiUrl(providerType),
    apiKey: '',
    apiSecret: '',
    appId: '',
    language: 'zh-CN',
    enabled: form.providers.length === 0
  })
  collapsedIds.value.add(id)
}

function removeProvider(index: number) {
  const provider = form.providers[index]
  form.providers.splice(index, 1)
  if (provider.enabled && form.providers.length > 0) {
    form.providers[0].enabled = true
  }
}

async function testProvider(provider: AsrProviderItem) {
  // 若输入框值看起来像脱敏掩码，视为空，让后端从 secretStorage 读取真实密钥
  const rawApiKey = provider.apiKey && provider.apiKey.includes('****') ? '' : provider.apiKey
  const rawApiSecret = provider.apiSecret && provider.apiSecret.includes('****') ? '' : provider.apiSecret
  const rawAppId = provider.appId && provider.appId.includes('****') ? '' : provider.appId

  const hasApiKey = !!rawApiKey || isSecretConfigured(provider.provider, 'apiKey')
  const hasApiSecret = !!rawApiSecret || isSecretConfigured(provider.provider, 'apiSecret')
  const hasAppId = !!rawAppId || isSecretConfigured(provider.provider, 'appId')

  if (provider.provider === 'iflytek') {
    if (!hasAppId && !hasApiKey) {
      ElMessage.warning('讯飞语音识别需要填写 App ID 或 API Key')
      return
    }
    if (!hasApiKey) {
      ElMessage.warning('讯飞语音识别需要填写 API Key')
      return
    }
    if (!hasApiSecret) {
      ElMessage.warning('讯飞语音识别需要填写 API Secret')
      return
    }
  } else if (provider.provider === 'custom') {
    if (!provider.apiUrl) {
      ElMessage.warning('自定义接口需要填写 API 地址')
      return
    }
    if (!hasApiKey) {
      ElMessage.warning('请填写 API Key')
      return
    }
  } else {
    if (!hasApiKey) {
      ElMessage.warning('请填写 API Key')
      return
    }
  }
  const target = form.providers.find(p => p.id === provider.id)
  if (target) {
    target.testing = true
    target.testStatus = ''
  }
  try {
    const success = await testAsrProvider({
      provider: provider.provider,
      apiUrl: provider.apiUrl,
      apiKey: rawApiKey,
      apiSecret: rawApiSecret,
      appId: rawAppId,
      language: provider.language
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

// 监听密钥变化，通知父组件密钥是否已修改
watch(() => form.providers, (newList, oldList) => {
  if (syncingFromProps) return
  if (!oldList || oldList.length === 0) return

  let dirty = false
  // 遍历当前所有厂商
  for (const newItem of newList) {
    const oldItem = oldList.find(o => o.id === newItem.id)
    // 全新新增厂商，直接标记脏
    if (!oldItem) {
      dirty = true
      break
    }
    // 对比密钥字段
    if (
        newItem.apiKey !== oldItem.apiKey ||
        newItem.apiSecret !== oldItem.apiSecret ||
        newItem.appId !== oldItem.appId
    ) {
      dirty = true
      break
    }
  }
  // 旧数组存在新数组没有的项（删除厂商）也标记脏
  if (oldList.some(o => !newList.find(n => n.id === o.id))) {
    dirty = true
  }
  emit('secret-dirty', dirty)
}, { deep: true })

watch(form, (val) => {
  emit('update:modelValue', { ...val })
}, { deep: true })
</script>

<style scoped lang="scss">
.asr-config-form {
  .form-hint {
    margin-left: 12px;
    font-size: 13px;
    color: var(--text-secondary);
  }

  .provider-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
    width: 100%;
  }

  .provider-card {
    border: 1px solid var(--border-color);
    border-radius: var(--radius-card);
    background: var(--bg-primary);
    overflow: hidden;
    transition: var(--transition-base);

    &.collapsed {
      .provider-header {
        border-bottom: none;
        margin-bottom: 0;
        padding-bottom: 12px;
      }
    }
  }

  .provider-header {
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

    .provider-name {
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

    .header-actions {
      display: flex;
      align-items: center;
      gap: 10px;
      flex-shrink: 0;
    }
  }

  .provider-body {
    padding: 16px;

    :deep(.el-form-item) {
      margin-bottom: 14px;
    }
  }

  .add-provider-btn {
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
