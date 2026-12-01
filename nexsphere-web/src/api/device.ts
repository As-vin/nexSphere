/**
 * 设备中心 API 模块
 * 提供设备档案的增删改查、状态管理、统计等 HTTP 接口调用
 */
import request from './request'

/**
 * 设备档案对象
 */
export interface DeviceRecord {
  id: string
  deviceName: string
  deviceCode: string
  deviceType: string
  subType: string
  connectionType: string
  status: number
  ipAddress?: string
  port?: number
  serialNo?: string
  configJson?: string
  lastOnlineTime?: string
  createTime: string
}

/**
 * 设备查询参数
 */
export interface DeviceQueryParams {
  deviceName?: string
  deviceType?: string
  subType?: string
  status?: number
  pageNum?: number
  pageSize?: number
}

/**
 * 设备保存参数
 */
export interface DeviceSaveParams {
  id?: string
  deviceName: string
  deviceCode: string
  deviceType: string
  subType?: string
  connectionType?: string
  ipAddress?: string
  port?: number
  serialNo?: string
  configJson?: string
}

/**
 * 分页查询设备列表
 * @param params 查询条件
 */
export function getDevicePage(params: DeviceQueryParams) {
  return request.get('/v1/device/page', { params })
}

/**
 * 查询设备详情
 * @param id 设备ID
 */
export function getDeviceDetail(id: string) {
  return request.get(`/v1/device/detail/${id}`)
}

/**
 * 新增设备
 * @param data 设备信息
 */
export function saveDevice(data: DeviceSaveParams) {
  return request.post('/v1/device/save', data)
}

/**
 * 更新设备
 * @param data 设备信息
 */
export function updateDevice(data: DeviceSaveParams) {
  return request.post('/v1/device/update', data)
}

/**
 * 删除设备
 * @param id 设备ID
 */
export function deleteDevice(id: string) {
  return request.post(`/v1/device/delete/${id}`)
}

/**
 * 更新设备状态
 * @param id 设备ID
 * @param status 状态值
 */
export function updateDeviceStatus(id: string, status: number) {
  return request.post('/v1/device/updateStatus', null, { params: { id, status } })
}

/**
 * 获取设备类型统计
 */
export function getDeviceStatistics() {
  return request.get('/v1/device/statistics')
}

/**
 * 测试设备连接
 * @param id 设备ID
 */
export function testDeviceConnection(id: string) {
  return request.post('/v1/device/testConnection', null, { params: { id } })
}
