/**
 * 调度中心 API 模块
 * 提供项目档案的增删改查、环境验证、启动停止、日志等 HTTP 接口调用
 */
import request from './request'

/**
 * 工具配置项
 */
export interface ProjectTool {
  name: string
  path: string
  version?: string
  purpose?: string
}

/**
 * 启动步骤配置项
 */
export interface ProjectStep {
  name: string
  type: number
  path: string
  commands?: string[]
  execFile?: string
  port?: number
  purpose?: string
  autoRun?: boolean
}

/**
 * 项目档案对象
 */
export interface Project {
  id: string
  projectName: string
  projectCode: string
  language: string
  source: number
  status: number
  scale: number
  localPath: string
  toolsJson?: string
  startupStepsJson?: string
  stopStepsJson?: string
  description?: string
  accessUrl?: string
  readme?: string
  analysisJson?: string
  remark?: string
  verifyStatus: number
  runStatus: number
  lastPid?: number
  lastStartTime?: string
  lastStopTime?: string
  createTime: string
  updateTime: string
}

/**
 * 项目查询参数
 */
export interface ProjectQueryParams {
  keyword?: string
  language?: string
  source?: number
  runStatus?: number
  verifyStatus?: number
  pageNum?: number
  pageSize?: number
}

/**
 * 项目保存参数
 */
export interface ProjectSaveParams {
  id?: string
  projectName: string
  projectCode: string
  language: string
  source?: number
  status?: number
  scale?: number
  localPath: string
  toolsJson?: string
  startupStepsJson?: string
  stopStepsJson?: string
  description?: string
  accessUrl?: string
  readme?: string
  remark?: string
  verifyStatus?: number
}

/**
 * 验证单项
 */
export interface VerifyItem {
  name: string
  key: string
  progress: number
  status: number
  failReason?: string
  fixHint?: string
  relatedField?: string
}

/**
 * 验证结果
 */
export interface ProjectVerifyResult {
  overallStatus: number
  items: VerifyItem[]
}

export interface ProjectAnalysis {
  language: string
  architecture: string
  frameworks: string[]
  buildTools: string[]
  runtimes: string[]
  databases: string[]
  entrypoints: string[]
  modules: string[]
  dependencies: Array<{ name: string; version: string; scope: string; source: string }>
  summary: string
  analysisMethod: string
  aiProvider?: string
  analyzedAt: string
}

export type ProjectAnalysisResult = ProjectAnalysis

/**
 * 分页结果
 */
export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

/**
 * 分页查询项目列表
 * @param params 查询条件
 */
export function getProjectPage(params: ProjectQueryParams) {
  return request.get('/v1/dispatch/project/page', { params })
}

/**
 * 查询项目详情
 * @param id 项目ID
 */
export function getProjectDetail(id: string) {
  return request.get(`/v1/dispatch/project/detail/${id}`)
}

/**
 * 新增项目
 * @param data 项目信息
 */
export function saveProject(data: ProjectSaveParams) {
  return request.post('/v1/dispatch/project/save', data)
}

/**
 * 更新项目
 * @param data 项目信息
 */
export function updateProject(data: ProjectSaveParams) {
  return request.post('/v1/dispatch/project/update', data)
}

/**
 * 删除项目
 * @param id 项目ID
 */
export function deleteProject(id: string) {
  return request.post(`/v1/dispatch/project/delete/${id}`)
}

/**
 * 验证项目环境（基于数据库配置）
 * @param id 项目ID
 */
export function verifyProject(id: string) {
  return request.post(`/v1/dispatch/project/verify/${id}`)
}

/** Detect project languages, frameworks, runtimes and dependencies, then persist the profile. */
export function analyzeProject(id: string) {
  return request.post(`/v1/dispatch/project/analyze/${id}`)
}

/**
 * 验证项目环境（基于传入配置）
 * @param id 项目ID
 * @param startupStepsJson 启动步骤JSON
 * @param stopStepsJson 停止步骤JSON
 */
export function verifyProjectWithConfig(id: string, startupStepsJson: string, stopStepsJson: string) {
  return request.post(`/v1/dispatch/project/verify-with-config/${id}`, null, {
    params: { startupStepsJson, stopStepsJson }
  })
}

/**
 * 确认验证通过
 * @param id 项目ID
 */
export function confirmVerify(id: string) {
  return request.post(`/v1/dispatch/project/verify/confirm/${id}`)
}

/**
 * 启动项目
 * @param id 项目ID
 */
export function startProject(id: string) {
  return request.post(`/v1/dispatch/project/start/${id}`)
}

/**
 * 停止项目
 * @param id 项目ID
 */
export function stopProject(id: string) {
  return request.post(`/v1/dispatch/project/stop/${id}`)
}

/**
 * 查询项目日志
 * @param id 项目ID
 * @param lines 行数，默认500
 */
export function getProjectLogs(id: string, lines = 500) {
  return request.post(`/v1/dispatch/project/log/${id}?lines=${lines}`)
}

/**
 * 下载项目日志
 * @param id 项目ID
 */
export function downloadProjectLogUrl(id: string): string {
  return `/api/v1/dispatch/project/log/download/${id}`
}

/**
 * 清空项目日志
 * @param id 项目ID
 */
export function clearProjectLogs(id: string) {
  return request.post(`/v1/dispatch/project/log/clear/${id}`)
}

/**
 * 通用附件对象
 */
export interface Attachment {
  id: string
  bizId: string
  bizType: string
  fileName: string
  fileType?: string
  fileSize: number
  storageType?: string
  bucketName?: string
  objectKey?: string
  filePath?: string
  createTime: string
}

/**
 * 查询附件列表
 * @param bizType 业务类型（如 project）
 * @param bizId 业务ID
 */
export function getAttachmentList(bizType: string, bizId: string) {
  return request.get(`/v1/attachment/list/${bizType}/${bizId}`)
}

/**
 * 上传附件
 * @param bizType 业务类型（如 project）
 * @param bizId 业务ID
 * @param file 文件对象
 * @return 附件ID
 */
export function uploadAttachment(bizType: string, bizId: string, file: File): Promise<string> {
  const formData = new FormData()
  formData.append('bizType', bizType)
  formData.append('bizId', bizId)
  formData.append('file', file)
  return request.post('/v1/attachment/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

/**
 * 下载附件URL
 * @param id 附件ID
 */
export function downloadAttachmentUrl(id: string): string {
  return `/api/v1/attachment/download/${id}`
}

/**
 * 删除附件
 * @param id 附件ID
 */
export function deleteAttachment(id: string) {
  return request.post(`/v1/attachment/delete/${id}`)
}
