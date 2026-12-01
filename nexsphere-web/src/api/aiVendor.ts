import request from './request'

export interface AiVendorTestDTO {
  vendorId: string
  apiUrl: string
  apiKey: string
  model: string
}

export interface ChatMessage {
  role: 'user' | 'assistant' | 'system'
  content: string
}

export interface AiChatDTO {
  vendorId: string
  apiUrl: string
  model: string
  messages: ChatMessage[]
  temperature?: number
  maxTokens?: number
}

export function testAiVendor(data: AiVendorTestDTO): Promise<boolean> {
  return request.post('/v1/ai-vendor/test', data)
}

export function chatWithVendor(data: AiChatDTO): Promise<{ content: string }> {
  return request.post('/v1/ai-vendor/chat', data)
}
