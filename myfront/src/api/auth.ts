import { post } from '@/utils/request'

export interface LoginPayload {
  username: string
  password: string
}

export interface RegisterPayload {
  username: string
  realName: string
  password: string
  phone?: string
}

export const loginApi = (data: LoginPayload) => {
  console.log('[API] loginApi 请求:', JSON.stringify(data))
  return post<{ token: string; user: any }>('/api/auth/login', data)
}

export const registerApi = (data: RegisterPayload) => {
  console.log('[API] registerApi 请求:', JSON.stringify(data))
  return post('/api/auth/register', data)
}
