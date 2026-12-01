import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { ChatMessage } from '@/api/chat'

const CHAT_SESSION_KEY = 'nexsphere_chat_session'
const CHAT_MESSAGES_KEY = 'nexsphere_chat_messages'

function generateSessionId(): string {
  return 'sess_' + Date.now().toString(36) + '_' + Math.random().toString(36).substring(2, 8)
}

function getStoredSession(): string {
  try {
    const stored = sessionStorage.getItem(CHAT_SESSION_KEY)
    if (stored) return stored
  } catch { /* empty */ }
  const newId = generateSessionId()
  sessionStorage.setItem(CHAT_SESSION_KEY, newId)
  return newId
}

function getStoredMessages(): ChatMessage[] {
  try {
    const stored = sessionStorage.getItem(CHAT_MESSAGES_KEY)
    if (stored) return JSON.parse(stored)
  } catch { /* empty */ }
  return []
}

/**
 * 对话状态管理
 * - 对话记录保存在 sessionStorage 中，同一次登录期间持久化
 * - 退出登录时清空 sessionStorage 并将数据同步到后端
 */
export const useChatStore = defineStore('chat', () => {
  const sessionId = ref<string>(getStoredSession())
  const messages = ref<ChatMessage[]>(getStoredMessages())
  const isLoading = ref(false)

  const hasMessages = computed(() => messages.value.length > 0)

  /**
   * 添加消息到对话记录
   */
  function addMessage(message: ChatMessage) {
    message.id = message.id || `${sessionId.value}_${Date.now()}_${Math.random().toString(36).substring(2, 6)}`
    messages.value.push(message)
    persistMessages()
  }

  /**
   * 更新最后一条消息（用于流式回复或修正）
   */
  function updateLastMessage(content: string) {
    if (messages.value.length === 0) return
    const last = messages.value[messages.value.length - 1]
    if (last.role === 'SYSTEM') {
      last.content = content
      persistMessages()
    }
  }

  /**
   * 清空对话记录
   */
  function clearMessages() {
    messages.value = []
    persistMessages()
  }

  /**
   * 持久化到 sessionStorage
   */
  function persistMessages() {
    try {
      sessionStorage.setItem(CHAT_MESSAGES_KEY, JSON.stringify(messages.value))
    } catch { /* empty */ }
  }

  /**
   * 获取当前所有对话记录（用于退出登录时保存到后端）
   */
  function getAllMessages(): ChatMessage[] {
    return messages.value.map(m => ({
      ...m,
      extraData: m.extraData || undefined
    }))
  }

  /**
   * 重置会话（登录时调用）
   */
  function resetSession() {
    sessionId.value = generateSessionId()
    messages.value = []
    sessionStorage.removeItem(CHAT_MESSAGES_KEY)
    sessionStorage.setItem(CHAT_SESSION_KEY, sessionId.value)
  }

  return {
    sessionId,
    messages,
    isLoading,
    hasMessages,
    addMessage,
    updateLastMessage,
    clearMessages,
    getAllMessages,
    resetSession
  }
})
