<template>
  <div
    ref="dialogRef"
    class="chat-dialog glass-card"
  >
    <div class="chat-header">
      <div class="chat-title">
        <el-icon size="20" color="var(--color-primary)"><ChatDotRound /></el-icon>
        <span>智能助手</span>
        <el-tag size="small" type="success" effect="light">在线</el-tag>
      </div>
      <div class="chat-actions">
        <el-tooltip content="清空对话" placement="top">
          <el-button link :icon="Delete" @click="handleClear" />
        </el-tooltip>
      </div>
    </div>

    <div ref="messagesRef" class="chat-messages">
      <div
        v-for="msg in chatStore.messages"
        :key="msg.id"
        class="message-row"
        :class="msg.role === 'USER' ? 'user' : 'system'"
      >
        <div class="message-avatar">
          <el-avatar
            :size="36"
            :src="msg.role === 'USER' ? userAvatar : systemAvatar"
            :icon="msg.role === 'USER' ? UserFilled : Service"
            @error="handleAvatarError"
          />
          <span class="avatar-name">{{ msg.role === 'USER' ? userName : 'MOSS' }}</span>
        </div>
        <div class="message-bubble">
          <div class="message-content" v-html="formatContent(msg.content)" />
          <div v-if="msg.functionType && msg.functionType !== 'UNKNOWN' && msg.functionType !== 'GREETING' && msg.functionType !== 'HELP'" class="message-tag">
            <el-tag size="small" type="info" effect="plain">{{ functionLabel(msg.functionType) }}</el-tag>
          </div>
        </div>
      </div>

      <div v-if="assistant.isProcessing.value" class="message-row system">
        <div class="message-avatar">
          <el-avatar :size="36" :src="systemAvatar" :icon="Service" />
          <span class="avatar-name">助手</span>
        </div>
        <div class="message-bubble">
          <div class="typing-indicator">
            <span /><span /><span />
          </div>
        </div>
      </div>

      <div v-if="isVendorThinking" class="message-row system">
        <div class="message-avatar">
          <el-avatar :size="36" :src="systemAvatar" :icon="Service" />
          <span class="avatar-name">MOSS</span>
        </div>
        <div class="message-bubble">
          <div class="deep-thinking">
            <el-icon class="thinking-icon"><Loading /></el-icon>
            <span>深度思考中 {{ thinkingElapsed }}s</span>
          </div>
        </div>
      </div>
    </div>

    <div class="chat-input-area">
      <div class="quick-suggestions" v-if="suggestions.length > 0">
        <el-button
          v-for="s in suggestions"
          :key="s"
          size="small"
          round
          @click="sendMessage(s)"
        >
          {{ s }}
        </el-button>
      </div>
      <div v-if="isRecording" class="voice-indicator">
        <el-icon size="22" color="var(--color-primary)"><Microphone /></el-icon>
        <span>正在聆听...</span>
        <div class="voice-wave">
          <span /><span /><span /><span /><span />
        </div>
      </div>
      <div class="input-row">
        <el-input
          v-model="inputText"
          placeholder="输入您的问题，例如：今天新增了多少会员？"
          :maxlength="200"
          show-word-limit
          @keydown.enter.prevent="handleSend"
        >
          <template #prefix>
            <el-button
              v-if="voiceInputEnabled"
              link
              :class="{ 'mic-active': isRecording }"
              @click="toggleRecording"
            >
              <el-icon size="18"><Microphone /></el-icon>
            </el-button>
          </template>
          <template #suffix>
            <el-button
              type="primary"
              :icon="Promotion"
              :disabled="!inputText.trim() || assistant.isProcessing.value"
              @click="handleSend"
            />
          </template>
        </el-input>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, nextTick, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ChatDotRound, Delete, Promotion, UserFilled, Service, Microphone, Loading } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useChatStore } from '@/store/modules/chat'
import { useUserStore } from '@/store/modules/user'
import { useThemeStore } from '@/store/modules/theme'
import { useChatAssistant } from '@/composables/useChatAssistant'
import { getMemberPage, getMemberList, getMemberDetail, addMember, updateMember, deleteMember, rechargeMember, consumeMember } from '@/api/member'
import type { Member, MemberSaveParams, MemberUpdateParams, RechargeParams, ConsumeParams } from '@/api/member'
import { getStrategyByKey } from '@/api/strategy'
import { chatWithVendor } from '@/api/aiVendor'
import { recognizeAudio } from '@/api/asr'
import type { AiVendorStrategy, AiVendorItem } from '@/components/strategy/AiVendorStrategyForm.vue'
import type { AsrConfigStrategy, AsrProviderItem } from '@/api/asr'

const router = useRouter()
const chatStore = useChatStore()
const userStore = useUserStore()
const themeStore = useThemeStore()
const assistant = useChatAssistant()

const inputText = ref('')
const messagesRef = ref<HTMLDivElement>()
const dialogRef = ref<HTMLDivElement>()
const suggestions = ref<string[]>(['今天新增了多少会员', '会员总数多少', '切换主题', '现在几点', '查看帮助'])
const isRecording = ref(false)
const voiceInputEnabled = ref(false)

// ASR 配置与录音状态
const asrConfig = ref<AsrConfigStrategy | null>(null)
const recordStartTime = ref<number>(0)
const voiceDurationSeconds = ref<number>(0)

// Web Audio API PCM 录制状态
let audioContext: AudioContext | null = null
let mediaStream: MediaStream | null = null
let scriptProcessor: ScriptProcessorNode | null = null
let pcmChunks: Int16Array[] = []

// AI厂商配置
const vendorConfig = ref<AiVendorStrategy | null>(null)

// 大模型深度思考状态
const isVendorThinking = ref(false)
const thinkingStartTime = ref(0)
const thinkingElapsed = ref(0)
let thinkingTimer: ReturnType<typeof setInterval> | null = null

function startThinking() {
  isVendorThinking.value = true
  thinkingStartTime.value = Date.now()
  thinkingElapsed.value = 0
  scrollToBottom()
  thinkingTimer = setInterval(() => {
    thinkingElapsed.value = Math.floor((Date.now() - thinkingStartTime.value) / 1000)
  }, 1000)
}

function stopThinking() {
  isVendorThinking.value = false
  if (thinkingTimer) {
    clearInterval(thinkingTimer)
    thinkingTimer = null
  }
}

async function loadVendorConfig() {
  try {
    const res = await getStrategyByKey('ai_vendor_strategy')
    if (res?.configValue) {
      vendorConfig.value = JSON.parse(res.configValue)
    }
  } catch {
    vendorConfig.value = null
  }
}

async function loadChatConfig() {
  try {
    const res = await getStrategyByKey('ai_chat_strategy')
    if (res?.configValue) {
      const cfg = JSON.parse(res.configValue)
      voiceInputEnabled.value = cfg.voiceInput === true
    }
  } catch {
    voiceInputEnabled.value = false
  }
}

async function loadAsrConfig() {
  try {
    const res = await getStrategyByKey('asr_config')
    if (res?.configValue) {
      asrConfig.value = JSON.parse(res.configValue)
    }
  } catch {
    asrConfig.value = null
  }
}

/**
 * 获取当前可用的 ASR 厂商
 */
function getActiveAsrProvider(): AsrProviderItem | null {
  if (!asrConfig.value?.enabled) return null
  return asrConfig.value.providers.find(p => p.enabled) || null
}

/**
 * 判断是否使用第三方 ASR（配置开启且测试通过）
 */
function useAsrProvider(): boolean {
  return getActiveAsrProvider() !== null
}

// Web Speech API 语音识别（原生回退方案）
const SpeechRecognitionCls = (window as any).SpeechRecognition || (window as any).webkitSpeechRecognition
const recognition = SpeechRecognitionCls ? new SpeechRecognitionCls() : null
if (recognition) {
  recognition.lang = 'zh-CN'
  recognition.continuous = true
  recognition.interimResults = false

  recognition.onresult = (event: any) => {
    const results = event.results
    if (!results || results.length === 0) return
    const transcript = results[results.length - 1]?.[0]?.transcript
    if (transcript) {
      inputText.value += transcript
    }
  }

  recognition.onerror = (event: any) => {
    console.warn('语音识别错误:', event.error)
    isRecording.value = false
  }

  recognition.onend = () => {
    if (isRecording.value) {
      isRecording.value = false
      // 计算语音时长（分钟）并自动发送
      voiceDurationSeconds.value = (Date.now() - recordStartTime.value) / 1000
      if (inputText.value.trim()) {
        handleSend()
      }
    }
  }
}

/**
 * Float32Array 转为 Int16Array（PCM 16bit）
 */
function float32ToInt16(float32Array: Float32Array): Int16Array {
  const int16Array = new Int16Array(float32Array.length)
  for (let i = 0; i < float32Array.length; i++) {
    let s = Math.max(-1, Math.min(1, float32Array[i]))
    int16Array[i] = s < 0 ? s * 0x8000 : s * 0x7FFF
  }
  return int16Array
}

/**
 * Uint8Array 转为 Base64 字符串
 */
function uint8ArrayToBase64(buffer: Uint8Array): string {
  let binary = ''
  const len = buffer.byteLength
  for (let i = 0; i < len; i++) {
    binary += String.fromCharCode(buffer[i])
  }
  return btoa(binary)
}

/**
 * 使用 Web Audio API 录制 PCM 音频（16kHz 16bit 单声道，用于讯飞 ASR）
 */
async function startPcmRecording() {
  try {
    const stream = await navigator.mediaDevices.getUserMedia({ audio: true })
    mediaStream = stream

    audioContext = new AudioContext({ sampleRate: 16000 })
    const source = audioContext.createMediaStreamSource(stream)
    scriptProcessor = audioContext.createScriptProcessor(4096, 1, 1)

    pcmChunks = []
    recordStartTime.value = Date.now()
    voiceDurationSeconds.value = 0

    scriptProcessor.onaudioprocess = (event) => {
      const inputData = event.inputBuffer.getChannelData(0)
      const int16Data = float32ToInt16(inputData)
      pcmChunks.push(int16Data)
    }

    source.connect(scriptProcessor)
    scriptProcessor.connect(audioContext.destination)
    isRecording.value = true
  } catch (err) {
    console.warn('麦克风启动失败', err)
    ElMessage.warning('无法访问麦克风，请检查权限设置')
    isRecording.value = false
  }
}

function stopPcmRecording() {
  if (scriptProcessor) {
    scriptProcessor.disconnect()
    scriptProcessor = null
  }
  if (audioContext) {
    audioContext.close()
    audioContext = null
  }
  if (mediaStream) {
    mediaStream.getTracks().forEach(track => track.stop())
    mediaStream = null
  }
  isRecording.value = false
  voiceDurationSeconds.value = (Date.now() - recordStartTime.value) / 1000

  // 合并 PCM 片段并发送识别
  if (pcmChunks.length > 0) {
    const totalLength = pcmChunks.reduce((sum, arr) => sum + arr.length, 0)
    const merged = new Int16Array(totalLength)
    let offset = 0
    for (const chunk of pcmChunks) {
      merged.set(chunk, offset)
      offset += chunk.length
    }
    pcmChunks = []

    const uint8Array = new Uint8Array(merged.buffer)
    const base64 = uint8ArrayToBase64(uint8Array)
    sendAsrRecognize(base64)
  }
}

/**
 * 将录制的 PCM 音频发送到后端 ASR 接口识别
 */
async function sendAsrRecognize(audioBase64: string) {
  const provider = getActiveAsrProvider()
  if (!provider || !audioBase64) return

  try {
    const res = await recognizeAudio({
      provider: provider.provider,
      audioBase64,
      audioFormat: 'raw',
      sampleRate: 16000,
      language: provider.language
    })
    if (res.success) {
      inputText.value = res.text
      handleSend()
    } else {
      if (res.fallbackRecommended) {
        // 临时禁用当前厂商，后续录音自动回退到 Web Speech API
        const current = getActiveAsrProvider()
        if (current) {
          current.testStatus = 'fail'
        }
        ElMessage.warning((res.errorMessage || 'ASR服务异常') + '，已自动切换到浏览器原生语音识别')
      } else {
        ElMessage.warning(res.errorMessage || '语音识别失败')
      }
    }
  } catch (err) {
    console.warn('ASR 识别发送失败', err)
    ElMessage.warning('语音识别处理失败')
  }
}

/**
 * 启动录音（自动判断使用 ASR 或 Web Speech API）
 */
function startRecording() {
  if (isRecording.value) return

  if (useAsrProvider()) {
    // 使用第三方 ASR，通过 Web Audio API 录制 PCM
    startPcmRecording()
  } else {
    // 使用浏览器原生 Web Speech API
    if (!recognition) {
      ElMessage.warning('当前浏览器不支持语音识别')
      return
    }
    isRecording.value = true
    recordStartTime.value = Date.now()
    voiceDurationSeconds.value = 0
    try {
      recognition.start()
    } catch (err) {
      console.warn('语音识别启动失败', err)
      isRecording.value = false
    }
  }
}

function stopRecording() {
  if (useAsrProvider()) {
    stopPcmRecording()
  } else {
    if (!recognition || !isRecording.value) return
    try {
      recognition.stop()
    } catch {
      isRecording.value = false
    }
  }
}

function toggleRecording() {
  if (isRecording.value) {
    stopRecording()
  } else {
    startRecording()
  }
}

const systemAvatar = '/Yo.png'
const userAvatar = computed(() => userStore.userInfo?.avatar || '')
const userName = computed(() => userStore.userInfo?.nickname || '用户')

// 首次进入工作台时发送问候语
const hasWelcomed = ref(false)

function getActiveVendor(): AiVendorItem | null {
  if (!vendorConfig.value?.enabled) return null
  return vendorConfig.value.vendors.find(v => v.enabled) || null
}

async function callVendorApi(text: string): Promise<string> {
  const activeVendor = getActiveVendor()
  if (!activeVendor) {
    return '未找到启用的AI大模型'
  }
  startThinking()
  try {
    const messages = chatStore.messages
      .filter(m => m.role === 'USER' || m.role === 'SYSTEM')
      .slice(-10)
      .map(m => ({ role: m.role.toLowerCase() as 'user' | 'assistant' | 'system', content: m.content }))
    messages.push({ role: 'user', content: text })
    const res = await chatWithVendor({
      vendorId: activeVendor.id,
      apiUrl: activeVendor.apiUrl,
      model: activeVendor.model,
      messages,
      temperature: activeVendor.temperature,
      maxTokens: activeVendor.maxTokens
    })
    return res?.content || '厂商未返回有效内容'
  } catch (err: any) {
    console.error('大模型调用失败:', err)
    return `大模型服务暂时不可用，请稍后重试。${err?.message || ''}`
  } finally {
    stopThinking()
  }
}

onMounted(() => {
  if (!hasWelcomed.value && chatStore.messages.length === 0) {
    const welcome = assistant.getWelcomeMessage()
    chatStore.addMessage({
      role: 'SYSTEM',
      content: welcome,
      functionType: 'GREETING'
    })
    hasWelcomed.value = true
  }
  // 组件重新挂载后滚动到最新消息，避免切换菜单回来后跳转到第一条
  scrollToBottom()
  loadVendorConfig()
  loadChatConfig()
  loadAsrConfig()
})

function handleAvatarError() {
  // 头像加载失败时不做额外处理，el-avatar 会自动显示 icon
}

function formatContent(text: string): string {
  // 将换行符转为 <br>，支持简单的 Markdown 粗体
  return text
    .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
    .replace(/\n/g, '<br>')
}

function functionLabel(type: string): string {
  const labels: Record<string, string> = {
    QUERY_TODAY_MEMBER: '今日会员',
    QUERY_MEMBER_COUNT: '会员统计',
    QUERY_MEMBER_LIST: '会员列表',
    QUERY_TOP_MEMBER: '会员排行',
    QUERY_MEMBER_BY_KEYWORD: '搜索会员',
    QUERY_TODAY_ORDER: '今日订单',
    QUERY_ORDER_COUNT: '订单统计',
    QUERY_ORDER_LIST: '订单列表',
    QUERY_ROOM_USAGE: '房间状态',
    QUERY_ROOM_COUNT: '房间统计',
    QUERY_ROOM_FREE: '空闲房间',
    QUERY_ROOM_OCCUPIED: '占用房间',
    QUERY_TODAY_REVENUE: '今日营收',
    QUERY_MONTH_REVENUE: '本月营收',
    QUERY_TIME: '系统时间',
    QUERY_DATE: '系统日期',
    QUERY_WEEKDAY: '星期查询',
    QUERY_USER_INFO: '用户信息',
    QUERY_SYSTEM_INFO: '系统信息',
    CALCULATE: '计算工具',
    CHANGE_THEME: '切换主题',
    NAVIGATE_MEMBER: '页面导航',
    NAVIGATE_ORDER: '页面导航',
    NAVIGATE_ROOM: '页面导航',
    NAVIGATE_STRATEGY: '页面导航',
    NAVIGATE_DASHBOARD: '页面导航',
    NAVIGATE_PROFILE: '页面导航',
    NAVIGATE_WORKBENCH: '页面导航',
    NAVIGATE_SETTINGS: '页面导航',
    MEMBER_RECHARGE: '会员充值',
    MEMBER_CONSUME: '会员消费',
    MEMBER_CREATE: '新增会员',
    MEMBER_UPDATE: '修改会员',
    MEMBER_DELETE: '删除会员',
    QUERY_MEMBER_BALANCE: '查询余额',
    QUERY_MEMBER_DETAIL: '查询详情',
    GREETING: '问候',
    HELP: '帮助',
    THANKS: '闲聊',
    GOODBYE: '闲聊',
    PRAISE: '闲聊',
    COMPLAINT: '闲聊',
    JOKE: '闲聊',
    MOOD: '闲聊'
  }
  return labels[type] || type
}

async function findMemberByKeyword(keyword: string): Promise<Member | null> {
  try {
    const list = await getMemberList()
    return list.find(m => m.name === keyword || m.phone === keyword || m.memberNo === keyword) || null
  } catch {
    return null
  }
}

async function handleSend() {
  const text = inputText.value.trim()
  if (!text || assistant.isProcessing.value) return

  // 构建用户消息，如存在语音时长则附加到 extraData
  const extraData: Record<string, any> = {}
  if (voiceDurationSeconds.value > 0) {
    const durationMinutes = Math.round((voiceDurationSeconds.value / 60) * 100) / 100
    extraData.voiceDurationSeconds = voiceDurationSeconds.value
    extraData.voiceDurationMinutes = durationMinutes
    // 重置时长，避免重复计入
    voiceDurationSeconds.value = 0
  }

  chatStore.addMessage({
    role: 'USER',
    content: text,
    extraData: Object.keys(extraData).length > 0 ? JSON.stringify(extraData) : undefined
  })
  inputText.value = ''
  suggestions.value = []
  scrollToBottom()

  const activeVendor = getActiveVendor()

  // 未开启大模型，直接走本地
  if (!activeVendor) {
    const reply = await assistant.processMessage(text)
    chatStore.addMessage({
      role: 'SYSTEM',
      content: reply.content,
      functionType: reply.functionType,
      extraData: reply.extraData ? JSON.stringify(reply.extraData) : undefined
    })
    if (reply.suggestions) {
      suggestions.value = reply.suggestions
    }
    await executeFunction(reply)
    scrollToBottom()
    return
  }

  // 混用模式：本地能处理直接返回，处理不了再回退到大模型
  // 大模型作为本地能力的补充，本地已识别并执行的动作不再重复调用大模型
  if (vendorConfig.value?.mixedMode) {
    const localReply = await assistant.processMessage(text)
    if (localReply.functionType !== 'UNKNOWN') {
      chatStore.addMessage({
        role: 'SYSTEM',
        content: localReply.content,
        functionType: localReply.functionType,
        extraData: localReply.extraData ? JSON.stringify(localReply.extraData) : undefined
      })
      await executeFunction(localReply)
      if (localReply.suggestions) {
        suggestions.value = localReply.suggestions
      }
      scrollToBottom()
      return
    }
    // 本地无法识别，回退到大模型
    const vendorReply = await callVendorApi(text)
    chatStore.addMessage({
      role: 'SYSTEM',
      content: vendorReply,
      functionType: 'VENDOR_REPLY'
    })
    scrollToBottom()
    return
  }

  // 本地优先：本地能处理直接返回，处理不了再回退到大模型
  if (vendorConfig.value?.priority === 'local') {
    const localReply = await assistant.processMessage(text)
    if (localReply.functionType !== 'UNKNOWN') {
      // 本地能处理，直接返回本地结果
      chatStore.addMessage({
        role: 'SYSTEM',
        content: localReply.content,
        functionType: localReply.functionType,
        extraData: localReply.extraData ? JSON.stringify(localReply.extraData) : undefined
      })
      if (localReply.suggestions) {
        suggestions.value = localReply.suggestions
      }
      await executeFunction(localReply)
      scrollToBottom()
      return
    }
    // 本地无法识别，回退到大模型
    const vendorReply = await callVendorApi(text)
    chatStore.addMessage({
      role: 'SYSTEM',
      content: vendorReply,
      functionType: 'VENDOR_REPLY'
    })
    scrollToBottom()
    return
  }

  // 大模型优先（默认）：直接调用大模型
  const vendorReply = await callVendorApi(text)
  chatStore.addMessage({
    role: 'SYSTEM',
    content: vendorReply,
    functionType: 'VENDOR_REPLY'
  })
  scrollToBottom()
}

async function sendMessage(text: string) {
  inputText.value = text
  await handleSend()
}

async function executeFunction(reply: Awaited<ReturnType<typeof assistant.processMessage>>) {
  const { functionType, extraData } = reply

  try {
    switch (functionType) {
      /* ---------- 会员查询 ---------- */
      case 'QUERY_TODAY_MEMBER': {
        const today = new Date().toISOString().split('T')[0]
        const startOfDay = today + ' 00:00:00'
        const endOfDay = today + ' 23:59:59'
        const res = await getMemberPage({ pageNum: 1, pageSize: 999 })
        const todayMembers = (res.records || []).filter((m: Member) => {
          if (!m.createTime) return false
          return m.createTime >= startOfDay && m.createTime <= endOfDay
        })
        const count = todayMembers.length
        const names = todayMembers.slice(0, 5).map(m => m.name || m.phone || '未命名').join('、')
        let resultText = `今日新增会员 **${count}** 人`
        if (count > 0) {
          resultText += `，包括：${names}`
          if (count > 5) resultText += ` 等共 ${count} 人`
          resultText += '。'
        } else {
          resultText += '，今日暂无新增会员。'
        }
        updateSystemReply(resultText)
        suggestions.value = ['会员总数多少', '查看会员列表', '余额最多的会员']
        break
      }
      case 'QUERY_MEMBER_COUNT': {
        const res = await getMemberPage({ pageNum: 1, pageSize: 1 })
        updateSystemReply(`当前会员总数为 **${res.total || 0}** 人。`)
        suggestions.value = ['今天新增了多少会员', '查看会员列表', '打开会员管理']
        break
      }
      case 'QUERY_MEMBER_LIST': {
        const res = await getMemberPage({ pageNum: 1, pageSize: 10 })
        const list = res.records || []
        if (list.length === 0) {
          updateSystemReply('当前暂无会员数据。')
        } else {
          const items = list.slice(0, 8).map((m, i) =>
            `${i + 1}. ${m.name || '未命名'} (${m.phone || '无手机号'}) - 余额: ¥${m.balance || 0}`
          ).join('\n')
          updateSystemReply(`最新会员列表（前${Math.min(list.length, 8)}条）：\n${items}${list.length > 8 ? '\n... 等共 ' + list.length + ' 位会员' : ''}`)
        }
        suggestions.value = ['今天新增了多少会员', '会员总数多少', '打开会员管理']
        break
      }
      case 'QUERY_TOP_MEMBER': {
        const res = await getMemberPage({ pageNum: 1, pageSize: 50 })
        const list = (res.records || []).filter(m => m.balance != null)
        if (list.length === 0) {
          updateSystemReply('暂无会员数据。')
          break
        }
        list.sort((a, b) => (b.balance || 0) - (a.balance || 0))
        const top = list.slice(0, 5)
        const items = top.map((m, i) =>
          `${i + 1}. ${m.name || '未命名'} - 余额 **¥${m.balance || 0}** (${m.phone || '无手机号'})`
        ).join('\n')
        updateSystemReply(`余额TOP5会员：\n${items}`)
        suggestions.value = ['查看会员列表', '打开会员管理']
        break
      }
      case 'QUERY_MEMBER_BY_KEYWORD': {
        updateSystemReply('请直接告诉我会员的姓名或手机号，例如"查找张三"或"查找13800138000"，我会为您搜索。')
        break
      }

      /* ---------- 订单查询 ---------- */
      case 'QUERY_TODAY_ORDER':
      case 'QUERY_ORDER_COUNT':
      case 'QUERY_ORDER_LIST': {
        updateSystemReply('订单数据实时查询正在接入中，建议您前往**数据看板**查看详细统计，或进入**订单管理**模块操作。')
        suggestions.value = ['打开数据看板', '去订单页面']
        break
      }

      /* ---------- 房间查询 ---------- */
      case 'QUERY_ROOM_USAGE':
      case 'QUERY_ROOM_COUNT':
      case 'QUERY_ROOM_FREE':
      case 'QUERY_ROOM_OCCUPIED': {
        updateSystemReply('房间数据实时查询正在接入中，建议您前往**房间管理**模块查看详细信息。')
        suggestions.value = ['打开房间管理', '去数据看板']
        break
      }

      /* ---------- 营收查询 ---------- */
      case 'QUERY_TODAY_REVENUE':
      case 'QUERY_MONTH_REVENUE': {
        updateSystemReply('营收数据实时统计正在接入中，建议您前往**数据看板**查看营收趋势和详细报表。')
        suggestions.value = ['打开数据看板', '去订单页面']
        break
      }

      /* ---------- 系统信息 ---------- */
      case 'QUERY_USER_INFO': {
        const info = userStore.userInfo
        if (!info) {
          updateSystemReply('暂未获取到登录用户信息。')
        } else {
          updateSystemReply(
            `当前登录用户信息：\n- 昵称：**${info.nickname || '未设置'}**\n- 用户名：${info.username || '-'}\n- 角色：${info.roleName || '管理员'}`
          )
        }
        break
      }

      /* ---------- 主题切换 ---------- */
      case 'CHANGE_THEME': {
        if (extraData?.theme) {
          themeStore.setTheme(extraData.theme)
        }
        break
      }

      /* ---------- 页面导航 ---------- */
      case 'NAVIGATE_MEMBER':
        router.push('/member')
        break
      case 'NAVIGATE_ORDER':
        router.push('/dashboard')
        break
      case 'NAVIGATE_ROOM':
        router.push('/dashboard')
        break
      case 'NAVIGATE_STRATEGY':
        router.push('/strategy')
        break
      case 'NAVIGATE_DASHBOARD':
        router.push('/dashboard')
        break
      case 'NAVIGATE_PROFILE':
        router.push('/profile')
        break
      case 'NAVIGATE_WORKBENCH':
        router.push('/workbench')
        break
      case 'NAVIGATE_SETTINGS':
        router.push('/settings')
        break

      /* ---------- 会员操作 ---------- */
      case 'MEMBER_RECHARGE': {
        const { memberName, amount } = extraData || {}
        if (!memberName || !amount) {
          updateSystemReply('缺少必要的充值信息，请提供会员名称和充值金额。')
          break
        }
        const member = await findMemberByKeyword(memberName)
        if (!member) {
          updateSystemReply(`未找到会员「${memberName}」，请检查姓名或手机号是否正确。`)
          break
        }
        try {
          await rechargeMember({ memberId: member.id, amount, payType: 'cash' } as RechargeParams)
          const detail = await getMemberDetail(member.id)
          const newBalance = detail?.member?.balance ?? 0
          updateSystemReply(`✅ 会员「${member.name}」充值成功！\n- 充值金额：**¥${amount}**\n- 当前余额：**¥${newBalance}**`)
          suggestions.value = ['查询该会员详情', '给该会员扣费', '查看会员列表']
        } catch (err: any) {
          updateSystemReply(`充值失败：${err.message || '服务暂时不可用'}`)
        }
        break
      }
      case 'MEMBER_CONSUME': {
        const { memberName, amount } = extraData || {}
        if (!memberName || !amount) {
          updateSystemReply('缺少必要的消费信息，请提供会员名称和消费金额。')
          break
        }
        const member = await findMemberByKeyword(memberName)
        if (!member) {
          updateSystemReply(`未找到会员「${memberName}」，请检查姓名或手机号是否正确。`)
          break
        }
        try {
          const detail = await getMemberDetail(member.id)
          const currentBalance = detail?.member?.balance ?? 0
          if (currentBalance < amount) {
            updateSystemReply(`❌ 余额不足，无法扣费。\n- 会员「${member.name}」当前余额：**¥${currentBalance}**\n- 需要扣费金额：**¥${amount}**\n- 差额：**¥${(amount - currentBalance).toFixed(2)}**\n\n请先充值后再扣费。`)
            suggestions.value = [`给${member.name}充值`, '查看会员列表']
            break
          }
          await consumeMember({ memberId: member.id, amount } as ConsumeParams)
          const newDetail = await getMemberDetail(member.id)
          const newBalance = newDetail?.member?.balance ?? 0
          updateSystemReply(`✅ 会员「${member.name}」扣费成功！\n- 扣费金额：**¥${amount}**\n- 扣费前余额：¥${currentBalance}\n- 当前余额：**¥${newBalance}**`)
          suggestions.value = ['查询该会员详情', '给该会员充值', '查看会员列表']
        } catch (err: any) {
          updateSystemReply(`扣费失败：${err.message || '服务暂时不可用'}`)
        }
        break
      }
      case 'MEMBER_CREATE': {
        const { memberName, phone } = extraData || {}
        if (!memberName || !phone) {
          updateSystemReply('缺少必要的会员信息，请提供会员姓名和手机号。')
          break
        }
        try {
          const data: MemberSaveParams = { name: memberName, phone, status: 1 }
          const member = await addMember(data)
          updateSystemReply(`✅ 会员新增成功！\n- 姓名：**${member.name}**\n- 手机号：${member.phone}\n- 会员编号：${member.memberNo}\n- 初始余额：¥${member.balance || 0}`)
          suggestions.value = ['给该会员充值', '查看会员列表']
        } catch (err: any) {
          updateSystemReply(`新增会员失败：${err.message || '服务暂时不可用'}`)
        }
        break
      }
      case 'MEMBER_UPDATE': {
        const { memberName } = extraData || {}
        if (!memberName) {
          updateSystemReply('缺少会员名称，请告诉我要修改哪位会员。')
          break
        }
        const member = await findMemberByKeyword(memberName)
        if (!member) {
          updateSystemReply(`未找到会员「${memberName}」，请检查姓名或手机号是否正确。`)
          break
        }
        updateSystemReply(`已找到会员「${member.name}」，手机号 ${member.phone}。\n\n如需修改会员信息，请前往会员管理页面进行操作。`)
        suggestions.value = ['打开会员管理', '查询该会员详情']
        break
      }
      case 'MEMBER_DELETE': {
        const { memberName } = extraData || {}
        if (!memberName) {
          updateSystemReply('缺少会员名称，请告诉我要删除哪位会员。')
          break
        }
        const member = await findMemberByKeyword(memberName)
        if (!member) {
          updateSystemReply(`未找到会员「${memberName}」，请检查姓名或手机号是否正确。`)
          break
        }
        try {
          await deleteMember(member.id)
          updateSystemReply(`✅ 会员「${member.name}」已删除。`)
          suggestions.value = ['查看会员列表', '今天新增了多少会员']
        } catch (err: any) {
          updateSystemReply(`删除会员失败：${err.message || '服务暂时不可用'}`)
        }
        break
      }
      case 'QUERY_MEMBER_BALANCE': {
        const { memberName } = extraData || {}
        if (!memberName) {
          updateSystemReply('缺少会员名称，请告诉我要查询哪位会员的余额。')
          break
        }
        const member = await findMemberByKeyword(memberName)
        if (!member) {
          updateSystemReply(`未找到会员「${memberName}」，请检查姓名或手机号是否正确。`)
          break
        }
        updateSystemReply(`会员「${member.name}」的当前余额为 **¥${member.balance || 0}**。`)
        suggestions.value = [`给${member.name}充值`, '查询该会员详情', '查看会员列表']
        break
      }
      case 'QUERY_MEMBER_DETAIL': {
        const { memberName } = extraData || {}
        if (!memberName) {
          updateSystemReply('缺少会员名称，请告诉我要查询哪位会员的详情。')
          break
        }
        const member = await findMemberByKeyword(memberName)
        if (!member) {
          updateSystemReply(`未找到会员「${memberName}」，请检查姓名或手机号是否正确。`)
          break
        }
        try {
          const detail = await getMemberDetail(member.id)
          const m = detail.member
          const trans = detail.transactions || []
          let text = `会员「${m.name}」详情：\n- 手机号：${m.phone || '-'}\n- 会员编号：${m.memberNo || '-'}\n- 当前余额：**¥${m.balance || 0}**\n- 当前积分：**${m.points || 0}**\n- 会员等级：${m.level || 0}`
          if (trans.length > 0) {
            const recent = trans.slice(0, 5).map((t, i) => {
              const typeText = t.type === 1 ? '充值' : t.type === 2 ? '消费' : '其他'
              return `${i + 1}. ${typeText} ¥${t.amount}（余额: ¥${t.balanceAfter}）${t.remark ? '- ' + t.remark : ''}`
            }).join('\n')
            text += `\n\n最近交易记录（前${Math.min(trans.length, 5)}条）：\n${recent}`
            if (trans.length > 5) text += `\n... 等共 ${trans.length} 条记录`
          } else {
            text += '\n\n暂无交易记录。'
          }
          updateSystemReply(text)
          suggestions.value = [`给${m.name}充值`, `给${m.name}扣费`, '查看会员列表']
        } catch (err: any) {
          updateSystemReply(`查询详情失败：${err.message || '服务暂时不可用'}`)
        }
        break
      }

      /* ---------- 纯文本类型（无需操作） ---------- */
      case 'QUERY_TIME':
      case 'QUERY_DATE':
      case 'QUERY_WEEKDAY':
      case 'QUERY_SYSTEM_INFO':
      case 'CALCULATE':
      case 'GREETING':
      case 'HELP':
      case 'THANKS':
      case 'GOODBYE':
      case 'PRAISE':
      case 'COMPLAINT':
      case 'JOKE':
      case 'MOOD':
      case 'CONTEXT_SELECT':
      case 'CONTEXT_CONFIRM':
      case 'CONTEXT_CANCEL':
      case 'UNKNOWN':
      default:
        // 纯文本回复，无需额外操作
        break
    }
  } catch (err: any) {
    updateSystemReply(`操作过程中出现问题：${err.message || '服务暂时不可用'}，请稍后重试。`)
  }
}

function updateSystemReply(text: string) {
  chatStore.updateLastMessage(text)
}

function scrollToBottom() {
  nextTick(() => {
    const el = messagesRef.value
    if (el) {
      el.scrollTop = el.scrollHeight
    }
  })
}

async function handleClear() {
  try {
    await ElMessageBox.confirm('确定要清空当前对话记录吗？', '提示', {
      confirmButtonText: '清空',
      cancelButtonText: '取消',
      type: 'warning'
    })
    chatStore.clearMessages()
    suggestions.value = ['今天新增了多少会员', '切换主题', '查看帮助']
    ElMessage.success('对话已清空')
  } catch { /* 取消 */ }
}

watch(() => chatStore.messages.length, () => {
  scrollToBottom()
})
</script>

<style scoped lang="scss">
.chat-dialog {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-card);
}

.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 20px;
  border-bottom: 1px solid var(--border-color);
  background: var(--bg-secondary);
  flex-shrink: 0;
}

.chat-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.chat-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 0;
}

.message-row {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  max-width: 85%;

  &.system {
    align-self: flex-start;
    flex-direction: row;

    .message-bubble {
      background: var(--bg-primary);
      border: 1px solid var(--border-color);
      color: var(--text-primary);
      border-bottom-left-radius: 4px;
    }
  }

  &.user {
    align-self: flex-end;
    flex-direction: row-reverse;

    .message-bubble {
      background: var(--color-primary);
      color: #fff;
      border-bottom-right-radius: 4px;
    }

    .message-avatar {
      align-items: flex-end;
    }
  }
}

.message-avatar {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
  flex-shrink: 0;

  .avatar-name {
    font-size: 11px;
    color: var(--text-secondary);
    white-space: nowrap;
  }
}

.message-bubble {
  padding: 10px 14px;
  border-radius: 14px;
  font-size: 14px;
  line-height: 1.6;
  word-break: break-word;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

.message-content {
  :deep(strong) {
    font-weight: 700;
  }
}

.message-tag {
  margin-top: 6px;
  display: flex;
  justify-content: flex-end;
}

.typing-indicator {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 0;

  span {
    width: 7px;
    height: 7px;
    border-radius: 50%;
    background: var(--text-secondary);
    opacity: 0.5;
    animation: typing-bounce 1.2s ease-in-out infinite;

    &:nth-child(2) {
      animation-delay: 0.15s;
    }

    &:nth-child(3) {
      animation-delay: 0.3s;
    }
  }
}

@keyframes typing-bounce {
  0%, 60%, 100% { transform: translateY(0); opacity: 0.5; }
  30% { transform: translateY(-5px); opacity: 1; }
}

.deep-thinking {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-secondary);
  font-size: 13px;

  .thinking-icon {
    animation: rotating 1.5s linear infinite;
  }
}

.chat-input-area {
  flex-shrink: 0;
  padding: 12px 20px 16px;
  border-top: 1px solid var(--border-color);
  background: var(--bg-secondary);
}

.voice-indicator {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 8px 0;
  margin-bottom: 4px;
  color: var(--color-primary);
  font-size: 13px;

  .voice-wave {
    display: flex;
    align-items: center;
    gap: 3px;

    span {
      width: 3px;
      border-radius: 2px;
      background: var(--color-primary);
      animation: voice-pulse 0.7s ease-in-out infinite;

      &:nth-child(1) { height: 8px; animation-delay: 0s; }
      &:nth-child(2) { height: 14px; animation-delay: 0.1s; }
      &:nth-child(3) { height: 20px; animation-delay: 0.2s; }
      &:nth-child(4) { height: 14px; animation-delay: 0.3s; }
      &:nth-child(5) { height: 8px; animation-delay: 0.4s; }
    }
  }
}

@keyframes voice-pulse {
  0%, 100% { transform: scaleY(0.5); opacity: 0.4; }
  50% { transform: scaleY(1); opacity: 1; }
}

.quick-suggestions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 10px;

  .el-button {
    font-size: 12px;
    color: var(--color-primary);
    border-color: rgba(var(--color-primary-rgb), 0.25);
    background: rgba(var(--color-primary-rgb), 0.06);

    &:hover {
      background: rgba(var(--color-primary-rgb), 0.12);
      border-color: rgba(var(--color-primary-rgb), 0.4);
    }
  }
}

.input-row {
  display: flex;
  align-items: center;
  gap: 8px;

  :deep(.el-input__wrapper) {
    border-radius: 24px;
    padding-right: 8px;
  }

  :deep(.el-input__inner) {
    padding-left: 16px;
  }

  .el-button {
    border-radius: 50%;
    width: 32px;
    height: 32px;
    padding: 0;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .mic-active {
    color: var(--color-danger);
    animation: mic-pulse 1s ease-in-out infinite;
  }
}

@keyframes mic-pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

@keyframes rotating {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
</style>
