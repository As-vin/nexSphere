import request from './request'

/**
 * 帕斯沃德密码管理 API 定义
 */

export interface PasswordEntry {
  id: string
  appName: string
  appUrl: string
  loginAccount: string
  loginPassword: string
  passwordHint: string
  status: number
  remark: string
  sort: number
  createTime: string
}

export interface PasswordEntryQueryParams {
  pageNum?: number
  pageSize?: number
  keyword?: string
  status?: number
}

export interface PasswordEntrySaveParams {
  appName: string
  appUrl?: string
  loginAccount: string
  loginPassword: string
  passwordHint?: string
  status?: number
  remark?: string
  sort?: number
}

export interface PasswordEntryUpdateParams {
  id: string
  appName?: string
  appUrl?: string
  loginAccount?: string
  loginPassword?: string
  passwordHint?: string
  status?: number
  remark?: string
  sort?: number
}

export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
}

/**
 * 分页查询密码条目列表
 */
export function getPasswordPage(params: PasswordEntryQueryParams): Promise<PageResult<PasswordEntry>> {
  return request.get('/v1/password/page', { params })
}

/**
 * 查询全部密码条目（不分页）
 */
export function getPasswordList(): Promise<PasswordEntry[]> {
  return request.get('/v1/password/list')
}

/**
 * 查询密码条目详情
 */
export function getPasswordDetail(id: string): Promise<PasswordEntry> {
  return request.get(`/v1/password/detail/${id}`)
}

/**
 * 新增密码条目
 */
export function savePassword(data: PasswordEntrySaveParams): Promise<string> {
  return request.post('/v1/password/save', data)
}

/**
 * 更新密码条目
 */
export function updatePassword(data: PasswordEntryUpdateParams): Promise<void> {
  return request.post('/v1/password/update', data)
}

/**
 * 删除密码条目
 */
export function deletePassword(id: string): Promise<void> {
  return request.post(`/v1/password/delete/${id}`)
}

/**
 * 批量删除密码条目
 */
export function batchDeletePasswords(ids: string[]): Promise<void> {
  return request.post('/v1/password/batch-delete', ids)
}

/**
 * 查看真实密码（返回未脱敏的登录密码）
 */
export function revealPassword(id: string): Promise<string> {
  return request.get(`/v1/password/reveal/${id}`)
}
