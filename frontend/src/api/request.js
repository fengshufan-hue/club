import axios from 'axios'
import { Message } from 'element-ui'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000,
  withCredentials: true
})

// Request interceptor: attach CSRF token if available
request.interceptors.request.use(
  config => {
    // Get CSRF token from cookie if present
    const csrfCookie = document.cookie.match(/XSRF-TOKEN=([^;]+)/)
    if (csrfCookie) {
      config.headers['X-XSRF-TOKEN'] = decodeURIComponent(csrfCookie[1])
    }
    return config
  },
  error => Promise.reject(error)
)

// Response interceptor: handle auth errors and standardized responses
request.interceptors.response.use(
  response => {
    const res = response.data

    // Handle standardized Result responses
    if (res.code !== undefined) {
      if (res.code === 401) {
        Message.error(res.msg || '登录已过期，请重新登录')
        localStorage.removeItem('userInfo')
        router.push('/login')
        return Promise.reject(new Error(res.msg))
      }
      if (res.code === 403) {
        Message.error(res.msg || '无权操作')
        return Promise.reject(new Error(res.msg))
      }
      if (res.code !== 200) {
        Message.error(res.msg || '操作失败')
        return Promise.reject(new Error(res.msg))
      }
    }

    return res
  },
  error => {
    if (error.response) {
      const status = error.response.status
      switch (status) {
        case 401:
          Message.error('登录已过期，请重新登录')
          localStorage.removeItem('userInfo')
          router.push('/login')
          break
        case 403:
          Message.error('无权操作')
          break
        case 404:
          Message.error('接口不存在')
          break
        case 500:
          Message.error('服务器错误')
          break
        default:
          Message.error(error.response.data?.msg || '请求失败')
      }
    } else {
      Message.error('网络异常，请检查网络连接')
    }
    return Promise.reject(error)
  }
)

export default request
