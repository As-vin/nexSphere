import request from './request'

/**
 * 智能助手记录相关 API 定义
 */

export interface ChatMessage {
  id?: string
  role: 'SYSTEM' | 'USER'
  content: string
  functionType?: string
  extraData?: string
  createTime?: string
}

export interface ChatRecordItem {
  id: string
  userId: number
  sessionId: string
  role: string
  content: string
  functionType: string | null
  extraData: string | null
  createTime: string
}

export interface ChatSessionItem {
  id: string
  sessionId: string
  userId: number
  title: string
  messageCount: number
  startTime: string
  endTime: string | null
  createTime: string
}

/**
 * 批量保存对话记录（退出登录时调用）
 */
export function batchSaveChatRecords(records: ChatMessage[]): Promise<void> {
  const payload = records.map((msg) => ({
    userId: 0,
    sessionId: msg.id ? msg.id.split('_')[0] : '',
    role: msg.role,
    content: msg.content,
    functionType: msg.functionType || null,
    extraData: msg.extraData || null
  }))
  return request.post('/v1/chat/batch-save', payload)
}

/**
 * 查询当前用户的历史会话列表
 */
export function getChatSessions(userId: number, limit: number = 20): Promise<ChatSessionItem[]> {
  return request.get('/v1/chat/sessions', { params: { userId, limit } })
}

/**
 * 根据会话ID查询对话记录（历史查询扩展预留）
 */
export function getChatHistory(sessionId: string): Promise<ChatRecordItem[]> {
  return request.get('/v1/chat/history', { params: { sessionId } })
}
