<template>
  <div class="login-page">
    <section class="brand-panel">
      <div class="brand-top">
        <div class="brand-mark">P</div>
        <div class="brand-name">PeiSong</div>
      </div>

      <div class="brand-copy">
        <h1>建材进销存<br />管理后台</h1>
        <p>多商户 · 开单 · 库存 · 配送，一套系统管清楚。</p>
      </div>

      <div class="mascot">🐶</div>
      <div class="brand-footer">© 2026 PeiSong</div>
    </section>

    <section class="form-panel">
      <div class="form-card">
        <div class="form-head">
          <h2>登录管理后台</h2>
          <p>使用管理员账号进入工作台</p>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          @submit.prevent
        >
          <el-form-item label="账号" prop="username">
            <el-input v-model="form.username" placeholder="请输入账号" size="large" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              show-password
              placeholder="请输入密码"
              size="large"
              @keyup.enter="handleLogin"
            />
          </el-form-item>

          <el-button
            type="primary"
            size="large"
            class="submit-btn"
            :loading="loading"
            @click="handleLogin"
          >
            登录
          </el-button>
        </el-form>

        <div class="demo-hint">
          演示账号：<strong>admin</strong> / <strong>123456</strong>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: 'admin',
  password: '123456',
})

const rules: FormRules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

async function handleLogin() {
  if (!formRef.value) return

  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await auth.login(form)
    ElMessage.success('登录成功')

    const redirect =
      typeof route.query.redirect === 'string' &&
      route.query.redirect.startsWith('/')
        ? route.query.redirect
        : '/'

    router.replace(redirect)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  display: flex;
  min-height: 100vh;
  background: #f7f8fa;
}

.brand-panel {
  position: relative;
  display: flex;
  flex-direction: column;
  width: 46%;
  max-width: 620px;
  padding: 48px 56px;
  overflow: hidden;
  background: linear-gradient(160deg, #ff5f5b 0%, #ff8a7a 55%, #ffd9d1 100%);
  color: #fff9f3;
}

.brand-top {
  display: flex;
  align-items: center;
  gap: 10px;
}

.brand-mark {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  background: #1f2233;
  color: #ffd9d1;
  border-radius: 9px;
  font-weight: 800;
}

.brand-name {
  font-size: 22px;
  font-weight: 800;
  letter-spacing: -0.4px;
}

.brand-copy {
  margin-top: 18vh;
}

.brand-copy h1 {
  margin: 0;
  font-size: 48px;
  line-height: 1.12;
  letter-spacing: -1.5px;
}

.brand-copy p {
  max-width: 360px;
  margin-top: 18px;
  font-size: 15px;
  line-height: 1.7;
  opacity: 0.82;
}

.mascot {
  position: absolute;
  right: 40px;
  bottom: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 220px;
  height: 220px;
  background: rgba(255, 249, 243, 0.18);
  border: 1px solid rgba(255, 255, 255, 0.28);
  border-radius: 50%;
  font-size: 120px;
  backdrop-filter: blur(4px);
}

.brand-footer {
  margin-top: auto;
  font-size: 12px;
  opacity: 0.7;
}

.form-panel {
  display: flex;
  flex: 1;
  align-items: center;
  justify-content: center;
  padding: 48px 24px;
}

.form-card {
  width: 100%;
  max-width: 380px;
}

.form-head h2 {
  margin: 0;
  font-size: 28px;
  font-weight: 800;
  letter-spacing: -0.5px;
  color: #111827;
}

.form-head p {
  margin: 8px 0 32px;
  font-size: 14px;
  color: #8f8a86;
}

.submit-btn {
  width: 100%;
  height: 46px;
  margin-top: 8px;
  font-weight: 600;
}

.demo-hint {
  margin-top: 20px;
  padding: 12px 14px;
  background: #fff9f3;
  border: 1px solid #f0e6dc;
  border-radius: 10px;
  font-size: 12px;
  color: #8f8a86;
}

.demo-hint strong {
  color: #1f2233;
}

@media (max-width: 900px) {
  .brand-panel {
    display: none;
  }

  .form-panel {
    padding: 24px;
  }
}
</style>
