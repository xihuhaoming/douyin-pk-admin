<template>
  <div class="login-page">
    <section class="brand-panel">
      <div class="brand-top">
        <div class="brand-mark">古</div>
        <div class="brand-name">古墓夺宝</div>
      </div>

      <div class="brand-copy">
        <h1>直播互动<br />运营后台</h1>
        <p>对局数据、观众资料、积分补发与礼物补录，一套系统查清楚。</p>
      </div>

      <div class="mascot">🏺</div>
      <div class="brand-footer">© 2026 古墓夺宝</div>
    </section>

    <section class="form-panel">
      <div class="form-card">
        <div class="form-head">
          <h2>登录管理后台</h2>
          <p>输入后台访问 Token（PK_ADMIN_TOKEN）</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
          <el-form-item label="访问 Token" prop="token">
            <el-input
              v-model="form.token"
              type="password"
              show-password
              placeholder="请输入后台 Token"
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
          Token 由后端环境变量 <strong>PK_ADMIN_TOKEN</strong> 配置；未配置时后台接口全部拒绝。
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

const form = reactive({ token: '' })

const rules: FormRules = {
  token: [{ required: true, message: '请输入 Token', trigger: 'blur' }],
}

async function handleLogin() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await auth.login(form.token)
    ElMessage.success('登录成功')
    const redirect =
      typeof route.query.redirect === 'string' && route.query.redirect.startsWith('/')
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
  background: linear-gradient(160deg, #2b1d16 0%, #6b3f2a 55%, #c08b52 100%);
  color: #fff6e8;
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
  background: #fff6e8;
  color: #2b1d16;
  border-radius: 9px;
  font-weight: 800;
}

.brand-name {
  font-size: 22px;
  font-weight: 800;
}

.brand-copy {
  margin-top: 18vh;
}

.brand-copy h1 {
  margin: 0;
  font-size: 48px;
  line-height: 1.12;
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
  background: rgba(255, 246, 232, 0.14);
  border: 1px solid rgba(255, 246, 232, 0.24);
  border-radius: 50%;
  font-size: 110px;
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
}
</style>
