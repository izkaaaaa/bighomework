import { get, post, put, del } from '@/utils/request'
import type { ClaimRecord, ClaimPayload, ItemPayload } from '@/api/claim'

export interface ItemQuery {
  title?: string
  type?: 0 | 1
  status?: 0 | 1 | 2
  categoryId?: number
  location?: string
}

export const pageItems = (query: ItemQuery, pageNum: number, pageSize: number) =>
  get<PageResult<Item>>('/api/items', { params: { ...query, pageNum, pageSize } })

export const getItem = (id: number) => get<Item>(`/api/items/${id}`)

export const getItemClaims = (itemId: number, pageNum = 1, pageSize = 10) =>
  get(`/api/claims/item/${itemId}`, { params: { pageNum, pageSize } })

export const claimItem = (data: ClaimPayload) => post<ClaimRecord>('/api/claims', data)

export const createItem = (data: ItemPayload) => post<Item>('/api/items', data)

export const updateItem = (id: number, data: ItemPayload) => put<Item>(`/api/items/${id}`, data)

export const removeItem = (id: number) => del(`/api/items/${id}`)

export const listExpiredItems = (days?: number) => get<LostFoundItem[]>('/api/items/expired', { params: { days } })

export const recommendItems = () => get<Item[]>('/api/items/recommend')

export interface ItemPayload {
  categoryId: number
  title: string
  description: string
  location: string
  type: 0 | 1
  imagePath?: string
}

export interface Item {
  id: number
  userId: number
  categoryId: number
  title: string
  description: string
  location: string
  imagePath?: string
  type: 0 | 1
  status: 0 | 1 | 2
  publishTime: string
  publisherName?: string
  publisherPhone?: string
  categoryName?: string
  claimCount?: number
}

export interface LostFoundItem {
  id: number
  title: string
  publisherName?: string
}

export interface ClaimPayload {
  itemId: number
  proof: string
}

export interface ClaimRecord {
  id: number
  itemId: number
  claimantId: number
  proof: string
  status: 0 | 1 | 2
  applyTime: string
  auditTime?: string
  itemTitle?: string
  claimantName?: string
  publisherName?: string
}

interface PageResult<T> {
  list: T[]
  total: number
  pageNum: number
  pageSize: number
  pages: number
}
