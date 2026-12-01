import request from './request'

export interface StrategyConfig {
  id: string
  strategyKey: string
  strategyName: string
  strategyType: string
  category: string
  sort: number
  configValue: string
  description: string
  status: number
}

export function getStrategyList(): Promise<StrategyConfig[]> {
  return request.get('/v1/strategy/list')
}

export function getStrategyByKey(strategyKey: string): Promise<StrategyConfig> {
  return request.get(`/v1/strategy/${strategyKey}`)
}

export function addStrategy(data: Partial<StrategyConfig>): Promise<StrategyConfig> {
  return request.post('/v1/strategy', data)
}

export function updateStrategy(data: Partial<StrategyConfig>): Promise<void> {
  return request.post('/v1/strategy/update', data)
}

export function batchUpdateStrategy(configs: Partial<StrategyConfig>[]): Promise<void> {
  return request.post('/v1/strategy/batch-update', configs)
}

export function deleteStrategy(id: string): Promise<void> {
  return request.post(`/v1/strategy/delete/${id}`)
}
