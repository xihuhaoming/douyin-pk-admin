<template>
  <div class="page">
    <div class="page-head">
      <div>
        <el-button text @click="router.back()">← 返回</el-button>
        <h1>观众详情 · {{ detail?.nickname || openid }}</h1>
        <p class="sub">{{ openid }}</p>
      </div>
      <el-button type="primary" @click="router.push({ path: '/points', query: { user_id: openid } })">
        给该观众补发积分
      </el-button>
    </div>

    <div class="cards">
      <div class="card"><span>积分余额</span><strong>{{ detail?.balance ?? '-' }}</strong></div>
      <div class="card"><span>段位</span><strong>{{ detail?.level_name || '无' }}（{{ detail?.win_points || 0 }} 胜点）</strong></div>
      <div class="card"><span>累计送礼</span><strong>{{ detail?.total_gift_count || 0 }} 件 / {{ detail?.total_gift_value || 0 }}</strong></div>
      <div class="card"><span>累计贡献</span><strong>{{ detail?.total_score || 0 }}</strong></div>
    </div>

    <div class="two-col">
      <section class="table-card">
        <h2>送礼明细（最近 100 条）</h2>
        <el-table :data="(detail?.gifts as any[]) || []" style="width: 100%" max-height="420">
          <el-table-column prop="msg_id" label="msg_id" min-width="160" />
          <el-table-column prop="gift_name" label="礼物" min-width="110" />
          <el-table-column prop="gift_count" label="数量" width="80" />
          <el-table-column prop="gift_score" label="积分" width="90" />
          <el-table-column prop="anchor" label="主播" min-width="130" />
          <el-table-column prop="created_at" label="时间" min-width="165">
            <template #default="{ row }">{{ formatTime(row.created_at) }}</template>
          </el-table-column>
        </el-table>
      </section>

      <section class="table-card">
        <h2>历史对局</h2>
        <el-table :data="(detail?.matches as any[]) || []" style="width: 100%" max-height="420">
          <el-table-column prop="match_id" label="对局" min-width="160" />
          <el-table-column prop="rank_no" label="名次" width="80" />
          <el-table-column prop="score" label="贡献" width="90" />
          <el-table-column prop="winner" label="胜方" width="80">
            <template #default="{ row }">
              <span :class="row.winner === 'red' ? 'text-red-side' : row.winner === 'blue' ? 'text-blue-side' : ''">
                {{ row.winner === 'red' ? '红方' : row.winner === 'blue' ? '蓝方' : '-' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="ended_at" label="结束时间" min-width="160">
            <template #default="{ row }">{{ formatTime(row.ended_at) }}</template>
          </el-table-column>
        </el-table>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '@/api'
import { formatTime } from '@/utils/time'

const route = useRoute()
const router = useRouter()
const openid = String(route.params.openid)
const detail = ref<Record<string, unknown> | null>(null)

async function load() {
  try {
    detail.value = await api.viewerDetail(openid)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '加载失败')
  }
}

onMounted(load)
</script>

<style scoped>
.page { display: flex; flex-direction: column; gap: 20px; }
h1 { margin: 8px 0 0; font-size: 24px; font-weight: 800; color: #111827; }
.sub { margin: 6px 0 0; font-size: 13px; color: #9ca3af; }
.cards { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 16px; }
.card { padding: 18px; background: #fff; border: 1px solid #eceef2; border-radius: 12px; display: flex; flex-direction: column; gap: 8px; }
.card span { font-size: 12px; color: #8f8a86; }
.card strong { font-size: 16px; color: #111827; }
.two-col { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.table-card { padding: 20px; background: #fff; border: 1px solid #eceef2; border-radius: 12px; }
h2 { margin: 0 0 16px; font-size: 15px; font-weight: 700; color: #111827; }
@media (max-width: 1200px) { .two-col { grid-template-columns: 1fr; } .cards { grid-template-columns: repeat(2, minmax(0, 1fr)); } }
</style>
