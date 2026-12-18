<template>
  <div class="page">
    <div class="page-head">
      <h1>周榜 / 月榜</h1>
      <el-radio-group v-model="filters.period" @change="load">
        <el-radio-button value="week">周榜</el-radio-button>
        <el-radio-button value="month">月榜</el-radio-button>
      </el-radio-group>
      <el-input
        v-model="filters.anchor"
        placeholder="主播 openid（留空看全站）"
        clearable
        style="width: 240px"
        @keyup.enter="load"
      />
      <el-button type="primary" :loading="loading" @click="load">查询</el-button>
      <el-button :loading="resetting" @click="reset">手动清空本榜</el-button>
    </div>

    <section class="meta">
      <span>周期：<strong>{{ meta.period_key || '-' }}</strong></span>
      <span>统计区间：<strong>{{ meta.from || '-' }} ~ {{ meta.to || '-' }}</strong></span>
      <span>下次清空：<strong>{{ meta.next_reset_at || '-' }}</strong></span>
      <span class="tip">{{ filters.period === 'week' ? '周榜每周五 19:00 清空' : '月榜每月 1 日 00:00 清空' }}</span>
    </section>

    <section class="card">
      <el-table :data="rows" v-loading="loading" style="width: 100%">
        <el-table-column label="名次" width="90">
          <template #default="{ row }">
            <span :class="['rank', rankClass(row.rank)]">{{ row.rank }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="昵称" min-width="140">
          <template #default="{ row }">{{ row.nickname || '（未设置）' }}</template>
        </el-table-column>
        <el-table-column prop="user_id" label="观众 openid" min-width="200" />
        <el-table-column prop="points" label="官方积分" width="120" sortable />
        <el-table-column prop="gift_score" label="送礼积分" width="120" sortable />
        <el-table-column prop="anchor" label="主播" min-width="160">
          <template #default="{ row }">{{ row.anchor || '—' }}</template>
        </el-table-column>
        <el-table-column prop="updated_at" label="最近累计" min-width="170">
          <template #default="{ row }">{{ formatTime(row.updated_at) }}</template>
        </el-table-column>
        <template #empty>
          <div class="empty">
            本周期还没有积分记录。周榜每周五 19:00 清空，月榜每月 1 日 00:00 清空。
          </div>
        </template>
      </el-table>
    </section>

    <p class="note">
      官方积分 = 对局结算瓜分 + 后台补发，与观众钱包余额同源；送礼积分 = 观众送出礼物的分值累计。
      榜单按官方积分降序排列，两列同时展示便于对照。
    </p>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api, type LeaderboardResult, type LeaderboardRow } from '@/api'
import { formatTime } from '@/utils/time'

const loading = ref(false)
const resetting = ref(false)
const filters = reactive({ period: 'week', anchor: '' })
const rows = ref<LeaderboardRow[]>([])
const meta = ref<Partial<LeaderboardResult>>({})

async function load() {
  loading.value = true
  try {
    const data = await api.leaderboard({
      period: filters.period,
      anchor: filters.anchor,
      limit: 100,
    })
    rows.value = data.items || []
    meta.value = data
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '加载失败')
  } finally {
    loading.value = false
  }
}

async function reset() {
  const label = filters.period === 'week' ? '周榜' : '月榜'
  try {
    await ElMessageBox.confirm(
      `确认清空当前${label}的累计数据？清空后本周期从零重新累计。`,
      '手动清空榜单',
      { type: 'warning', confirmButtonText: '确认清空', cancelButtonText: '取消' },
    )
  } catch {
    return
  }
  resetting.value = true
  try {
    const result = await api.resetLeaderboard(filters.period)
    ElMessage.success(`已清空，删除 ${result.removed} 行`)
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '清空失败')
  } finally {
    resetting.value = false
  }
}

function rankClass(rank: number) {
  if (rank === 1) return 'is-first'
  if (rank === 2) return 'is-second'
  if (rank === 3) return 'is-third'
  return ''
}

onMounted(load)
</script>

<style scoped>
.page { display: flex; flex-direction: column; gap: 20px; }
.page-head { display: flex; align-items: center; gap: 12px; }
h1 { margin: 0 auto 0 0; font-size: 24px; font-weight: 800; color: #111827; }
.meta {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  padding: 12px 20px;
  background: #fff;
  border: 1px solid #eceef2;
  border-radius: 12px;
  font-size: 13px;
  color: #6b7280;
}
.meta strong { color: #111827; }
.meta .tip { margin-left: auto; color: #9ca3af; }
.card { padding: 20px; background: #fff; border: 1px solid #eceef2; border-radius: 12px; }
.rank { font-weight: 700; color: #6b7280; }
.rank.is-first { color: #eab308; font-size: 16px; }
.rank.is-second { color: #9ca3af; font-size: 15px; }
.rank.is-third { color: #b45309; font-size: 15px; }
.empty { padding: 24px 0; color: #9ca3af; font-size: 13px; }
.note { margin: 0; font-size: 12px; color: #9ca3af; line-height: 1.7; }
</style>
