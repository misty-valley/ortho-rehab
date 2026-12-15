import axios from 'axios'

const request = axios.create({ baseURL: '/api', timeout: 10000 })

// 请求拦截：统一注入 Token
request.interceptors.request.use((cfg) => {
  const token = localStorage.getItem('token')
  if (token) cfg.headers.Authorization = 'Bearer ' + token
  return cfg
})

// 响应拦截：解包统一响应结构；401 时清除凭证并跳转登录
request.interceptors.response.use(
  (res) => res.data,
  (err) => {
    if (err.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      localStorage.removeItem('realName')
      location.href = '/login'
    }
    return Promise.reject(err)
  }
)

const failMsg = (err) => err.response?.data?.message || err.message || '请求失败'

export { failMsg }

// ---- 认证 ----
export const login = (data) => request.post('/auth/login', data)
export const register = (data) => request.post('/auth/register', data)

// ---- 患者档案 ----
export const getPatients = (params) => request.get('/patient/list', { params })
export const addPatient = (data) => request.post('/patient', data)

// ---- 康复计划 ----
export const getPlans = (params) => request.get('/plan/list', { params })
export const addPlan = (data) => request.post('/plan', data)
export const setPlanStatus = (id, status) => request.put(`/plan/${id}/status`, null, { params: { status } })

// ---- 训练打卡 ----
export const getRecords = (params) => request.get('/record/list', { params })
export const addRecord = (data) => request.post('/record', data)

// ---- 统计看板 ----
export const getStatsOverview = () => request.get('/stats/overview')
export const getStatsTrend = (days = 14) => request.get('/stats/trend', { params: { days } })

// ---- 留言 ----
export const getMessages = (params) => request.get('/message/list', { params })
export const addMessage = (data) => request.post('/message', data)
export const replyMessage = (id, data) => request.post(`/message/${id}/reply`, data)

// ---- 预警 ----
export const getWarnings = (params) => request.get('/warning/list', { params })
export const handleWarning = (id) => request.post(`/warning/${id}/handle`)

// ---- 管理员 ----
export const getUsers = (params) => request.get('/admin/users', { params })
export const setUserStatus = (id, status) => request.post(`/admin/users/${id}/status`, null, { params: { status } })
export const getLogs = (params) => request.get('/admin/logs', { params })
