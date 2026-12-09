import axios from 'axios'

const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',

  timeout: Number(import.meta.env.VITE_API_TIMEOUT || 10000),

  headers: {
    Accept: 'application/json',
  },
})

// Request Interceptor
http.interceptors.request.use(
  (config) => {
    // 未來在這裡統一加入 JWT Token
    return config
  },
  (error) => {
    return Promise.reject(error)
  },
)

// Response Interceptor
http.interceptors.response.use(
  (response) => {
    return response
  },
  (error) => {
    if (import.meta.env.DEV) {
      console.error('[API Error]', error.response?.status, error.message)
    }

    return Promise.reject(error)
  },
)

export default http
