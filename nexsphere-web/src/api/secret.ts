import request from './request'

export function getSecretStatus(refType: string, refId: string): Promise<Record<string, boolean>> {
  return request.get('/v1/secret/status', { params: { refType, refId } })
}

export interface SaveSecretDTO {
  refType: string
  refId: string
  secretType: string
  secretValue: string
}

export function saveSecret(data: SaveSecretDTO): Promise<void> {
  return request.post('/v1/secret/save', data)
}

export interface SaveSecretsBatchDTO {
  refType: string
  refId: string
  secrets: Record<string, string>
}

export function saveSecretsBatch(data: SaveSecretsBatchDTO): Promise<void> {
  return request.post('/v1/secret/save-batch', data)
}

export function deleteSecrets(refType: string, refId: string): Promise<void> {
  return request.post('/v1/secret/delete', null, { params: { refType, refId } })
}
