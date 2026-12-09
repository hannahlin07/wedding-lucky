<script setup>
import { ref, onMounted } from 'vue'
import { getHealthStatus } from '@/api/health'

const loading = ref(false)
const backendStatus = ref('UNKNOWN')
const databaseStatus = ref('UNKNOWN')
const errorMessage = ref('')
const lastChecked = ref('')

async function checkHealth() {
  if (loading.value) return

  loading.value = true
  errorMessage.value = ''
  backendStatus.value = 'UNKNOWN'
  databaseStatus.value = 'UNKNOWN'

  try {
    const data = await getHealthStatus()

    backendStatus.value = 'UP'
    databaseStatus.value = data.database ?? 'UNKNOWN'

    if (data.status !== 'UP') {
      errorMessage.value = '系統健康檢查未通過'
    }
  } catch (error) {
    const response = error.response

    if (response?.status === 503 && response.data?.application === 'wedding-lucky-api') {
      // 後端有回應，但健康檢查未通過
      backendStatus.value = 'UP'
      databaseStatus.value = response.data.database ?? 'UNKNOWN'

      errorMessage.value = '後端正常回應，但健康檢查未通過'
    } else {
      backendStatus.value = 'UNKNOWN'
      databaseStatus.value = 'UNKNOWN'

      errorMessage.value = '無法取得後端健康檢查結果'
    }
  } finally {
    lastChecked.value = new Date().toLocaleString('zh-TW')
    loading.value = false
  }
}

function getStatusText(status) {
  switch (status) {
    case 'UP':
      return '運作正常'
    case 'DOWN':
      return '服務異常'
    default:
      return '尚未確認'
  }
}

function getStatusClass(status) {
  switch (status) {
    case 'UP':
      return 'text-bg-success'
    case 'DOWN':
      return 'text-bg-danger'
    default:
      return 'text-bg-secondary'
  }
}

onMounted(checkHealth)
</script>

<template>
  <main class="health-page min-vh-100">
    <nav class="navbar bg-white border-bottom">
      <div class="container">
        <span class="navbar-brand fw-bold brand-color">
          <i class="bi bi-hearts me-2"></i>
          Wedding Lucky
        </span>

        <span class="text-secondary small"> System Status </span>
      </div>
    </nav>

    <div class="container py-5">
      <section class="text-center py-4 mb-4">
        <i class="bi bi-hearts display-3 brand-color"></i>

        <h1 class="fw-bold mt-3">Welcome to Wedding Lucky</h1>

        <p class="text-secondary">讓每一份祝福，成為婚禮的美好回憶。</p>
      </section>

      <div class="row g-4">
        <!-- Frontend -->
        <div class="col-12 col-md-4">
          <div class="card status-card h-100">
            <div class="card-body p-4">
              <i class="bi bi-window status-icon"></i>

              <h5 class="fw-bold mt-3">Frontend</h5>
              <p class="text-secondary">Vue 3 + Vite</p>

              <span class="badge text-bg-success"> 運作正常 </span>
            </div>
          </div>
        </div>

        <!-- Backend -->
        <div class="col-12 col-md-4">
          <div class="card status-card h-100">
            <div class="card-body p-4">
              <i class="bi bi-server status-icon"></i>

              <h5 class="fw-bold mt-3">Backend</h5>
              <p class="text-secondary">Spring Boot</p>

              <span class="badge" :class="getStatusClass(backendStatus)">
                {{ loading ? '檢查中' : getStatusText(backendStatus) }}
              </span>
            </div>
          </div>
        </div>

        <!-- Database -->
        <div class="col-12 col-md-4">
          <div class="card status-card h-100">
            <div class="card-body p-4">
              <i class="bi bi-database status-icon"></i>

              <h5 class="fw-bold mt-3">Database</h5>
              <p class="text-secondary">MySQL 8.4 LTS</p>

              <span class="badge" :class="getStatusClass(databaseStatus)">
                {{ loading ? '檢查中' : getStatusText(databaseStatus) }}
              </span>
            </div>
          </div>
        </div>
      </div>

      <div v-if="errorMessage" class="alert alert-warning mt-4" role="alert">
        <i class="bi bi-exclamation-triangle me-2"></i>
        {{ errorMessage }}
      </div>

      <section class="text-center mt-5">
        <button class="btn btn-check-health px-4 py-2" :disabled="loading" @click="checkHealth">
          <span v-if="loading" class="spinner-border spinner-border-sm me-2"></span>

          <i v-else class="bi bi-arrow-clockwise me-2"></i>

          {{ loading ? '檢查中...' : '重新檢查系統狀態' }}
        </button>

        <p v-if="lastChecked" class="text-secondary small mt-3">最後檢查時間：{{ lastChecked }}</p>
      </section>
    </div>
  </main>
</template>

<style scoped>
.health-page {
  background-color: #faf7f5;
  color: #44383b;
}

.brand-color {
  color: #b76e79;
}

.status-card {
  border: 1px solid #eee5e3;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgb(0 0 0 / 3%);
}

.status-icon {
  color: #b76e79;
  font-size: 2rem;
}

.btn-check-health {
  background-color: #b76e79;
  border-color: #b76e79;
  color: white;
}

.btn-check-health:hover {
  background-color: #a45d68;
  border-color: #a45d68;
  color: white;
}

.btn-check-health:disabled {
  background-color: #b76e79;
  border-color: #b76e79;
  color: white;
  opacity: 0.65;
}
</style>
