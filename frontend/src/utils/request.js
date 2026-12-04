import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

request.interceptors.response.use(
  res => {
    const data = res.data
    if (data.code === 200) return data.data
    ElMessage.error(data.message || '请求失败')
    if (data.code === 401) {
      localStorage.removeItem('token')
      router.push('/login')
    }
    return Promise.reject(new Error(data.message))
  },
  err => {
    if (err.response?.status === 403) ElMessage.error('403 无权限访问')
    else ElMessage.error(err.message || '网络异常')
    return Promise.reject(err)
  }
)

export default request
