import request from './request'

export interface AsrProviderItem {
  id: string
  name?: string
  provider: 'iflytek' | 'aliyun' | 'tencent' | 'baidu' | 'custom'
  apiUrl?: string
  apiKey: string
  apiSecret: string
  appId: string
  language: string
  enabled: boolean
  collapsed?: boolean
  testing?: boolean
  testStatus?: '' | 'success' | 'fail'
}

export interface AsrConfigStrategy {
  enabled: boolean
  providers: AsrProviderItem[]
}

export interface AsrTestParams {
  provider: string
  apiUrl?: string
  apiKey: string
  apiSecret: string
  appId: string
}

export interface AsrRecognizeParams {
  provider: string
  audioBase64: string
  audioFormat?: string
  sampleRate?: number
  language?: string
}

export interface AsrRecognizeResult {
  success: boolean
  text: string
  confidence?: number
  errorMessage?: string
  errorCode?: string
  fallbackRecommended?: boolean
  duration?: number
}

/**
 * 测试 ASR 厂商连通性
 */
export function testAsrProvider(data: AsrTestParams): Promise<boolean> {
  return request.post('/v1/asr/test', data)
}

/**
 * 执行语音识别
 */
export function recognizeAudio(data: AsrRecognizeParams): Promise<AsrRecognizeResult> {
  return request.post('/v1/asr/recognize', data)
}
