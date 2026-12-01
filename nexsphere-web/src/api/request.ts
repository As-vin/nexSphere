import axios, { AxiosInstance, AxiosResponse } from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

/**
 * 统一响应结构接口（与后端 Result<T> 对应）
 */
export interface ApiResult<T> {
  code: number
  message: string
  data: T
  traceId: string
  timestamp: string
}

/**
 * Axios 实例配置
 * - baseURL 通过 Vite 代理转发到后端
 * - 超时 30 秒
 * - Content-Type 默认 JSON
 */
const request: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  },
  // 自定义响应转换：将 JSON 中超过 16 位的大数字转为字符串，防止 JS Number 精度丢失
  transformResponse: [
    (data) => {
      if (typeof data === 'string') {
        // 匹配 JSON 中值位置的大数字（排除已带引号的字符串和对象key）
        // 将 :1234567890123456789 或 :1234567890123456789, 转为 :"1234567890123456789"
        const fixed = data.replace(/:(\d{16,})(?=[,}\]\s])/g, ':"$1"')
        try {
          return JSON.parse(fixed)
        } catch {
          return data
        }
      }
      return data
    }
  ]
})

/**
 * 请求拦截器
 * - 自动注入 Token
 * - 注入幂等性 Token（POST/PUT/DELETE 请求）
 */
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }

    // 对写操作自动注入幂等 Token
    if (['post', 'put', 'delete'].includes(config.method?.toLowerCase() || '')) {
      const idempotentToken = localStorage.getItem('idempotentToken') || generateIdempotentToken()
      config.headers['Idempotent-Token'] = idempotentToken
    }

    // GET 请求添加时间戳参数防止浏览器缓存，确保策略/字典等配置变更后实时同步
    if (config.method?.toLowerCase() === 'get') {
      config.params = { ...config.params, _t: Date.now() }
      config.headers['Cache-Control'] = 'no-cache'
      config.headers['Pragma'] = 'no-cache'
    }

    return config
  },
  (error) => {
    console.error('[Request Error]', error)
    return Promise.reject(error)
  }
)

/**
 * 响应拦截器
 * - 统一处理成功/失败逻辑
 * - 自动弹出错误提示
 * - 401 未授权时引导重新登录
 */
request.interceptors.response.use(
  (response: AxiosResponse<ApiResult<any>>) => {
    const { data } = response
    if (data.code !== 200) {
      ElMessage.error(data.message || '服务端返回异常未提供具体原因')
      return Promise.reject(new Error(data.message))
    }
    return data.data as any
  },
  (error) => {
    const status = error.response?.status

    // 根据错误类型给出明确的中文提示 禁止模糊文案
    let message: string
    if (!error.response) {
      message = '网络连接异常或服务未启动'
    } else if (status >= 500) {
      message = error.response?.data?.message || '服务端处理异常'
    } else if (status === 403) {
      message = '无权限访问该资源'
    } else if (status === 404) {
      message = '请求的资源不存在'
    } else {
      message = error.response?.data?.message || '请求处理异常请检查网络或联系管理员'
    }

    if (status === 401) {
      ElMessageBox.confirm('登录已过期请重新登录', '提示', {
        confirmButtonText: '去登录',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        localStorage.removeItem('token')
        localStorage.removeItem('nexsphere_login_time')
        window.location.href = '/login'
      })
    } else {
      ElMessage.error(message)
    }

    return Promise.reject(error)
  }
)

/**
 * 生成幂等性 Token
 * 使用随机字符串 + 时间戳，确保唯一性
 */
function generateIdempotentToken(): string {
  return Math.random().toString(36).substring(2) + Date.now().toString(36)
}

/**
 * 刷新幂等 Token
 * 每次完成写操作后调用，确保下次操作使用新 Token
 */
export function refreshIdempotentToken(): void {
  localStorage.setItem('idempotentToken', generateIdempotentToken())
}

export default request
