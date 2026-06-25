import type { AxiosInstance, AxiosRequestConfig, AxiosResponse } from 'axios'
import axios from 'axios'
import { useUserStore } from '@/stores/user'
import { showMessage } from '@/utils/message'

type ApiEnvelope<T> = {
  code: number
  data: T
  message?: string
}

const request: AxiosInstance = axios.create({
  baseURL: '/',
  timeout: 20000,
})

request.interceptors.request.use((config) => {
  const userStore = useUserStore()
  const token = userStore.token
  if (token) {
    config.headers = config.headers ?? {}
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  (response: AxiosResponse<ApiEnvelope<unknown>>) => {
    const data = response.data
    if (data.code !== 200) {
      showMessage(data.message || '请求失败', 'error')
      if (data.code === 401) {
        useUserStore().clearToken()
        window.location.href = '/#/login'
      }
      return Promise.reject(new Error(data.message || '请求失败'))
    }
    return response
  },
  (error) => {
    const message = error?.response?.data?.message || error.message || '网络异常，请稍后重试'
    showMessage(message, 'error')
    if (error?.response?.status === 401) {
      useUserStore().clearToken()
      window.location.href = '/#/login'
    }
    return Promise.reject(error)
  }
)

export function get<T = unknown>(url: string, config?: AxiosRequestConfig): Promise<T> {
  return request.get<ApiEnvelope<T>>(url, config).then((res) => res.data.data)
}

export function post<T = unknown>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<T> {
  return request.post<ApiEnvelope<T>>(url, data, config).then((res) => res.data.data)
}

export function put<T = unknown>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<T> {
  return request.put<ApiEnvelope<T>>(url, data, config).then((res) => res.data.data)
}

export function del<T = unknown>(url: string, config?: AxiosRequestConfig): Promise<T> {
  return request.delete<ApiEnvelope<T>>(url, config).then((res) => res.data.data)
}

export default request
