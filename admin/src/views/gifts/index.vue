<template>
  <div class="page">
    <div class="page-head">
      <h1>礼物补录与对账</h1>
      <p class="sub">补录按 msg_id 幂等，同时写数据库和局内 Redis 榜单；对账可先确认哪边缺数据。</p>
    </div>

    <section class="card">
      <h2>对账：数据库 vs 局内 Redis</h2>
      <div class="row">
        <el-input v-model="check.anchor" placeholder="主播 openid" style="width: 240px" />
        <el-input v-model="check.openid" placeholder="观众 openid" style="width: 240px" />
        <el-button :loading="checking" @click="doCheck">对账</el-button>
      </div>
      <div v-if="reconcile" class="reconcile">
        <span>DB 累计分：<strong>{{ reconcile.db_score }}</strong></span>
        <span>Redis 局内分：<strong>{{ reconcile.redis_score }}</strong></span>
        <span>差额：<strong :class="{ warn: Math.abs(Number(reconcile.diff)) > 0 }">{{ reconcile.diff }}</strong></span>
        <span>当前积分池：<strong>{{ reconcile.pool ?? '-' }}</strong></span>
      </div>
    </section>

    <section class="card">
      <h2>补录一条丢失的礼物</h2>
      <el-form :model="form" label-width="110px" style="max-width: 680px">
        <el-form-item label="msg_id"><el-input v-model="form.msg_id" placeholder="抖音礼物消息 ID，必填且唯一" /></el-form-item>
        <el-form-item label="观众 openid"><el-input v-model="form.openid" /></el-form-item>
        <el-form-item label="主播 openid"><el-input v-model="form.anchor" /></el-form-item>
        <el-form-item label="房间 ID"><el-input v-model="form.room_id" /></el-form-item>
        <el-form-item label="礼物名称"><el-input v-model="form.gift_name" placeholder="例如：仙女棒" /></el-form-item>
        <el-form-item label="数量"><el-input-number v-model="form.gift_count" :min="1" /></el-form-item>
        <el-form-item label="礼物金额"><el-input-number v-model="form.gift_value" :min="0" /></el-form-item>
        <el-form-item label="礼物积分"><el-input-number v-model="form.gift_score" :min="0" /></el-form-item>
        <el-form-item label="阵营">
          <el-select v-model="form.team" style="width: 160px">
            <el-option label="红方" value="red">
              <span class="text-red-side">红方</span>
            </el-option>
            <el-option label="蓝方" value="blue">
              <span class="text-blue-side">蓝方</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="补录原因"><el-input v-model="form.reason" placeholder="例如：平台回调丢失" /></el-form-item>
        <el-form-item label="操作人"><el-input v-model="form.operator" /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submit">确认补录</el-button>
        </el-form-item>
      </el-form>
    </section>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '@/api'

const checking = ref(false)
const submitting = ref(false)
const reconcile = ref<Record<string, unknown> | null>(null)
const check = reactive({ anchor: '', openid: '' })

const form = reactive({
  msg_id: '',
  openid: '',
  anchor: '',
  room_id: '',
  gift_name: '',
  gift_count: 1,
  gift_value: 0,
  gift_score: 0,
  team: 'red',
  reason: '',
  operator: '',
  nickname: '',
})

async function doCheck() {
  if (!check.openid.trim()) {
    ElMessage.warning('请填写观众 openid')
    return
  }
  checking.value = true
  try {
    reconcile.value = await api.reconcile(check.anchor, check.openid)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '对账失败')
  } finally {
    checking.value = false
  }
}

async function submit() {
  if (!form.msg_id.trim() || !form.openid.trim()) {
    ElMessage.warning('msg_id 和观众 openid 必填')
    return
  }
  submitting.value = true
  try {
    const result = await api.repairGift(form)
    if (result.duplicate) {
      ElMessage.warning('该 msg_id 已补录过，未重复写入')
    } else if (result.redis_synced) {
      ElMessage.success('补录成功，数据库与局内榜单已同步')
    } else {
      ElMessage.warning('数据库已补录，但局内 Redis 未同步（请检查 Redis 配置）')
    }
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '补录失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.page { display: flex; flex-direction: column; gap: 20px; }
h1 { margin: 0; font-size: 24px; font-weight: 800; color: #111827; }
h2 { margin: 0 0 18px; font-size: 15px; font-weight: 700; color: #111827; }
.sub { margin: 8px 0 0; font-size: 13px; color: #8f8a86; }
.row { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
.reconcile { display: flex; flex-wrap: wrap; gap: 24px; padding: 14px 16px; background: #f9fafb; border-radius: 8px; font-size: 13px; color: #6b7280; }
.reconcile strong { color: #111827; }
.reconcile .warn { color: #c2413b; }
.card { padding: 20px; background: #fff; border: 1px solid #eceef2; border-radius: 12px; }
</style>
