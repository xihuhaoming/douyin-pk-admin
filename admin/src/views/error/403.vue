<template>
  <div class="error-page">
    <div class="error-card">
      <div class="error-code">403</div>
      <h1>没有访问权限</h1>
      <p>当前账号无权访问该页面，请联系管理员开通权限或返回首页。</p>
      <div class="error-actions">
        <el-button @click="goBack">返回上一页</el-button>
        <el-button type="primary" @click="goHome">回到首页</el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()

function goBack() {
  if (window.history.length > 1) {
    router.back()
    return
  }
  goHome()
}

function goHome() {
  router.replace(auth.isLoggedIn ? '/dashboard' : '/login')
}
</script>

<style lang="scss" scoped>
.error-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 24px;
  background: #f7f8fa;
}

.error-card {
  width: 100%;
  max-width: 420px;
  padding: 40px 36px;
  background: #ffffff;
  border: 1px solid #eceef2;
  border-radius: 16px;
  text-align: center;
}

.error-code {
  font-size: 64px;
  font-weight: 800;
  line-height: 1;
  letter-spacing: -2px;
  color: #1f2233;
}

h1 {
  margin: 18px 0 0;
  font-size: 20px;
  font-weight: 700;
  color: #111827;
}

p {
  margin: 10px 0 28px;
  font-size: 13px;
  line-height: 1.6;
  color: #8f8a86;
}

.error-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
}
</style>
