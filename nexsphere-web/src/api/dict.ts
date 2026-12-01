import request from './request'

export interface Dict {
  id: string
  dictCode: string
  dictName: string
  description: string
  status: number
  sort: number
}

export interface DictItem {
  id: string
  dictId: string
  itemCode: string
  itemName: string
  itemValue: string
  status: number
  sort: number
}

export function getDictList(): Promise<Dict[]> {
  return request.get('/v1/dict/list')
}

export function getDictItems(dictCode: string): Promise<DictItem[]> {
  return request.get(`/v1/dict/items/${dictCode}`)
}

export function addDict(data: Partial<Dict>): Promise<Dict> {
  return request.post('/v1/dict', data)
}

export function updateDict(data: Partial<Dict>): Promise<void> {
  return request.post('/v1/dict/update', data)
}

/**
 * 批量更新字典项（根据 dictCode 匹配更新或插入）
 * 用于策略配置变更时同步更新字典项名称等字段
 */
export function batchUpdateDictItems(dictCode: string, items: Partial<DictItem>[]): Promise<void> {
  return request.post(`/v1/dict/items/batch/${dictCode}`, items)
}

export function deleteDict(id: string): Promise<void> {
  return request.post(`/v1/dict/delete/${id}`)
}
