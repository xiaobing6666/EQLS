import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const service = axios.create({
  baseURL: '/api',
  timeout: 10000
})

service.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers['Authorization'] = `Bearer ${token}`
  return config
})

service.interceptors.response.use(
  res => {
    const data = res.data
    if (data.code === 200) return data.data
    ElMessage.error(data.msg || '请求失败')
    return Promise.reject(data.msg)
  },
  err => {
    if (err.response?.status === 401 || err.response?.status === 403) {
      localStorage.clear()
      router.push('/login')
    }
    ElMessage.error(err.response?.data?.msg || '网络错误')
    return Promise.reject(err)
  }
)

export default service
