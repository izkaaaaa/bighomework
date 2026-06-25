import { get, post, put } from '@/utils/request'

export const claimItem = (data: ClaimPayload) => post<ClaimRecord>('/api/claims', data)

export const getItemClaims = (itemId: number, pageNum = 1, pageSize = 10) =>
  get<PageResult<ClaimRecord>>(`/api/claims/item/${itemId}`, { params: { pageNum, pageSize } })

export const getMyClaims = (pageNum = 1, pageSize = 10) =>
  get<PageResult<ClaimRecord>>('/api/claims/my', { params: { pageNum, pageSize } })

export const getPendingClaims = (pageNum = 1, pageSize = 10) =>
  get<PageResult<ClaimRecord>>('/api/claims/pending', { params: { pageNum, pageSize } })

export const approveClaim = (id: number) => put(`/api/claims/${id}/approve`)

export const rejectClaim = (id: number, reason?: string) =>
  put(`/api/claims/${id}/reject`, reason ? { reason } : {})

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
  publisherPhone?: string
  noticeContent?: string
}

interface PageResult<T> {
  list: T[]
  total: number
  pageNum: number
  pageSize: number
  pages: number
}
