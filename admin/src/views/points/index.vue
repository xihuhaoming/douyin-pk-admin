<template>
  <div class="page">
    <div class="page-head">
      <h1>积分补发</h1>
      <p class="sub">输入观众 openid 查询余额与流水，填写积分变动即可补发；幂等键自动生成。</p>
    </div>

    <section class="card">
      <div class="row">
        <el-input v-model="userId" placeholder="观众 openid" style="width: 260px" @keyup.enter="query" />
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
        <el-form-item label="观众 openid">
          <el-input v-model="form.user_id" placeholder="粘贴观众 openid" @blur="fillNickname" />
        </el-form-item>
        <el-form-item label="积分变动">
          <el-input-number v-model="form.delta" :step="1" style="width: 200px" />
          <span class="hint">正数补发，负数扣回</span>
        </el-form-item>
        <el-form-item label="观众昵称">
          <el-input v-model="form.nickname" readonly placeholder="输入观众 openid 后自动带出" />
        </el-form-item>
        <el-form-item label="原因">
          <el-input v-model="form.reason" placeholder="例如：礼物丢失补发（选填）" />
        </el-form-item>
        <el-form-item label="操作人">
          <el-input v-model="form.operator" placeholder="运营账号（选填）" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submit">确认补发</el-button>
          <span class="hint">幂等键由系统自动生成，无需填写主播 openid</span>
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

function newRequestId() {
  return `admin-${Date.now()}-${Math.random().toString(36).slice(2, 10)}`
}

async function fetchViewerNickname(uid: string): Promise<string> {
  try {
    const viewer = await api.viewerDetail(uid)
    return String(viewer.nickname || '').trim()
  } catch {
    try {
      const acc = await api.pointAccount(uid)
      return String(acc.nickname || '').trim()
    } catch {
      return ''
    }
  }
}

async function fillNickname() {
  const uid = form.user_id.trim()
  form.user_id = uid
  if (!uid) {
    form.nickname = ''
    return
  }
  form.nickname = await fetchViewerNickname(uid)
}

async function query() {
  if (!userId.value.trim()) {
    ElMessage.warning('请输入观众 openid')
    return
  }
  const uid = userId.value.trim()
  form.user_id = uid
  loading.value = true
  try {
    account.value = await api.pointAccount(uid)
    history.value = await api.pointHistory(uid)
    await fillNickname()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '查询失败')
  } finally {
    loading.value = false
  }
}

async function submit() {
  const uid = form.user_id.trim()
  if (!uid || form.delta === 0) {
    ElMessage.warning('请填写观众 openid 和积分变动')
    return
  }
  form.user_id = uid
  form.anchor = ''
  if (!form.request_id) form.request_id = newRequestId()
  submitting.value = true
  try {
    const result = await api.adjustPoints(form)
    if (result.duplicate) {
      ElMessage.warning('本次补发已处理，未重复入账')
    } else {
      ElMessage.success(`补发成功，当前余额 ${result.balance}`)
    }
    form.request_id = ''
    userId.value = uid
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
