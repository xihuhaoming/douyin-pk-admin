<template>
  <div class="page">
    <div class="page-head">
      <h1>积分补发</h1>
      <p class="sub">先查余额与流水，再按 requestId 幂等补发；重复提交不会重复入账。</p>
    </div>

    <section class="card">
      <div class="row">
        <el-input v-model="userId" placeholder="观众 openid" style="width: 260px" />
        <el-button type="primary" :loading="loading" @click="query">查询</el-button>
        <div v-if="account.exists !== false" class="balance">
          当前余额：<strong>{{ account.balance }}</strong>
        </div>
      </div>

      <el-table :data="history" style="width: 100%" max-height="320">
        <el-table-column prop="created_at" label="时间" min-width="165">
          <template #default="{ row }">{{ formatTime(row.created_at) }}</template>
        </el-table-column>
        <el-table-column prop="delta" label="变动" width="100" />
        <el-table-column prop="balance_after" label="变动后" width="110" />
        <el-table-column prop="source" label="来源" width="100" />
        <el-table-column prop="reason" label="原因" min-width="160" />
        <el-table-column prop="operator" label="操作人" min-width="110" />
      </el-table>
    </section>

    <section class="card">
      <h2>补发积分</h2>
      <el-form :model="form" label-width="100px" style="max-width: 620px">
        <el-form-item label="观众 openid"><el-input v-model="form.user_id" /></el-form-item>
        <el-form-item label="积分变动">
          <el-input-number v-model="form.delta" :step="1" style="width: 200px" />
          <span class="hint">负数表示扣回</span>
        </el-form-item>
        <el-form-item label="幂等键">
          <el-input v-model="form.request_id" placeholder="例如：补发-20261214-u1-1" />
        </el-form-item>
        <el-form-item label="原因"><el-input v-model="form.reason" placeholder="例如：礼物丢失补发" /></el-form-item>
        <el-form-item label="主播 openid"><el-input v-model="form.anchor" /></el-form-item>
        <el-form-item label="操作人"><el-input v-model="form.operator" placeholder="运营账号" /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submit">确认补发</el-button>
        </el-form-item>
      </el-form>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '@/api'
import { formatTime } from '@/utils/time'

const route = useRoute()
const userId = ref('')
const loading = ref(false)
const submitting = ref(false)
const account = ref<Record<string, unknown>>({})
const history = ref<Record<string, unknown>[]>([])

const form = reactive({
  user_id: '',
  delta: 0,
  request_id: '',
  reason: '',
  anchor: '',
  operator: '',
  nickname: '',
})

async function query() {
  if (!userId.value.trim()) return
  loading.value = true
  try {
    account.value = await api.pointAccount(userId.value.trim())
    history.value = await api.pointHistory(userId.value.trim())
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '查询失败')
  } finally {
    loading.value = false
  }
}

async function submit() {
  if (!form.user_id.trim() || !form.request_id.trim() || form.delta === 0) {
    ElMessage.warning('openid、幂等键和积分变动必填')
    return
  }
  submitting.value = true
  try {
    const result = await api.adjustPoints(form)
    if (result.duplicate) {
      ElMessage.warning('该幂等键已处理，未重复入账')
    } else {
      ElMessage.success(`补发成功，当前余额 ${result.balance}`)
    }
    userId.value = form.user_id
    await query()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '补发失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  const uid = route.query.user_id
  if (typeof uid === 'string' && uid) {
    form.user_id = uid
    userId.value = uid
    query()
  }
})
</script>

<style scoped>
.page { display: flex; flex-direction: column; gap: 20px; }
h1 { margin: 0; font-size: 24px; font-weight: 800; color: #111827; }
h2 { margin: 0 0 18px; font-size: 15px; font-weight: 700; color: #111827; }
.sub { margin: 8px 0 0; font-size: 13px; color: #8f8a86; }
.row { display: flex; align-items: center; gap: 12px; margin-bottom: 18px; }
.balance { margin-left: 12px; color: #6b7280; font-size: 14px; }
.balance strong { color: #111827; font-size: 18px; }
.hint { margin-left: 10px; font-size: 12px; color: #9ca3af; }
.card { padding: 20px; background: #fff; border: 1px solid #eceef2; border-radius: 12px; }
</style>
