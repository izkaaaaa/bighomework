import { get, put } from '@/utils/request'

export const getMyNotices = (pageNum = 1, pageSize = 10) =>
  get<PageResult<SysNotice>>('/api/notices/me', { params: { pageNum, pageSize } })

export const markNoticeRead = (id: number) => put(`/api/notices/${id}/read`)

export interface SysNotice {
  id: number
  receiverId: number
  title: string
  content: string
  isRead: 0 | 1
  claimRecordId?: number
  createTime: string
  receiverName?: string
}

interface PageResult<T> {
  list: T[]
  total: number
  pageNum: number
  pageSize: number
  pages: number
}
