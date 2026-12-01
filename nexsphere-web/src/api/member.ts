import request from './request'

/**
 * 会员相关 API 定义
 * 使用泛型接口确保请求参数与响应类型的类型安全
 */

export interface Member {
  id: string
  memberNo: string
  name: string
  phone: string
  avatar: string
  balance: number
  points: number
  level: number
  status: number
  totalRecharge?: number
  totalConsume?: number
  createTime: string
}

export interface MemberTransaction {
  id: string
  memberId: string
  type: number
  amount: number
  balanceBefore: number
  balanceAfter: number
  orderNo: string
  payChannel: string
  pointsChange: number
  remark: string
  createTime: string
}

export interface MemberDetail {
  member: Member
  transactions: MemberTransaction[]
}

export interface MemberQueryParams {
  pageNum?: number
  pageSize?: number
  memberNo?: string
  name?: string
  phone?: string
  level?: number
  status?: number
}

export interface MemberSaveParams {
  memberNo?: string
  name: string
  phone: string
  birthday?: string
  gender?: number
  balance?: number
  status?: number
  remark?: string
}

export interface MemberUpdateParams {
  id: string
  name?: string
  phone?: string
  birthday?: string
  gender?: number
  status?: number
  remark?: string
}

export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
}

/**
 * 分页查询会员列表
 */
export function getMemberPage(params: MemberQueryParams): Promise<PageResult<Member>> {
  return request.get('/v1/member/page', { params })
}

/**
 * 查询全部会员
 */
export function getMemberList(): Promise<Member[]> {
  return request.get('/v1/member/list')
}

export interface RechargeParams {
  memberId: string
  amount: number
  giftAmount?: number
  payType: string
  remark?: string
}

/**
 * 会员充值
 */
export function rechargeMember(data: RechargeParams): Promise<void> {
  return request.post('/v1/member/recharge', data)
}

export interface ConsumeParams {
  memberId: string
  amount: number
  orderNo?: string
  remark?: string
}

/**
 * 会员消费
 */
export function consumeMember(data: ConsumeParams): Promise<void> {
  return request.post('/v1/member/consume', data)
}

/**
 * 新增会员
 */
export function addMember(data: MemberSaveParams): Promise<Member> {
  return request.post('/v1/member', data)
}

/**
 * 更新会员
 */
export function updateMember(data: MemberUpdateParams): Promise<void> {
  return request.post('/v1/member/update', data)
}

/**
 * 查询会员详情（含交易记录）
 */
export function getMemberDetail(id: string): Promise<MemberDetail> {
  return request.get(`/v1/member/detail/${id}`)
}

/**
 * 生成会员编号
 */
export function generateMemberNo(): Promise<string> {
  return request.get('/v1/member/member-no')
}

/**
 * 删除会员
 */
export function deleteMember(id: string): Promise<void> {
  return request.post(`/v1/member/delete/${id}`)
}
