import request from './request'

export interface KnowledgeCategory {
  id: string
  categoryName: string
  categoryCode: string
  parentId?: string
  themeTint: string
  sort: number
  icon: string
  description: string
  children?: KnowledgeCategory[]
}

export interface KnowledgeFavoriteCategory {
  id: string
  categoryName: string
  sort: number
}

export interface KnowledgeItem {
  id: string
  categoryId: string
  title: string
  content: string
  itemType: string
  fileUrl: string
  thumbnailUrl: string
  coverId: string
  tags: string
  isFavorite: number
  favoriteCategoryId: string
  isPinned: number
  noteCount: number
  status: number
}

export interface KnowledgeQuery {
  categoryId?: string
  keyword?: string
  itemType?: string
  status?: number
  isFavorite?: number
  favoriteCategoryId?: string
}

export function getCategoryList(): Promise<KnowledgeCategory[]> {
  return request.get('/v1/knowledge/category/list')
}

export function getCategoryTree(): Promise<KnowledgeCategory[]> {
  return request.get('/v1/knowledge/category/tree')
}

export function getCategoryChildren(parentId?: string): Promise<KnowledgeCategory[]> {
  return request.get('/v1/knowledge/category/children', { params: { parentId } })
}

export function saveCategory(data: Partial<KnowledgeCategory>): Promise<void> {
  return request.post('/v1/knowledge/category/save', data)
}

export function updateCategory(data: Partial<KnowledgeCategory>): Promise<void> {
  return request.post('/v1/knowledge/category/update', data)
}

export function deleteCategory(id: string): Promise<void> {
  return request.post(`/v1/knowledge/category/delete/${id}`)
}

export function updateCategorySort(data: { id: string; sort: number }[]): Promise<void> {
  return request.post('/v1/knowledge/category/sort', data)
}

export function getItemList(query?: KnowledgeQuery): Promise<KnowledgeItem[]> {
  return request.get('/v1/knowledge/item/list', { params: query })
}

export function getItemDetail(id: string): Promise<KnowledgeItem> {
  return request.get(`/v1/knowledge/item/detail/${id}`)
}

export function saveItem(data: Partial<KnowledgeItem>): Promise<string> {
  return request.post('/v1/knowledge/item/save', data)
}

export function updateItem(data: Partial<KnowledgeItem>): Promise<void> {
  return request.post('/v1/knowledge/item/update', data)
}

export function deleteItem(id: string): Promise<void> {
  return request.post(`/v1/knowledge/item/delete/${id}`)
}

export function toggleFavorite(id: string, isFavorite: number, favoriteCategoryId?: string): Promise<void> {
  let url = `/v1/knowledge/item/favorite/${id}?isFavorite=${isFavorite}`
  if (favoriteCategoryId) {
    url += `&favoriteCategoryId=${favoriteCategoryId}`
  }
  return request.post(url)
}

export function togglePin(id: string, isPinned: number): Promise<void> {
  return request.post(`/v1/knowledge/item/pin/${id}?isPinned=${isPinned}`)
}

export function getFavoriteCategoryList(): Promise<KnowledgeFavoriteCategory[]> {
  return request.get('/v1/knowledge/favorite-category/list')
}

export function saveFavoriteCategory(data: Partial<KnowledgeFavoriteCategory>): Promise<void> {
  return request.post('/v1/knowledge/favorite-category/save', data)
}

export function updateFavoriteCategory(data: Partial<KnowledgeFavoriteCategory>): Promise<void> {
  return request.post('/v1/knowledge/favorite-category/update', data)
}

export function deleteFavoriteCategory(id: string): Promise<void> {
  return request.post(`/v1/knowledge/favorite-category/delete/${id}`)
}

export function updateFavoriteCategorySort(data: { id: string; sort: number }[]): Promise<void> {
  return request.post('/v1/knowledge/favorite-category/sort', data)
}

export function toggleArchive(id: string, status: number): Promise<void> {
  return request.post(`/v1/knowledge/item/archive/${id}?status=${status}`)
}
