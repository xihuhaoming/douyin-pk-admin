<template>
  <div class="page">
    <div class="page-head">
      <div>
        <div class="title-row">
          <h1>系统设置</h1>
          <span class="status-dot" />
          <span class="status-text">配置已同步</span>
        </div>
        <p class="page-sub">商户资料、打印模板与通知偏好</p>
      </div>
      <el-button type="primary" :loading="saving" @click="handleSave">
        保存设置
      </el-button>
    </div>

    <div class="settings-grid">
      <section class="card">
        <header class="card-head">
          <h2>商户资料</h2>
          <p>展示在送货单与对账单抬头</p>
        </header>

        <el-form :model="profile" label-position="top" class="form">
          <el-form-item label="商户名称">
            <el-input v-model="profile.name" placeholder="请输入商户名称" />
          </el-form-item>
          <el-form-item label="联系人">
            <el-input v-model="profile.contact" placeholder="请输入联系人" />
          </el-form-item>
          <el-form-item label="联系电话">
            <el-input v-model="profile.phone" placeholder="请输入联系电话" />
          </el-form-item>
          <el-form-item label="门店地址">
            <el-input
              v-model="profile.address"
              type="textarea"
              :rows="2"
              placeholder="请输入门店地址"
            />
          </el-form-item>
        </el-form>
      </section>

      <section class="card">
        <header class="card-head">
          <h2>打印设置</h2>
          <p>送货单与拣货小票的默认模板</p>
        </header>

        <el-form :model="printSetting" label-position="top" class="form">
          <el-form-item label="默认打印模板">
            <el-radio-group v-model="printSetting.template">
              <el-radio-button label="A4 送货单" value="A4 送货单" />
              <el-radio-button label="58mm 小票" value="58mm 小票" />
              <el-radio-button label="80mm 小票" value="80mm 小票" />
            </el-radio-group>
          </el-form-item>

          <div class="switch-row">
            <div>
              <div class="switch-label">打印商品单价</div>
              <div class="switch-desc">送货单是否展示单价与金额</div>
            </div>
            <el-switch v-model="printSetting.showPrice" />
          </div>

          <div class="switch-row">
            <div>
              <div class="switch-label">自动打印</div>
              <div class="switch-desc">订单确认后自动生成打印任务</div>
            </div>
            <el-switch v-model="printSetting.autoPrint" />
          </div>

          <div class="switch-row">
            <div>
              <div class="switch-label">打印份数</div>
              <div class="switch-desc">默认每单打印几份送货单</div>
            </div>
            <el-input-number
              v-model="printSetting.copies"
              :min="1"
              :max="5"
              size="small"
            />
          </div>
        </el-form>
      </section>

      <section class="card">
        <header class="card-head">
          <h2>通知提醒</h2>
          <p>关键节点的消息推送方式</p>
        </header>

        <div class="switch-list">
          <div v-for="item in notifyItems" :key="item.key" class="switch-row">
            <div>
              <div class="switch-label">{{ item.label }}</div>
              <div class="switch-desc">{{ item.desc }}</div>
            </div>
            <el-switch v-model="notify[item.key]" />
          </div>
        </div>
      </section>

      <section class="card">
        <header class="card-head">
          <h2>账号安全</h2>
          <p>当前登录账号与登录状态</p>
        </header>

        <div class="account">
          <span class="account-avatar">A</span>
          <div class="account-info">
            <div class="account-name">{{ auth.user?.displayName || '管理员' }}</div>
            <div class="account-meta">
              {{ auth.user?.merchantName || '平台运营中心' }} ·
              {{ auth.user?.role || '超级管理员' }}
            </div>
          </div>
        </div>

        <div class="account-actions">
          <el-button plain @click="handleResetPassword">修改密码</el-button>
          <el-button plain type="danger" @click="handleLogout">退出登录</el-button>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()

const saving = ref(false)

const profile = reactive({
  name: '宏发建材经营部',
  contact: '陈宏发',
  phone: '138 0000 8899',
  address: '建材市场 A 区 12 号',
})

const printSetting = reactive({
  template: 'A4 送货单',
  showPrice: true,
  autoPrint: false,
  copies: 2,
})

const notify = reactive<Record<string, boolean>>({
  newOrder: true,
  delivered: true,
  lowStock: true,
  dailyReport: false,
})

const notifyItems = [
  { key: 'newOrder', label: '新订单提醒', desc: '有新订单生成时通知商家' },
  { key: 'delivered', label: '送达回执', desc: '配送员确认送达后通知商家' },
  { key: 'lowStock', label: '库存预警', desc: '库存低于预警线时提醒' },
  { key: 'dailyReport', label: '每日汇总', desc: '每天 20:00 推送经营日报' },
]

async function handleSave() {
  saving.value = true
  await new Promise((resolve) => setTimeout(resolve, 400))
  saving.value = false
  ElMessage.success('设置已保存')
}

async function handleResetPassword() {
  try {
    await ElMessageBox.confirm(
      '演示环境暂不支持修改密码，后续接入后端鉴权后开放。',
      '修改密码',
      { confirmButtonText: '知道了', showCancelButton: false, type: 'info' }
    )
  } catch {
    // 用户关闭弹窗
  }
}

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定退出当前账号吗？', '退出登录', {
      confirmButtonText: '退出',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch {
    return
  }
  auth.logout()
  router.replace('/login')
}
</script>

<style lang="scss" scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.page-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
}

.title-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 800;
  letter-spacing: -0.6px;
  color: #111827;
}

.status-dot {
  width: 7px;
  height: 7px;
  background: #22c55e;
  border-radius: 50%;
  box-shadow: 0 0 0 3px #dcfce7;
}

.status-text {
  font-size: 12px;
  color: #16a34a;
}

.page-sub {
  margin: 8px 0 0;
  font-size: 13px;
  color: #8f8a86;
}

.settings-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  align-items: start;
}

.card {
  padding: 20px;
  background: #ffffff;
  border: 1px solid #eceef2;
  border-radius: 12px;
}

.card-head {
  margin-bottom: 18px;
}

.card-head h2 {
  margin: 0;
  font-size: 15px;
  font-weight: 700;
  color: #111827;
}

.card-head p {
  margin: 6px 0 0;
  font-size: 12px;
  color: #8f8a86;
}

.form :deep(.el-form-item) {
  margin-bottom: 16px;
}

.form :deep(.el-form-item__label) {
  padding-bottom: 6px;
  font-size: 12px;
  color: #6b7280;
}

.switch-list {
  display: flex;
  flex-direction: column;
}

.switch-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 12px 0;
  border-bottom: 1px solid #f2f3f5;
}

.switch-row:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.switch-row:first-child {
  padding-top: 0;
}

.switch-label {
  font-size: 13px;
  font-weight: 500;
  color: #111827;
}

.switch-desc {
  margin-top: 4px;
  font-size: 12px;
  color: #9ca3af;
}

.account {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  background: #fafafa;
  border: 1px solid #f0f1f3;
  border-radius: 10px;
}

.account-avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  background: #1f2233;
  color: #ffd9d1;
  border-radius: 50%;
  font-size: 15px;
  font-weight: 700;
}

.account-name {
  font-size: 14px;
  font-weight: 600;
  color: #111827;
}

.account-meta {
  margin-top: 4px;
  font-size: 12px;
  color: #8f8a86;
}

.account-actions {
  display: flex;
  gap: 10px;
  margin-top: 16px;
}

@media (max-width: 1024px) {
  .settings-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .page-head {
    flex-direction: column;
    align-items: stretch;
  }

  .account-actions {
    flex-direction: column;
  }
}
</style>
