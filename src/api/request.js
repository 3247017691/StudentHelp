import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const createService = (timeout, { errorPrefix = '', silent = false } = {}) => {
  const instance = axios.create({
    baseURL: import.meta.env.VITE_API_BASE_URL,
    timeout
  })

  instance.interceptors.request.use((config) => {
    const token = localStorage.getItem('token')
    if (token) config.headers.Authorization = `Bearer ${token}`
    return config
  })

  const handleResponseData = (data) => {
    if (data.code !== 200) {
      if (!silent) ElMessage.error(data.message || '请求失败')
      return Promise.reject(new Error(data.message || '请求失败'))
    }
    return data
  }

  instance.interceptors.response.use(
    (response) => handleResponseData(response.data),
    (error) => {
      const status = error.response?.status ?? error.response?.data?.code
      if (status === 401) {
        const clearAuth = () => {
          localStorage.removeItem('token')
          localStorage.removeItem('userInfo')
        }
        clearAuth()
        if (!silent) ElMessage.error('登录已过期，请重新登录')
        router.push('/login')
      } else if (error.code === 'ECONNABORTED') {
        if (!silent) ElMessage.error(errorPrefix + '请求超时，请稍后重试')
      } else {
        if (!silent) {
          ElMessage.error(error.response?.data?.message ?? error.message ?? '网络异常')
        }
      }
      return Promise.reject(error)
    }
  )

  return instance
}

const service = createService(15000)
const longTimeoutService = createService(120000, { errorPrefix: 'AI 分析' })

export { longTimeoutService }
export default service