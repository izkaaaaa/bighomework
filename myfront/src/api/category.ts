import { get, post, put, del } from '@/utils/request'

export interface CategoryItem {
  id: number
  categoryName: string
  sortOrder: number
  createTime?: string
}

export const listCategories = () => get<CategoryItem[]>('/api/categories')

export const getCategory = (id: number) => get<CategoryItem>(`/api/categories/${id}`)

export const createCategory = (data: Pick<CategoryItem, 'categoryName' | 'sortOrder'>) =>
  post<CategoryItem>('/api/categories', data)

export const updateCategory = (id: number, data: Pick<CategoryItem, 'categoryName' | 'sortOrder'>) =>
  put<CategoryItem>(`/api/categories/${id}`, data)

export const deleteCategory = (id: number) => del(`/api/categories/${id}`)
