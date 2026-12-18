<template>
  <div class="page">
    <div class="page-head">
      <div>
        <el-button text @click="router.back()">← 返回</el-button>
        <h1>对局详情</h1>
        <p class="sub">{{ detail?.match_id }}</p>
      </div>
    </div>

    <div class="cards">
      <div class="card"><span>主播</span><strong>{{ detail?.anchor_open_id || '-' }}</strong></div>
      <div class="card">
        <span><span class="text-red-side">红方</span> / <span class="text-blue-side">蓝方</span></span>
        <strong>
          <span class="text-red-side">{{ detail?.red_score }}</span> / <span class="text-blue-side">{{ detail?.blue_score }}</span>
        </strong>
      </div>
      <div class="card"><span>积分池</span><strong>{{ detail?.pool_score }}</strong></div>
      <div class="card">
        <span>胜方</span>
        <strong :class="detail?.winner === 'red' ? 'text-red-side' : 'text-blue-side'">
          {{ detail?.winner === 'red' ? '红方' : '蓝方' }}
        </strong>
      </div>
    </div>

    <section class="table-card">
      <h2>本局送礼榜（固定数据）</h2>
      <el-table :data="detail?.players || []" v-loading="loading" style="width: 100%">
        <el-table-column prop="rank_no" label="名次" width="80" />
        <el-table-column prop="openid" label="观众 openid" min-width="180" />
        <el-table-column prop="nickname" label="昵称" min-width="140" />
        <el-table-column label="阵营" width="90">
          <template #default="{ row }">
            <el-tag
              :class="row.team === 'red' ? 'side-tag-red' : 'side-tag-blue'"
              effect="plain"
              size="small"
            >
              {{ row.team === 'red' ? '红' : '蓝' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="贡献积分" min-width="120" />
      </el-table>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api, type MatchRow, type MatchPlayer } from '@/api'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const detail = ref<(MatchRow & { players: MatchPlayer[] }) | null>(null)

async function load() {
  loading.value = true
  try {
    detail.value = await api.matchDetail(String(route.params.matchId))
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '加载失败')
  } finally {
    loading.value = false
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
.card strong { font-size: 16px; color: #111827; word-break: break-all; }
.table-card { padding: 20px; background: #fff; border: 1px solid #eceef2; border-radius: 12px; }
h2 { margin: 0 0 16px; font-size: 15px; font-weight: 700; color: #111827; }
</style>
