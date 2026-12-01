import request from './request'

/**
 * 创意工坊 API 定义
 */

export interface CreativeWork {
  id: string
  title: string
  description: string
  workType: string
  coverUrl: string
  fileUrl: string
  fileName: string
  content: string
  toolKey: string  // 内置工具标识
  sort: number
  status: number
  createTime: string
}

export interface CreativeWorkQueryParams {
  pageNum?: number
  pageSize?: number
  keyword?: string
  workType?: string
}

export interface CreativeWorkSaveParams {
  title: string
  description?: string
  workType: string
  coverUrl?: string
  fileUrl?: string
  fileName?: string
  content?: string
  toolKey?: string
  sort?: number
  status?: number
}

export interface CreativeWorkUpdateParams {
  id: string
  title?: string
  description?: string
  workType?: string
  coverUrl?: string
  fileUrl?: string
  fileName?: string
  content?: string
  toolKey?: string
  sort?: number
  status?: number
}

export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
}

/**
 * 查询所有启用的创意工具（卡片展示）
 */
export function getWorkshopList(): Promise<CreativeWork[]> {
  return request.get('/v1/workshop/list')
}

/**
 * 分页查询创意工具
 */
export function getWorkshopPage(params: CreativeWorkQueryParams): Promise<PageResult<CreativeWork>> {
  return request.get('/v1/workshop/page', { params })
}

/**
 * 查询创意工具详情
 */
export function getWorkshopDetail(id: string): Promise<CreativeWork> {
  return request.get(`/v1/workshop/detail/${id}`)
}

/**
 * 新增创意工具
 */
export function saveWorkshop(data: CreativeWorkSaveParams): Promise<string> {
  return request.post('/v1/workshop/save', data)
}

/**
 * 更新创意工具
 */
export function updateWorkshop(data: CreativeWorkUpdateParams): Promise<void> {
  return request.post('/v1/workshop/update', data)
}

/**
 * 删除创意工具
 */
export function deleteWorkshop(id: string): Promise<void> {
  return request.post(`/v1/workshop/delete/${id}`)
}
