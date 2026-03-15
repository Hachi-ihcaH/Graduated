import axios from 'axios'
import { getToken } from './auth'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use(config => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  res => res.data,
  err => {
    const msg = err.response?.data?.message || err.message || '请求失败'
    if (err.response?.status === 401) {
      router.push('/login')
    } else if (err.response?.status === 403) {
      ElMessage.error('无权限')
    } else {
      ElMessage.error(msg)
    }
    return Promise.reject(err)
  }
)

export default request
