import http from './http'

/**
 * 取得系統健康檢查狀態
 */
export async function getHealthStatus() {
  const response = await http.get('/health')

  return response.data
}
