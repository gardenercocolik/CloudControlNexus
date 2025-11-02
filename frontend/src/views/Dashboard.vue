<template>
  <div class="dashboard">
    <div class="dashboard-header">
      <h1>Cloud Control Nexus</h1>
      <p>智能终端云控制平台</p>
    </div>

    <div class="dashboard-content">
      <div class="welcome-card">
        <h2>欢迎使用</h2>
        <p>系统运行正常，数据库连接成功，Redis缓存正常！</p>

        <div class="system-status">
          <div class="status-item">
            <div class="status-icon success">✓</div>
            <div class="status-info">
              <h3>数据库</h3>
              <p>PostgreSQL 15.14</p>
            </div>
          </div>

          <div class="status-item">
            <div class="status-icon success">✓</div>
            <div class="status-info">
              <h3>缓存</h3>
              <p>Redis 7.4.6</p>
            </div>
          </div>

          <div class="status-item">
            <div class="status-icon success">✓</div>
            <div class="status-info">
              <h3>后端API</h3>
              <p>Spring Boot 3.2.0</p>
            </div>
          </div>

          <div class="status-item">
            <div class="status-icon success">✓</div>
            <div class="status-info">
              <h3>前端应用</h3>
              <p>Vue 3 + TypeScript</p>
            </div>
          </div>
        </div>

        <div class="action-buttons">
          <el-button type="primary" @click="logout">
            退出登录
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const logout = () => {
  authStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.dashboard {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.dashboard-header {
  text-align: center;
  color: white;
  margin-bottom: 40px;
}

.dashboard-header h1 {
  font-size: 3rem;
  font-weight: 700;
  margin: 0;
  text-shadow: 0 2px 4px rgba(0,0,0,0.3);
}

.dashboard-header p {
  font-size: 1.2rem;
  opacity: 0.9;
  margin: 10px 0 0 0;
}

.dashboard-content {
  max-width: 800px;
  margin: 0 auto;
}

.welcome-card {
  background: white;
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 20px 40px rgba(0,0,0,0.1);
}

.welcome-card h2 {
  color: #333;
  font-size: 2rem;
  margin: 0 0 20px 0;
  text-align: center;
}

.welcome-card > p {
  color: #666;
  text-align: center;
  margin: 0 0 40px 0;
  font-size: 1.1rem;
}

.system-status {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 40px;
}

.status-item {
  display: flex;
  align-items: center;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 12px;
  border: 1px solid #e9ecef;
}

.status-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 1.2rem;
  margin-right: 15px;
}

.status-icon.success {
  background: #d4edda;
  color: #155724;
  border: 2px solid #c3e6cb;
}

.status-info h3 {
  margin: 0 0 5px 0;
  color: #333;
  font-size: 1.1rem;
}

.status-info p {
  margin: 0;
  color: #666;
  font-size: 0.9rem;
}

.action-buttons {
  text-align: center;
}

.action-buttons .el-button {
  padding: 12px 24px;
  font-size: 1.1rem;
  border-radius: 8px;
}
</style>

