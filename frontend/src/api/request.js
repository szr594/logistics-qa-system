import axios from 'axios'
import { useUserStore } from '../store/user'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({ baseURL: '/api', timeout: 30000 })

function requestInterceptor(config) {
  const userStore = useUserStore()
  if (userStore.token) {
    config.headers.Authorization = `Bearer ${userStore.token}`
  }
  return config
}

function responseInterceptor(response) {
  const res = response.data
  if (res.code !== 200) {
    ElMessage.error(res.message || '请求失败')
    if (res.code === 401) {
      const userStore = useUserStore()
      userStore.logout()
      router.push('/login')
    }
    return Promise.reject(new Error(res.message || '请求失败'))
  }
  return res
}

function errorInterceptor(error) {
  if (error.response && error.response.status === 401) {
    const userStore = useUserStore()
    userStore.logout()
    router.push('/login')
  }
  ElMessage.error(error.message || '网络异常')
  return Promise.reject(error)
}

request.interceptors.request.use(requestInterceptor)
request.interceptors.response.use(responseInterceptor, errorInterceptor)

export default request
