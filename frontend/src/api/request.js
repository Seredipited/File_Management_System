import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 60000
})

// 分片上传专用 axios 实例：更长超时，不弹错误消息（由调用方处理重试）
const chunkRequest = axios.create({
  baseURL: '/api',
  timeout: 120000 // 2分钟，应对慢速网络下 5MB 分片上传
})

// ============ 通用请求拦截器 ============
function authInterceptor(config) {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers['Authorization'] = `Bearer ${token}`
  }
  return config
}

request.interceptors.request.use(authInterceptor, error => Promise.reject(error))
chunkRequest.interceptors.request.use(authInterceptor, error => Promise.reject(error))

// ============ 通用响应拦截器 ============
function responseSuccessInterceptor(response) {
  const res = response.data
  if (!res || res.code === undefined) {
    return res
  }
  if (res.code !== 200) {
    if (res.code === 2005) {
      ElMessage.success(res.message || '秒传成功')
      return res
    }
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  }
  return res
}

function responseErrorInterceptor(error) {
  if (error.response?.status === 401) {
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    window.location.href = '/login'
    return Promise.reject(error)
  }
  const data = error.response?.data
  if (data && data.message) {
    ElMessage.error(data.message)
  } else if (error.code === 'ECONNABORTED') {
    ElMessage.error('请求超时，请稍后重试')
  } else if (error.message === 'Network Error') {
    ElMessage.error('网络连接失败，请检查后端服务是否启动')
  } else {
    ElMessage.error(error.message || '网络错误')
  }
  return Promise.reject(error)
}

// 分片上传专用响应拦截器：不弹全局错误消息（由调用方处理重试）
function chunkResponseSuccessInterceptor(response) {
  const res = response.data
  if (!res || res.code === undefined) {
    return res
  }
  if (res.code !== 200) {
    return Promise.reject(new Error(res.message || '分片上传失败'))
  }
  return res
}

function chunkResponseErrorInterceptor(error) {
  // 分片上传错误不弹全局消息，由调用方处理
  if (error.response?.status === 401) {
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    window.location.href = '/login'
  }
  return Promise.reject(error)
}

request.interceptors.response.use(responseSuccessInterceptor, responseErrorInterceptor)
chunkRequest.interceptors.response.use(chunkResponseSuccessInterceptor, chunkResponseErrorInterceptor)

export default request
export { chunkRequest }
